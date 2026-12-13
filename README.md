# SnapShop E-Commerce Support Agent

A Spring Boot & Spring AI customer-support backend for **SnapShop** that combines **Retrieval-Augmented Generation (RAG)** over store policy PDFs with **function/tool calling** for order lookups, tool execution tracking, and an automated **LLM-as-a-Judge evaluation suite**.

---

## Table of Contents

- [Architecture & Flow](#architecture--flow)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites & Configuration](#prerequisites--configuration)
- [Running the Application](#running-the-application)
- [API Endpoints](#api-endpoints)
- [Available Agent Tools](#available-agent-tools)
- [Evaluation Suite](#evaluation-suite)
- [Notes](#notes)

---

## Architecture & Flow

1. **Document Ingestion (`/ingestDocuments`)**
   - Reads PDF policy files from `classpath*:knowledge/*.pdf` using `PagePdfDocumentReader`.
   - Splits documents into token chunks (`chunkSize = 300`) via `TokenTextSplitter`.
   - Generates embeddings (`nvidia/nemotron-3-embed-1b:free`, 2048 dimensions) and upserts them into the Pinecone vector store (`snapshopsupport`, namespace `knowledge`).

2. **Customer Query Handling (`/chat`)**
   - Clears `ToolTracker` state for the incoming request.
   - Retrieves the top 3 (`topK = 3`) most relevant policy chunks from Pinecone via similarity search.
   - Injects the retrieved snippets into a strict system prompt (`POLICY CONTEXT`) that enforces policy grounding, tool-usage rules, and scope boundaries.
   - Invokes the chat model (`cohere/north-mini-code:free` via OpenRouter) with `DeliveryStatusTool` and `RefundAmountTool` registered.
   - Returns an `AgentResponse` containing the final answer, tracked tool calls/arguments/results, and the retrieved context.

---

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot `4.1.2` (`spring-boot-starter-webmvc`)
- **AI Integration:** Spring AI `2.0.1`
  - `spring-ai-starter-model-openai` (configured against OpenRouter `https://openrouter.ai/api/v1`)
  - `spring-ai-starter-vector-store-pinecone`
  - `spring-ai-pdf-document-reader`
- **Models (via OpenRouter):**
  - Chat: `cohere/north-mini-code:free`
  - Embeddings: `nvidia/nemotron-3-embed-1b:free` (`2048` dimensions)
- **Vector Database:** Pinecone (index: `snapshopsupport`, namespace: `knowledge`)
- **Utilities & Testing:** Lombok, Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit / Spring Boot Test

---

## Project Structure

```text
Ecommerce-Support/
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/sourav/ecommerce_support/
    │   │   ├── EcommerceSupportApplication.java
    │   │   ├── controller/
    │   │   │   ├── IngestionController.java          # POST /ingestDocuments
    │   │   │   └── QueryController.java              # GET /chat
    │   │   ├── service/
    │   │   │   ├── DocumentIngestionService.java
    │   │   │   ├── QueryService.java
    │   │   │   └── impl/
    │   │   │       ├── DocumentIngestionServiceImpl.java  # PDF loading, chunking & Pinecone indexing
    │   │   │       └── QueryServiceImpl.java              # RAG retrieval, prompting & tool calling
    │   │   ├── tools/
    │   │   │   ├── DeliveryStatusTool.java           # @Tool: get_order_status
    │   │   │   └── RefundAmountTool.java             # @Tool: get_refund_amount
    │   │   ├── tracker/
    │   │   │   └── ToolTracker.java                  # Records tools used, arguments, and results
    │   │   ├── models/responseDto/
    │   │   │   └── AgentResponse.java                # API response payload
    │   │   └── evals/
    │   │       ├── EvalCase.java                     # Golden dataset case model
    │   │       └── JudgeResult.java                  # LLM judge scoring DTO
    │   └── resources/
    │       ├── application.properties
    │       ├── golden-dataset.json                   # Evaluation cases (ignored in .gitignore)
    │       └── knowledge/                            # Policy PDFs (ignored in .gitignore)
    │           ├── SnapShop_Refund_Policy.pdf
    │           ├── SnapShop_Return_Policy.pdf
    │           └── SnapShop_Shipping_Policy.pdf
    └── test/
        └── java/com/sourav/ecommerce_support/
            ├── EcommerceSupportApplicationTests.java
            └── SupportAgentEvalTest.java             # Deterministic + LLM-as-a-Judge test runner
```

---

## Prerequisites & Configuration

1. **Java 21** installed.
2. **OpenRouter API Key** (for chat and embedding models).
3. **Pinecone Index** created with:
   - Index name: `snapshopsupport`
   - Dimensions: `2048` (matching `nvidia/nemotron-3-embed-1b:free`)
   - Namespace: `knowledge`

Set the required environment variables before running the application or tests:

**Windows (PowerShell):**
```powershell
$env:OPENROUTER_API_KEY2="your-openrouter-api-key"
$env:PINECONE_API_KEY="your-pinecone-api-key"
```

**macOS / Linux (Bash):**
```bash
export OPENROUTER_API_KEY2="your-openrouter-api-key"
export PINECONE_API_KEY="your-pinecone-api-key"
```

Configuration reference in `src/main/resources/application.properties`:
```properties
spring.application.name=Ecommerce-Support

spring.ai.openai.api-key=${OPENROUTER_API_KEY2}
spring.ai.openai.chat.model=cohere/north-mini-code:free
spring.ai.openai.base-url=https://openrouter.ai/api/v1

spring.ai.vectorstore.pinecone.api-key=${PINECONE_API_KEY}
spring.ai.vectorstore.pinecone.index-name=snapshopsupport
spring.ai.vectorstore.pinecone.namespace=knowledge

spring.ai.openai.embedding.model=nvidia/nemotron-3-embed-1b:free
spring.ai.openai.embedding.dimensions=2048
```

---

## Running the Application

Start the Spring Boot server using the Maven Wrapper:

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080` by default.

---

## API Endpoints

### 1. Ingest Policy Documents
Loads all PDFs from `src/main/resources/knowledge/*.pdf`, splits them into 300-token chunks, and indexes them into Pinecone.

- **Endpoint:** `POST /ingestDocuments`
- **Example:**
  ```bash
  curl -X POST http://localhost:8080/ingestDocuments
  ```
- **Response:**
  ```text
  Documents ingested successfully.
  ```

### 2. Query the Support Agent
Queries the RAG + tool-enabled customer support agent.

- **Endpoint:** `GET /chat`
- **Request Body:** Plain text query string (`String`)
- **Example:**
  ```bash
  curl -X GET http://localhost:8080/chat \
    -H "Content-Type: text/plain" \
    -d "For ORD101, tell me both the order status and refund amount."
  ```
- **Response (`AgentResponse`):**
  ```json
  {
    "answer": "ORD101 is currently SHIPPED, and the recorded refund amount for ORD101 is ₹499.0.",
    "retrievedDocuments": null,
    "toolsUsed": [
      "getOrderStatus",
      "getRefundAmount"
    ],
    "toolArguments": {
      "orderId": "ORD101"
    },
    "toolResults": {
      "getOrderStatus": "SHIPPED",
      "getRefundAmount": "Refund amount for ORD101: ₹499.0"
    },
    "context": "..."
  }
  ```

---

## Available Agent Tools

Both tools use in-memory sample datasets and report calls to `ToolTracker`:

| Tool Name (`@Tool`) | Tracked Name (`ToolTracker`) | Parameter | Sample Data |
|---|---|---|---|
| `get_order_status` | `getOrderStatus` | `orderId` | `ORD101` (`SHIPPED`), `ORD102` (`PROCESSING`), `ORD103` (`DELIVERED`), `ORD104` (`CANCELLED`); otherwise `ORDER_NOT_FOUND` |
| `get_refund_amount` | `getRefundAmount` | `orderId` | `ORD101` (`₹499.0`), `ORD102` (`₹799.0`), `ORD103` (`₹0.0`), `ORD104` (`₹295.0`); otherwise `Refund information not found for order <orderId>` |

---

## Evaluation Suite

`SupportAgentEvalTest` (`runGoldenDataset`) runs automated evaluations against `src/main/resources/golden-dataset.json` (50+ test cases covering RAG policy reasoning, tool selection, missing order IDs, multi-tool calls, mixed policy+tool queries, policy-override safety, and out-of-scope rejection).

Each test case is validated in two stages:

1. **Deterministic Checks**
   - Non-empty response (`answer`)
   - Exact match of expected tools (`toolsUsed`)
   - Exact match of expected tool arguments (`toolArguments`)
   - Expected source check (`retrievedDocuments`, when `expectedSource` is specified)

2. **LLM-as-a-Judge Quality Checks**
   A separate `ChatClient` scores each response from `1` to `5` across five dimensions (minimum passing score is **`4/5`** on every metric):
   - `Relevance`
   - `Correctness`
   - `Faithfulness`
   - `Helpfulness`
   - `Hallucination Free`

Run the evaluation test suite (requires valid `OPENROUTER_API_KEY2` and `PINECONE_API_KEY`, plus ingested policy documents in Pinecone):

```powershell
.\mvnw.cmd test -Dtest=SupportAgentEvalTest
```

---

## Notes

- `.gitignore` excludes `/src/main/resources/knowledge`, `/src/main/resources/golden-dataset.json`, and `/src/test`. If cloning from a fresh remote repository, ensure policy PDFs are placed under `src/main/resources/knowledge/` before calling `POST /ingestDocuments`.
- `QueryServiceImpl` currently runs stateless per request (`conversationHistory` is commented out).
- `AgentResponse.retrievedDocuments` is currently set to `null` in `QueryServiceImpl` while the joined policy text is returned in `AgentResponse.context`.


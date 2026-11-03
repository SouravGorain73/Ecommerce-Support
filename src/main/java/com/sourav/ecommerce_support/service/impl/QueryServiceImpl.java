package com.sourav.ecommerce_support.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.sourav.ecommerce_support.models.responseDto.AgentResponse;
import com.sourav.ecommerce_support.service.QueryService;
import com.sourav.ecommerce_support.tools.DeliveryStatusTool;
import com.sourav.ecommerce_support.tools.RefundAmountTool;
import com.sourav.ecommerce_support.tracker.ToolTracker;

@Service
public class QueryServiceImpl implements QueryService{
	
	private final ChatClient chatClient;
	private final VectorStore vectorStore;
	private final ToolTracker toolTracker;
	
	//Creating the objects of the available tools
	private final DeliveryStatusTool deliveryStatusTool;
	private final RefundAmountTool refundAmountTool;
	
//	List<Message> conversationHistory = new ArrayList<>();
	
	public QueryServiceImpl(
			ChatClient.Builder chatBuilder, 
			VectorStore vectorStore, 
			DeliveryStatusTool deliveryStatusTool, 
			RefundAmountTool refundAmountTool, 
			ToolTracker toolTracker
	) {
		this.chatClient = chatBuilder.build();
		this.vectorStore = vectorStore;
		this.deliveryStatusTool = deliveryStatusTool;
		this.refundAmountTool = refundAmountTool;
		this.toolTracker = toolTracker;
	}

	@Override
	public AgentResponse chat(String query) {
		
		toolTracker.clear();
		
//		conversationHistory.add(new UserMessage(query));
		
		List<Document> supportiveChunks = getContext(query);
		
		String context = supportiveChunks.stream()
				.map(Document::getText)
				.collect(Collectors.joining("\n\n"));
		
		String SYSTEM_PROMPT = """
			    You are SnapShop's e-commerce customer support agent.

			    POLICY RULES:
			    - Answer policy questions using only the supplied POLICY CONTEXT.
			    - Ignore context unrelated to the user's question.
			    - Never invent company policies, order details, or refund timelines.
			    - If the context does not contain the answer, say:
			      "I don't have that information in the company documents." only if the query is relevent.

			    TOOL RULES:
			    - Use get_order_status for the current status of a specific order.
			    - Use get_refund_amount for the refund amount of a specific order.
			    - Use get_delivery_estimate only if that tool is registered.
			    - Call a tool only when the required order ID is provided.
			    - For general policy questions, do not call order tools.
			    - If the user provides sufficient information, such as
			      receiving an item three weeks ago, apply the policy directly.
			    - For return eligibility, use order status only when an order ID
			      is provided and delivery information is needed to decide eligibility.
			    - Never guess tool results.

			    RESPONSE RULES:
			    - Answer directly and concisely.
			    - Do not include irrelevant information.
			    - Ask for missing information when necessary.

			    POLICY CONTEXT:
			    %s
			    """.formatted(context);
		
		String answer = chatClient.prompt()
				.system(SYSTEM_PROMPT)
//				.messages(conversationHistory)
				.user(query)
				.tools(deliveryStatusTool, refundAmountTool)
				.call()
				.content();
		
//		conversationHistory.add(new AssistantMessage(answer));
		
		return new AgentResponse(
				answer,
				null,
				toolTracker.getToolsUsed(),
				toolTracker.getToolArguments(),
				toolTracker.getToolResults(),
				context
		);
	}
	
	private List<Document> getContext(String query){
		
		return vectorStore.similaritySearch(
				SearchRequest.builder()
				.query(query)
				.topK(3)
				.build()
		);
	}

}

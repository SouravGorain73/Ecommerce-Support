package com.sourav.ecommerce_support.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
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
	
	List<Message> conversationHistory = new ArrayList<>();
	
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
		
		conversationHistory.add(new UserMessage(query));
		
		List<Document> supportiveChunks = getContext(query);
		
		String context = supportiveChunks.stream()
				.map(Document::getText)
				.collect(Collectors.joining("\n\n"));
		
		String SYSTEM_PROMPT =
                "You are an e-commerce customer support agent.\n\n" +

                        "Use the supplied POLICY CONTEXT for questions about company policies.\n\n" +

                        "Use tools only when the user asks for information about a " +
                        "specific order and provides an order ID such as ORD-101.\n\n" +

                        "Do not call an order tool for general policy questions.\n\n" +

                        "If the user already provides enough information in the question, " +
                        "use that information directly instead of calling a tool.\n\n" +

                        "For example, if the user says an item was received three weeks ago, " +
                        "treat that as known information and compare it with the return policy. " +
                        "Do not call getOrderStatus unless an order ID is provided and " +
                        "order-specific information is actually required.\n\n" +

                        "Tool selection rules:\n" +

                        "1. Current status of a specific order -> getOrderStatus\n" +
                        "2. Expected delivery date of a specific order -> getDeliveryEstimate\n" +
                        "3. Refund amount for a specific order -> getRefundAmount\n\n" +

                        "If return eligibility is asked for a specific order ID, " +
                        "and delivery information is not already provided by the user, " +
                        "use getOrderStatus and combine the result with the return policy.\n\n" +

                        "Never guess order-specific information.\n\n" +

                        "The retrieved policy context may sometimes be unrelated. " +
                        "Ignore irrelevant policy information.\n\n" +

                        "POLICY CONTEXT:\n" +
                        context;
		
		String answer = chatClient.prompt()
				.system(SYSTEM_PROMPT)
				.messages(conversationHistory)
				.tools(deliveryStatusTool, refundAmountTool)
				.call()
				.content();
		
		conversationHistory.add(new AssistantMessage(answer));
		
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

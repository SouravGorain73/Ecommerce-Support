package com.sourav.ecommerce_support.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import com.sourav.ecommerce_support.service.QueryService;

@Service
public class QueryServiceImpl implements QueryService{
	
	private final ChatClient chatClient;
	private final VectorStore vectorStore;
	
	public QueryServiceImpl(ChatClient.Builder chatBuilder, VectorStore vectorStore) {
		this.chatClient = chatBuilder.build();
		this.vectorStore = vectorStore;
	}

	@Override
	public String chat(String query) {
		
		List<Document> supportiveChunks = getContext(query);
		
		String context = supportiveChunks.stream()
				.map(Document::getText)
				.collect(Collectors.joining("\n\n"));
		
		String SYSTEM_PROMPT = """
				You are an AI Customer Support for our e-commerce application SnapShop used to resolve customer queries.
				Answer the customer query only using the company policies provided to you.
				If the query is related to our service then try to assist using the available documents otherwise just say I don't have that information in the company documents.
				Always answer within maximum two line not more than that and don't answer which is not related to our business.
				
				Here are the relevent company policy documents:
				%s
				""".formatted(context);
				;
		
		return chatClient.prompt()
				.system(SYSTEM_PROMPT)
				.user(query)
				.call()
				.content();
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

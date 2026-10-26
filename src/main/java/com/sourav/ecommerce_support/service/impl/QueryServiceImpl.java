package com.sourav.ecommerce_support.service.impl;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import com.sourav.ecommerce_support.service.QueryService;

@Service
public class QueryServiceImpl implements QueryService{
	
	private final ChatClient chatClient;
	
	public QueryServiceImpl(ChatClient.Builder chatBuilder) {
		this.chatClient = chatBuilder.build();
	}

	@Override
	public String chat(String query) {
		
		return chatClient.prompt()
				.user(query)
				.call()
				.content();
	}
	
	private List<Document> getContext(String query){
		
	}

}

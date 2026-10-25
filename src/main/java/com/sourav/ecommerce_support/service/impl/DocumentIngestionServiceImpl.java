package com.sourav.ecommerce_support.service.impl;

import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.sourav.ecommerce_support.service.DocumentIngestionService;

@Service
public class DocumentIngestionServiceImpl implements DocumentIngestionService{
	
	private final TokenTextSplitter tokenTextSplitter;
	private final VectorStore vectorStore;
	
	public DocumentIngestionServiceImpl(VectorStore vectorStore) {
		
		this.vectorStore = vectorStore;
		
		this.tokenTextSplitter = TokenTextSplitter.builder()
				.withChunkSize(300)
				.build();
		
	}

	@Override
	public String ingestDocuments() {
		
		
		
		return "Documents ingested successfully.";
		
	}

}

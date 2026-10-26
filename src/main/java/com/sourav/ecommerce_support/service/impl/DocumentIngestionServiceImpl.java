package com.sourav.ecommerce_support.service.impl;

import java.io.IOException;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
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
		
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
		try {
			Resource[] pdfFiles = resolver.getResources("classpath*:knowledge/*.pdf");
			
			System.out.println("Total pdfs found: " + pdfFiles.length);
			
			for(Resource pdfFile : pdfFiles) {
				PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfFile);
				List<Document> documents = reader.read();
				
				List<Document> chunks = tokenTextSplitter.split(documents);
				
				vectorStore.add(chunks);
			}
		}
		catch (IOException e) {
			throw new RuntimeException("Failed to read PDF documents" + e.getMessage());
		}
		
		return "Documents ingested successfully.";
		
	}

}

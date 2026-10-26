package com.sourav.ecommerce_support.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sourav.ecommerce_support.service.DocumentIngestionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ingestDocuments")
@RequiredArgsConstructor
public class IngestionController {
	
	private final DocumentIngestionService documentIngestionService;
	
	@PostMapping
	public ResponseEntity<String> ingestDocuments(){
		String response = documentIngestionService.ingestDocuments();
		
		return ResponseEntity.ok(response);
	}

}

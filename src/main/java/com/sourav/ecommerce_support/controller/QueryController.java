package com.sourav.ecommerce_support.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sourav.ecommerce_support.models.responseDto.AgentResponse;
import com.sourav.ecommerce_support.service.QueryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class QueryController {
	
	private final QueryService queryService;
	
	@GetMapping
	public ResponseEntity<AgentResponse> chat(@RequestBody String query){
		AgentResponse response = queryService.chat(query);
		
		return ResponseEntity.ok(response);
	}

}

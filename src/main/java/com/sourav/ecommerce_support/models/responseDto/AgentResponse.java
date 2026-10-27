package com.sourav.ecommerce_support.models.responseDto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AgentResponse {

	private String answer;
	
	private List<String> retrievedDocuments;
	
	private List<String> toolsUsed;
	
	private Map<String, String> toolArguments;
	
	private Map<String, String> toolResults;
	
	private String context;
}

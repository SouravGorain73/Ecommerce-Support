package com.sourav.ecommerce_support.service;

import com.sourav.ecommerce_support.models.responseDto.AgentResponse;

public interface QueryService {
	
	public AgentResponse chat(String query);

}

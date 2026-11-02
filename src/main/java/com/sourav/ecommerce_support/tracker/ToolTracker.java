package com.sourav.ecommerce_support.tracker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.Getter;

@Component
@Getter
public class ToolTracker {
	
	private final List<String> toolsUsed = new ArrayList<>();
	private final Map<String, String> toolArguments = new LinkedHashMap<>();
	private final Map<String, String> toolResults = new LinkedHashMap<>();
	
	public void record(String toolName, String argumentName, String argument, String result) {
		
		if(!toolsUsed.contains(toolName)) {
			toolsUsed.add(toolName);
		}
		toolArguments.put(argumentName, argument);
		toolResults.put(toolName, result);
		
	}
	
	public void clear() {
		toolsUsed.clear();
		toolArguments.clear();
		toolResults.clear();
	}
	
	public List<String> getToolsUsed() {
        return new ArrayList<>(toolsUsed);
    }

    public Map<String, String> getToolArguments() {
        return new LinkedHashMap<>(toolArguments);
    }

    public Map<String, String> getToolResults() {
        return new LinkedHashMap<>(toolResults);
    }

}

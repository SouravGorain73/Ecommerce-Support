package com.sourav.ecommerce_support.tools;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.sourav.ecommerce_support.tracker.ToolTracker;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefundAmountTool {
	
	private final ToolTracker toolTracker;
	
	private final Map<String, Double> refunds = Map.of(
        "ORD101", 499.00,
        "ORD102", 799.00,
        "ORD103", 0.00,
        "ORD104", 295.00
    );

	@Tool(
	    name = "get_refund_amount",
	    description = "Retrieves the refund amount for a customer order. Use when the customer asks how much money will be refunded. Requires an order ID."
	)
    public String getRefundAmount(
    		@ToolParam(
		        description = "The unique order ID for which the customer wants to know the refund amount, for example ORD101."
		    )
    		String orderId) {
        Double amount = refunds.get(orderId);
        
        String response = "";

        if (amount == null) {
        	response = "Refund information not found for order " + orderId;
        }

        response = "Refund amount for " + orderId + ": ₹" + amount;
        toolTracker.record("getRefundAmount", orderId, response);
        return response;
    }

}

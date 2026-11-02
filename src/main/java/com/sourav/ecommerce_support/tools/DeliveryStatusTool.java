package com.sourav.ecommerce_support.tools;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.sourav.ecommerce_support.tracker.ToolTracker;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DeliveryStatusTool {
	
	private final ToolTracker toolTracker;
	
	private final Map<String, String> orders = Map.of(
        "ORD101", "SHIPPED",
        "ORD102", "PROCESSING",
        "ORD103", "DELIVERED",
        "ORD104", "CANCELLED"
    );

	@Tool(
		name = "get_order_status",
		description = "Retrieves the current status of a specific customer order using its order ID. Use this tool when a customer asks about their order status, shipping progress, or delivery status."
	)
    public String getOrderStatus(
    		@ToolParam(
    				description = "The unique order ID provided by the customer, for example ORD101."
    		)
    		String orderId) {
        String orderStatus = orders.getOrDefault(
            orderId, "ORDER_NOT_FOUND"
        );
        toolTracker.record("getOrderStatus", "orderId", orderId, orderStatus);
        return orderStatus;
    }

}

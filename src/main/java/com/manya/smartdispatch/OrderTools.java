package com.manya.smartdispatch;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {
    private final OrderRepository orders;

    private final RiderRepository riders;

    public OrderTools(OrderRepository orders, RiderRepository riders) {
        this.orders = orders;
        this.riders = riders;
    }

    @Tool(description = "List the 10 oldest orders still waiting for a rider")
    public String pendingOrders() {
        var ids = orders.findTop10ByStatusOrderByCreatedAtAsc(OrderStatus.CREATED)
                .stream().map(DeliveryOrder::getId).toList();
        return ids.isEmpty() ? "No pending orders" : "Pending order ids: " + ids;
    }

    @Tool(description = "Count riders who are free and have enough battery")
    public long availableRiderCount() {
        return riders.countByStatusAndBatteryPercentGreaterThanEqual(
                RiderStatus.AVAILABLE, DispatchService.MIN_BATTERY);
    }

    @Tool(description = "Get the status and assigned rider of a delivery order")
    public String orderStatus(@ToolParam(description = "Numeric order id") Long orderId) {
        return orders.findById(orderId)
                .map(o -> "Order " + o.getId() + " is " + o.getStatus()
                        + (o.getRider() == null ? ", no rider yet"
                                                : ", rider: " + o.getRider().getName()))
                .orElse("Order not found");
    }
}

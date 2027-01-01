package com.manya.smartdispatch;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.server.ResponseStatusException;

/** Retries waiting orders, oldest first. The database is the queue, so nothing is lost on restart. */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.auto-assign", havingValue = "true", matchIfMissing = true)
public class AutoAssignJob {
    private final OrderRepository orders;
    private final DispatchService dispatch;

    public AutoAssignJob(OrderRepository orders, DispatchService dispatch) {
        this.orders = orders;
        this.dispatch = dispatch;
    }

    @Scheduled(initialDelay = 30_000, fixedDelay = 30_000)
    public void retryPending() {
        for (DeliveryOrder order : orders.findTop10ByStatusOrderByCreatedAtAsc(OrderStatus.CREATED)) {
            try {
                dispatch.assign(order.getId());
            } catch (ResponseStatusException e) {
                // no rider free, or already handled: try again next round
            }
        }
    }
}

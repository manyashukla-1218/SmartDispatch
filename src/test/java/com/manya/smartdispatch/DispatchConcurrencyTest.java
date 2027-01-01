package com.manya.smartdispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DispatchConcurrencyTest {
    @Autowired DispatchService dispatch;
    @Autowired RiderRepository riders;
    @Autowired OrderRepository orders;

    @Test
    void oneRiderNeverGetsTwoOrders() throws Exception {
        for (int i = 0; i < 3; i++) riders.save(new Rider("R" + i, 28.6, 77.2, 80));
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ids.add(orders.save(new DeliveryOrder("C" + i, 28.6, 77.2, 28.7, 77.3)).getId());
        }

        ExecutorService pool = Executors.newFixedThreadPool(10);
        List<Callable<Long>> tasks = ids.stream()
                .<Callable<Long>>map(id -> () -> dispatch.assign(id).getRider().getId())
                .toList();
        List<Long> assigned = new ArrayList<>();
        for (Future<Long> f : pool.invokeAll(tasks)) {
            try {
                assigned.add(f.get());
            } catch (ExecutionException e) {
                // expected once all riders are busy
            }
        }
        pool.shutdown();

        assertEquals(3, assigned.size());
        assertEquals(3, assigned.stream().distinct().count());
    }
}

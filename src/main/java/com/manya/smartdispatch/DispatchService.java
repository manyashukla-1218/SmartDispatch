package com.manya.smartdispatch;

import java.util.Comparator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DispatchService {
    static final int MIN_BATTERY = 20;

    private final OrderRepository orders;
    private final RiderRepository riders;

    public DispatchService(OrderRepository orders, RiderRepository riders) {
        this.orders = orders;
        this.riders = riders;
    }

    @Transactional
    public DeliveryOrder assign(Long orderId) {
        DeliveryOrder order = lock(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order is already " + order.getStatus());
        }
        Rider nearest = riders
                .findByStatusAndBatteryPercentGreaterThanEqual(RiderStatus.AVAILABLE, MIN_BATTERY)
                .stream()
                .min(Comparator.comparingDouble((Rider r) -> distanceKm(
                        r.getLatitude(), r.getLongitude(),
                        order.getPickupLat(), order.getPickupLon())))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "No rider available"));
        order.assign(nearest);
        return order;
    }

    @Transactional
    public DeliveryOrder updateStatus(Long orderId, OrderStatus next) {
        DeliveryOrder order = lock(orderId);
        if (!order.getStatus().canMoveTo(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot move from " + order.getStatus() + " to " + next);
        }
        order.setStatus(next);
        Rider rider = order.getRider();
        if (rider != null && (next == OrderStatus.DELIVERED || next == OrderStatus.CANCELLED)) {
            if (next == OrderStatus.DELIVERED) {
                rider.moveTo(order.getDropLat(), order.getDropLon());
            }
            rider.markAvailable();
        }
        return order;
    }

    private DeliveryOrder lock(Long id) {
        return orders.findForUpdate(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    // Haversine formula
    static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 6371 * 2 * Math.asin(Math.sqrt(a));
    }
}

package com.manya.smartdispatch;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    record NewRider(@NotBlank String name,
                    @DecimalMin("-90") @DecimalMax("90") double latitude,
                    @DecimalMin("-180") @DecimalMax("180") double longitude,
                    @Min(0) @Max(100) int batteryPercent) {}

    record NewOrder(@NotBlank String customerName,
                    @DecimalMin("-90") @DecimalMax("90") double pickupLat,
                    @DecimalMin("-180") @DecimalMax("180") double pickupLon,
                    @DecimalMin("-90") @DecimalMax("90") double dropLat,
                    @DecimalMin("-180") @DecimalMax("180") double dropLon) {}

    record StatusChange(@NotNull OrderStatus status) {}

    private final RiderRepository riders;
    private final OrderRepository orders;
    private final DispatchService dispatch;

    public ApiController(RiderRepository riders, OrderRepository orders, DispatchService dispatch) {
        this.riders = riders;
        this.orders = orders;
        this.dispatch = dispatch;
    }

    @PostMapping("/riders")
    @ResponseStatus(HttpStatus.CREATED)
    public Rider addRider(@Valid @RequestBody NewRider r) {
        return riders.save(new Rider(r.name(), r.latitude(), r.longitude(), r.batteryPercent()));
    }

    @GetMapping("/riders")
    public List<Rider> listRiders() { return riders.findAll(); }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryOrder create(@Valid @RequestBody NewOrder o) {
        return orders.save(new DeliveryOrder(o.customerName(),
                o.pickupLat(), o.pickupLon(), o.dropLat(), o.dropLon()));
    }

    @GetMapping("/orders")
    public List<DeliveryOrder> listOrders() { return orders.findAll(); }

    @GetMapping("/orders/{id}")
    public DeliveryOrder get(@PathVariable Long id) {
        return orders.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @PostMapping("/orders/{id}/assign")
    public DeliveryOrder assign(@PathVariable Long id) { return dispatch.assign(id); }

    @PatchMapping("/orders/{id}/status")
    public DeliveryOrder status(@PathVariable Long id, @Valid @RequestBody StatusChange c) {
        return dispatch.updateStatus(id, c.status());
    }
}

package com.manya.smartdispatch;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@Tag(name = "Dispatch", description = "Riders and delivery orders")
public class ApiController {
    record NewRider(@Schema(example = "Ravi Kumar") @NotBlank String name,
                    @Schema(example = "12.9716") @DecimalMin("-90") @DecimalMax("90") double latitude,
                    @Schema(example = "77.5946") @DecimalMin("-180") @DecimalMax("180") double longitude,
                    @Schema(example = "85") @Min(0) @Max(100) int batteryPercent) {}

    record NewOrder(@Schema(example = "Asha Rao") @NotBlank String customerName,
                    @Schema(example = "12.9352") @DecimalMin("-90") @DecimalMax("90") double pickupLat,
                    @Schema(example = "77.6245") @DecimalMin("-180") @DecimalMax("180") double pickupLon,
                    @Schema(example = "12.9784") @DecimalMin("-90") @DecimalMax("90") double dropLat,
                    @Schema(example = "77.6408") @DecimalMin("-180") @DecimalMax("180") double dropLon) {}

    record StatusChange(@Schema(example = "PICKED_UP") @NotNull OrderStatus status) {}

    private final RiderRepository riders;
    private final OrderRepository orders;
    private final DispatchService dispatch;

    public ApiController(RiderRepository riders, OrderRepository orders, DispatchService dispatch) {
        this.riders = riders;
        this.orders = orders;
        this.dispatch = dispatch;
    }

    @Operation(summary = "Add a rider",
            description = "Admins only. The new rider starts as AVAILABLE.")
    @PostMapping("/riders")
    @ResponseStatus(HttpStatus.CREATED)
    public Rider addRider(@Valid @RequestBody NewRider r) {
        return riders.save(new Rider(r.name(), r.latitude(), r.longitude(), r.batteryPercent()));
    }

    @Operation(summary = "List all riders")
    @GetMapping("/riders")
    public List<Rider> listRiders() { return riders.findAll(); }

    @Operation(summary = "Create an order",
            description = "The new order starts as CREATED, with no rider.")
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryOrder create(@Valid @RequestBody NewOrder o) {
        return orders.save(new DeliveryOrder(o.customerName(),
                o.pickupLat(), o.pickupLon(), o.dropLat(), o.dropLon()));
    }

    @Operation(summary = "List all orders")
    @GetMapping("/orders")
    public List<DeliveryOrder> listOrders() { return orders.findAll(); }

    @Operation(summary = "Get one order",
            description = "Returns 404 if the order does not exist.")
    @GetMapping("/orders/{id}")
    public DeliveryOrder get(@PathVariable Long id) {
        return orders.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Operation(summary = "Assign the nearest rider",
            description = "Picks the closest available rider with at least 20% battery. "
                    + "Returns 404 if the order does not exist, and 409 if it is not CREATED or no rider is available.")
    @PostMapping("/orders/{id}/assign")
    public DeliveryOrder assign(@PathVariable Long id) { return dispatch.assign(id); }

    @Operation(summary = "Change the status of an order",
            description = "Allowed changes: CREATED to CANCELLED, ASSIGNED to PICKED_UP or CANCELLED, "
                    + "and PICKED_UP to DELIVERED. Any other change returns 409.")
    @PatchMapping("/orders/{id}/status")
    public DeliveryOrder status(@PathVariable Long id, @Valid @RequestBody StatusChange c) {
        return dispatch.updateStatus(id, c.status());
    }
}

package com.manya.smartdispatch;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderStatusTest {

    @ParameterizedTest(name = "{0} -> {1} should return {2}")
    @CsvSource({
        "CREATED, CREATED, false",
        "CREATED, ASSIGNED, false",
        "CREATED, PICKED_UP, false",
        "CREATED, DELIVERED, false",
        "CREATED, CANCELLED, true",

        "ASSIGNED, CREATED, false",
        "ASSIGNED, ASSIGNED, false",
        "ASSIGNED, PICKED_UP, true",
        "ASSIGNED, DELIVERED, false",
        "ASSIGNED, CANCELLED, true",

        "PICKED_UP, CREATED, false",
        "PICKED_UP, ASSIGNED, false",
        "PICKED_UP, PICKED_UP, false",
        "PICKED_UP, DELIVERED, true",
        "PICKED_UP, CANCELLED, false",

        "DELIVERED, CREATED, false",
        "DELIVERED, ASSIGNED, false",
        "DELIVERED, PICKED_UP, false",
        "DELIVERED, DELIVERED, false",
        "DELIVERED, CANCELLED, false",

        "CANCELLED, CREATED, false",
        "CANCELLED, ASSIGNED, false",
        "CANCELLED, PICKED_UP, false",
        "CANCELLED, DELIVERED, false",
        "CANCELLED, CANCELLED, false"
    })
    void shouldValidateOrderTransitions(
            OrderStatus current,
            OrderStatus next,
            boolean expected) {

        assertEquals(expected, current.canMoveTo(next));
    }
}
package com.example.shop.order.controller;

import com.example.shop.order.model.request.CreateOrderRequest;
import com.example.shop.order.model.response.OrderDetailsResponse;
import com.example.shop.order.model.response.OrderListResponse;
import com.example.shop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDetailsResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        OrderDetailsResponse order = orderService.createOrder(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(order.id())
                .toUri();
        return ResponseEntity.created(location).body(order);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateOrder(@RequestBody @Valid CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    public OrderDetailsResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @GetMapping
    public PagedModel<OrderListResponse> getAll(Pageable pageable) {
        return orderService.getAll(pageable);
    }
}

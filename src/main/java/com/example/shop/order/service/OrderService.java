package com.example.shop.order.service;

import com.example.shop.catalog.exception.ProductNotFoundException;
import com.example.shop.catalog.model.entity.Product;
import com.example.shop.catalog.repository.ProductRepository;
import com.example.shop.order.exception.OrderNotFoundException;
import com.example.shop.order.mapper.OrderMapper;
import com.example.shop.order.model.entity.Order;
import com.example.shop.order.model.entity.OrderItem;
import com.example.shop.order.model.enumeration.OrderStatus;
import com.example.shop.order.model.request.CreateOrderRequest;
import com.example.shop.order.model.request.OrderItemRequest;
import com.example.shop.order.model.response.OrderDetailsResponse;
import com.example.shop.order.model.response.OrderListResponse;
import com.example.shop.order.port.OrderEventPublisher;
import com.example.shop.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderDetailsResponse createOrder(CreateOrderRequest request) {
        List<OrderItemRequest> items = List.copyOf(request.items());

        Set<Long> productIds = items.stream()
                .map(OrderItemRequest::productId)
                .collect(Collectors.toSet());

        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        Order newOrder = Order.builder()
                .customerId(request.customerId())
                .status(OrderStatus.PENDING)
                .build();

        items.forEach(item -> {
            Product product = products.get(item.productId());
            if (product == null) {
                throw new ProductNotFoundException(item.productId());
            }
            newOrder.getItems().add(OrderItem.builder()
                    .product(product)
                    .quantity(item.quantity())
                    .price(product.getPrice())
                    .order(newOrder)
                    .build());
        });

        BigDecimal total = newOrder.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        newOrder.setTotal(total);

        Order order = orderRepository.save(newOrder);
        orderEventPublisher.publishOrderCreated(
                orderMapper.mapOrderToOrderCreatedEvent(order)
        );

        log.info("Order created: {}", order.getId());

        return orderMapper.mapOrderToOrderDetailsResponse(order);
    }

    public PagedModel<OrderListResponse> getAll(Pageable pageable) {
        Page<OrderListResponse> page = orderRepository.findAll(pageable)
                .map(orderMapper::mapOrderToOrderListResponse);
        return new PagedModel<>(page);
    }

    public OrderDetailsResponse getById(Long id) {
        return orderMapper.mapOrderToOrderDetailsResponse(findOrder(id));
    }

    private Order findOrder(Long id) {
        return orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}

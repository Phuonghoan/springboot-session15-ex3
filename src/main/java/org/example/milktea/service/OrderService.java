package org.example.milktea.service;

import org.example.milktea.dto.*;
import org.example.milktea.entity.*;
import org.example.milktea.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class OrderService {

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    private final UserRepository userRepository;


    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {

        this.orderRepository =
                orderRepository;

        this.productRepository =
                productRepository;

        this.userRepository =
                userRepository;
    }


    // ===================================
    // CREATE ORDER
    // ===================================

    @Transactional
    public OrderResponse createOrder(
            String email,
            OrderCreateRequest request
    ) {

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Không tìm thấy khách hàng"
                                )
                        );


        Order order =
                new Order();

        order.setUser(user);

        order.setCreatedDate(
                LocalDateTime.now()
        );

        order.setStatus(
                OrderStatus.PENDING
        );


        BigDecimal total =
                BigDecimal.ZERO;


        for (OrderItemRequest itemRequest
                : request.items()) {

            Product product =
                    productRepository
                            .findById(
                                    itemRequest.productId()
                            )
                            .orElseThrow(() ->
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "Không tìm thấy sản phẩm id "
                                                    + itemRequest.productId()
                                    )
                            );


            OrderItem item =
                    new OrderItem();


            item.setProduct(product);

            item.setQuantity(
                    itemRequest.quantity()
            );


            /*
             * Giá được lấy từ DB
             */
            item.setPriceBuy(
                    product.getPrice()
            );


            order.addItem(item);


            BigDecimal subtotal =
                    product.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            itemRequest.quantity()
                                    )
                            );


            total =
                    total.add(
                            subtotal
                    );
        }


        order.setTotalMoney(total);


        Order saved =
                orderRepository.save(order);


        return mapToResponse(saved);
    }


    // ===================================
    // CUSTOMER HISTORY
    // ===================================

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(
            String email
    ) {

        return orderRepository
                .findAllByUserEmailOrderByCreatedDateDesc(
                        email
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ===================================
    // STAFF / ADMIN GET ALL
    // ===================================

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository
                .findAllByOrderByCreatedDateDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ===================================
    // UPDATE STATUS
    // ===================================

    @Transactional
    public OrderResponse updateStatus(
            Long id,
            OrderStatusUpdateRequest request
    ) {

        Order order =
                orderRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Không tìm thấy đơn hàng"
                                )
                        );


        order.setStatus(
                request.status()
        );


        return mapToResponse(
                orderRepository.save(order)
        );
    }


    // ===================================
    // MAP RESPONSE
    // ===================================

    private OrderResponse mapToResponse(
            Order order
    ) {

        List<OrderItemResponse> items =
                order.getItems()
                        .stream()
                        .map(item -> {

                            BigDecimal subtotal =
                                    item.getPriceBuy()
                                            .multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity()
                                                    )
                                            );

                            return new OrderItemResponse(
                                    item.getId(),
                                    item.getProduct().getId(),
                                    item.getProduct().getName(),
                                    item.getQuantity(),
                                    item.getPriceBuy(),
                                    subtotal
                            );

                        })
                        .toList();


        return new OrderResponse(
                order.getId(),
                order.getUser().getEmail(),
                order.getCreatedDate(),
                order.getStatus(),
                order.getTotalMoney(),
                items
        );
    }
}

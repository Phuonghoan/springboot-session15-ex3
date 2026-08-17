package org.example.milktea.controller;

import jakarta.validation.Valid;
import org.example.milktea.dto.*;
import org.example.milktea.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;


    public OrderController(
            OrderService orderService
    ) {
        this.orderService =
                orderService;
    }


    // ===================================
    // CUSTOMER CREATE ORDER
    // ===================================

    @PostMapping
    public ResponseEntity<OrderResponse>
    createOrder(

            Authentication authentication,

            @Valid
            @RequestBody
            OrderCreateRequest request
    ) {

        OrderResponse response =
                orderService.createOrder(
                        authentication.getName(),
                        request
                );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ===================================
    // CUSTOMER MY HISTORY
    // ===================================

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>>
    getMyOrders(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getMyOrders(
                        authentication.getName()
                )
        );
    }


    // ===================================
    // STAFF / ADMIN GET ALL
    // ===================================

    @GetMapping
    public ResponseEntity<List<OrderResponse>>
    getAllOrders() {

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }


    // ===================================
    // STAFF UPDATE STATUS
    // ===================================

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse>
    updateStatus(

            @PathVariable Long id,

            @Valid
            @RequestBody
            OrderStatusUpdateRequest request
    ) {

        return ResponseEntity.ok(
                orderService.updateStatus(
                        id,
                        request
                )
        );
    }
}

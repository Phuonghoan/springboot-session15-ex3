package org.example.milktea.repository;

import org.example.milktea.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findAllByUserEmailOrderByCreatedDateDesc(
            String email
    );

    List<Order> findAllByOrderByCreatedDateDesc();
}
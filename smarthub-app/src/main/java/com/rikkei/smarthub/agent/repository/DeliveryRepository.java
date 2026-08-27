package com.rikkei.smarthub.agent.repository;

import com.rikkei.smarthub.agent.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByTrackingCode(String trackingCode);
    boolean existsByTrackingCode(String trackingCode);
}

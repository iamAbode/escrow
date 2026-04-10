package com.rapidbite.escrow.repository;

import com.rapidbite.escrow.entity.DeliveryConfirmation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DeliveryConfirmationRepository extends JpaRepository<DeliveryConfirmation, UUID> {
    boolean existsByShipmentId(UUID shipmentId);
}

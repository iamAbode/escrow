package com.rapidbite.escrow.service;

import com.rapidbite.escrow.entity.AuditLog;
import com.rapidbite.escrow.entity.EscrowOrder;

import java.util.List;
import java.util.UUID;

public interface AuditLogService {
    AuditLog record(EscrowOrder order, String action, String details);
    List<AuditLog> findAllByOrderId(UUID orderId);
}

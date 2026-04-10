package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.entity.AuditLog;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.repository.AuditLogRepository;
import com.rapidbite.escrow.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public AuditLog record(EscrowOrder order, String action, String details) {
        AuditLog log = new AuditLog();
        log.setOrder(order);
        log.setAction(action);
        log.setDetails(details);
        return auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> findAllByOrderId(UUID orderId) {
        return auditLogRepository.findAllByOrderIdOrderByCreatedAtAsc(orderId);
    }
}

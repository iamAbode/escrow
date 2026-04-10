package com.rapidbite.escrow.service.impl;

import com.rapidbite.escrow.dto.request.CreateSupportSessionRequest;
import com.rapidbite.escrow.dto.response.SupportSessionResponse;
import com.rapidbite.escrow.entity.EscrowOrder;
import com.rapidbite.escrow.entity.SupportSession;
import com.rapidbite.escrow.entity.User;
import com.rapidbite.escrow.exception.ResourceNotFoundException;
import com.rapidbite.escrow.repository.EscrowOrderRepository;
import com.rapidbite.escrow.repository.SupportSessionRepository;
import com.rapidbite.escrow.repository.UserRepository;
import com.rapidbite.escrow.service.SupportSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportSessionServiceImpl implements SupportSessionService {

    private final SupportSessionRepository supportSessionRepository;
    private final UserRepository userRepository;
    private final EscrowOrderRepository escrowOrderRepository;

    @Override
    @Transactional
    public SupportSessionResponse createSession(CreateSupportSessionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getUserId()));

        EscrowOrder order = null;
        if (request.getOrderId() != null) {
            order = escrowOrderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.getOrderId()));
        }

        SupportSession session = new SupportSession();
        session.setUser(user);
        session.setOrder(order);
        SupportSession saved = supportSessionRepository.save(session);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SupportSessionResponse getSession(UUID sessionId) {
        return toResponse(getEntity(sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public SupportSession getEntity(UUID sessionId) {
        return supportSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Support session not found: " + sessionId));
    }

    private SupportSessionResponse toResponse(SupportSession session) {
        return SupportSessionResponse.builder()
                .sessionId(session.getId())
                .userId(session.getUser().getId())
                .orderId(session.getOrder() == null ? null : session.getOrder().getId())
                .ticketId(session.getTicket() == null ? null : session.getTicket().getId())
                .createdAt(session.getCreatedAt())
                .build();
    }
}

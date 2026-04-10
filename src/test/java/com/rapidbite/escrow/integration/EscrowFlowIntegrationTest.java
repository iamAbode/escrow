package com.rapidbite.escrow.integration;

import com.rapidbite.escrow.entity.User;
import com.rapidbite.escrow.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EscrowFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SupportMessageRepository supportMessageRepository;
    @Autowired
    private SupportSessionRepository supportSessionRepository;
    @Autowired
    private SupportTicketRepository supportTicketRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private DisputeRepository disputeRepository;
    @Autowired
    private DeliveryConfirmationRepository deliveryConfirmationRepository;
    @Autowired
    private ShipmentRepository shipmentRepository;
    @Autowired
    private EscrowTransactionRepository escrowTransactionRepository;
    @Autowired
    private PaymentLinkRepository paymentLinkRepository;
    @Autowired
    private EscrowOrderRepository escrowOrderRepository;

    private UUID buyerId;
    private UUID sellerId;

    @BeforeEach
    void setup() {
        supportMessageRepository.deleteAll();
        supportSessionRepository.deleteAll();
        supportTicketRepository.deleteAll();
        auditLogRepository.deleteAll();
        refundRepository.deleteAll();
        disputeRepository.deleteAll();
        deliveryConfirmationRepository.deleteAll();
        shipmentRepository.deleteAll();
        escrowTransactionRepository.deleteAll();
        paymentLinkRepository.deleteAll();
        escrowOrderRepository.deleteAll();
        userRepository.deleteAll();

        User buyer = new User();
        buyer.setEmail("buyer@test.com");
        buyer.setFullName("Buyer");
        buyer.setActive(true);
        buyer = userRepository.save(buyer);

        User seller = new User();
        seller.setEmail("seller@test.com");
        seller.setFullName("Seller");
        seller.setActive(true);
        seller = userRepository.save(seller);

        buyerId = buyer.getId();
        sellerId = seller.getId();
    }

    @Test
    void fullHappyPathShouldSucceed() throws Exception {
        UUID orderId = createOrder();
        postJson("/api/payments/" + orderId + "/link", Map.of());
        postJson("/api/payments/" + orderId + "/fund", Map.of("externalReference", "PAY-1"));
        postJson("/api/shipments/" + orderId + "/ship", Map.of("carrier", "DHL", "trackingNumber", "TRK-1"));
        postJson("/api/delivery/" + orderId + "/confirm", Map.of("buyerConfirmed", true));
        postJson("/api/delivery/" + orderId + "/release", Map.of("externalReference", "REL-1"));

        JsonNode timeline = getJson("/api/orders/" + orderId + "/timeline");
        assertTrue(timeline.path("data").path("events").isArray());
        assertTrue(timeline.path("data").path("events").size() > 0);
    }

    @Test
    void disputeRefundFlowShouldSucceed() throws Exception {
        UUID orderId = createOrder();
        postJson("/api/payments/" + orderId + "/link", Map.of());
        postJson("/api/payments/" + orderId + "/fund", Map.of("externalReference", "PAY-2"));
        postJson("/api/disputes/" + orderId + "/raise", Map.of("reason", "Item mismatch"));
        postJson("/api/refunds/" + orderId, Map.of("amount", 50.00, "reason", "Resolved for buyer", "adminOverride", false, "externalReference", "REF-1"));

        JsonNode order = getJson("/api/orders/" + orderId);
        assertTrue(order.path("data").path("status").asText().equals("REFUNDED"));
    }

    @Test
    void supportConversationShouldWorkWithFallback() throws Exception {
        UUID orderId = createOrder();
        JsonNode session = postJson("/api/support/sessions", Map.of("userId", buyerId.toString(), "orderId", orderId.toString()));
        String sessionId = session.path("data").path("sessionId").asText();

        JsonNode response = postJson("/api/support/sessions/" + sessionId + "/messages", Map.of("message", "where is my order"));
        String reply = response.path("data").path("support").path("replyMessage").asText();

        assertTrue(reply.contains("status"));

        JsonNode messages = getJson("/api/support/sessions/" + sessionId + "/messages");
        assertTrue(messages.path("data").isArray());
        assertTrue(messages.path("data").size() >= 2);
    }

    private UUID createOrder() throws Exception {
        JsonNode node = postJson("/api/orders", Map.of(
                "buyerId", buyerId.toString(),
                "sellerId", sellerId.toString(),
                "itemName", "Phone",
                "itemDescription", "Sample",
                "amount", 100.00
        ));
        return UUID.fromString(node.path("data").path("orderId").asText());
    }

    private JsonNode postJson(String path, Object body) throws Exception {
        String content = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is2xxSuccessful())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(content);
    }

    private JsonNode getJson(String path) throws Exception {
        String content = mockMvc.perform(get(path))
                .andExpect(status().is2xxSuccessful())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(content);
    }
}

package com.rapidbite.escrow.entity;

import com.rapidbite.escrow.enums.OrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "escrow_orders")
public class EscrowOrder extends BaseEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false, length = 255)
    private String itemName;

    @Column(length = 1000)
    private String itemDescription;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrderStatus status = OrderStatus.CREATED;

    @OneToMany(mappedBy = "order")
    private List<PaymentLink> paymentLinks = new ArrayList<>();

    @OneToMany(mappedBy = "order")
    private List<EscrowTransaction> transactions = new ArrayList<>();

    @OneToOne(mappedBy = "order")
    private Shipment shipment;

    @OneToMany(mappedBy = "order")
    private List<Dispute> disputes = new ArrayList<>();

    @OneToMany(mappedBy = "order")
    private List<Refund> refunds = new ArrayList<>();

    @OneToMany(mappedBy = "order")
    private List<AuditLog> auditLogs = new ArrayList<>();
}

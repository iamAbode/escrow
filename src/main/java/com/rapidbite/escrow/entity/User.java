package com.rapidbite.escrow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "buyer")
    private List<EscrowOrder> buyerOrders = new ArrayList<>();

    @OneToMany(mappedBy = "seller")
    private List<EscrowOrder> sellerOrders = new ArrayList<>();

    @OneToMany(mappedBy = "createdBy")
    private List<SupportTicket> createdTickets = new ArrayList<>();
}

package com.itk.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.itk.util.PanAttributeConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "card")
@Getter
@Setter
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_pan_enc", nullable = false)
    @Convert(converter = PanAttributeConverter.class)
    private String pan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"cards", "password"})
    private User user;
    
    @Column(name = "pan_hash", nullable = false, unique = true, length = 128)
    private String panHash;

    @Column(name = "last4", length = 4, nullable = false)
    private String last4;

    @Column(name = "holder_name", nullable = false, length = 200)
    private String holderName;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private CardStatus status; 

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
    
    @Column(name = "block_request", nullable = false)
    private boolean blockRequest = false;
    
    public enum CardStatus {
        ACTIVE, BLOCKED, EXPIRED
    }
}

package com.itk.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.itk.model.entities.Card;
import com.itk.model.entities.User;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CardDto {

    private Long id;
    private String pan;
    private String last4;
    private String holderName;
    private LocalDate expirationDate;
    private Card.CardStatus status;
    private BigDecimal balance;
    private User user;

}

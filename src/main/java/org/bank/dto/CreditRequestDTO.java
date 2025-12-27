package org.bank.dto;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@lombok.Data
@AllArgsConstructor
@NoArgsConstructor
public class CreditRequestDTO {
    private String accountId;
    private BigDecimal amount;
    private String currency;
}

package org.bank.events;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class AccountCreditedEvent {
    private final String id;
    private final BigDecimal amount;
    private final String currency;

    public AccountCreditedEvent(String id, BigDecimal amount, String currency) {
        this.id = id;
        this.amount = amount;
        this.currency = currency;
    }
}

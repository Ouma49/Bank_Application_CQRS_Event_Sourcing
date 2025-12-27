package org.bank.events;

import lombok.Getter;
import org.bank.enums.AccountStatus;

import java.math.BigDecimal;

@Getter
public class AccountCreatedEvent {
    private final String id;
    private final BigDecimal initialBalance;
    private final String currency;
    private final AccountStatus status;

    public AccountCreatedEvent(String id, BigDecimal initialBalance, String currency, AccountStatus status) {
        this.id = id;
        this.initialBalance = initialBalance;
        this.currency = currency;
        this.status = status;
    }
}

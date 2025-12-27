package org.bank.commands;

import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Getter
public class CreditAccountCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final BigDecimal amount;
    private final String currency;

    public CreditAccountCommand(String id, BigDecimal amount, String currency) {
        this.id = id;
        this.amount = amount;
        this.currency = currency;
    }
}

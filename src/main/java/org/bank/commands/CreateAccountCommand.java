package org.bank.commands;

import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Getter
public class CreateAccountCommand {
    @TargetAggregateIdentifier
    private final String id;
    private final BigDecimal initialBalance;
    private final String currency;

    public CreateAccountCommand(String id, BigDecimal initialBalance, String currency) {
        this.id = id;
        this.initialBalance = initialBalance;
        this.currency = currency;
    }
}

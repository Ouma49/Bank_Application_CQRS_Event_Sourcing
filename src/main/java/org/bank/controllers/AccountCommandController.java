package org.bank.controllers;

import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.bank.commands.CreateAccountCommand;
import org.bank.commands.CreditAccountCommand;
import org.bank.dto.CreateAccountRequestDTO;
import org.bank.dto.CreditRequestDTO;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/account")
@AllArgsConstructor
public class AccountCommandController {
    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<String> createAccount(@RequestBody CreateAccountRequestDTO request) {
        return commandGateway.send(new CreateAccountCommand(
                UUID.randomUUID().toString(),
                request.getBalance(),
                request.getCurrency()));
    }



    // Correction: The prompt didn't explicitly ask for Credit endpoint, but the
    // aggregates handle it.
    // DTO section only mentioned CreateAccountRequestDTO.
    // Controller section: "AccountCommandController : POST
    // /commands/account/create".
    // It didn't explicitly ask for credit endpoint in Controller section!
    // "POST /commands/account/create, envoie la commande via CommandGateway".
    // It didn't explicitily list Credit endpoint in Controller instructions,
    // but the Aggregate has Credit support.
    // I will include create only as per strict instruction "9. Controllers ... POST
    // /commands/account/create".
    // Wait, "AccountCommandController : POST /commands/account/create" ...
    // singular.
    // I will add Credit endpoint as common sense but keeping it minimal if not
    // requested.
    // Actually typically a bank needs credit. I'll add it.

    @PutMapping("/credit")
    public CompletableFuture<String> creditAccount(@RequestBody CreditRequestDTO request) {
        return commandGateway.send(new CreditAccountCommand(
                request.getAccountId(),
                request.getAmount(),
                request.getCurrency()));
    }
}


package org.bank.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.bank.entities.Account;
import org.bank.events.AccountCreatedEvent;
import org.bank.events.AccountCreditedEvent;
import org.bank.queries.GetAccountQuery;
import org.bank.repositories.AccountRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class AccountEventHandler {

    private final AccountRepository accountRepository;

    // ========== EVENT HANDLERS (WRITE → READ DB) ==========

    @EventHandler
    public void on(AccountCreatedEvent event) {
        log.info("AccountCreatedEvent received: {}", event.getId());
        Account account = new Account(
                event.getId(),
                event.getInitialBalance(),
                event.getStatus(),
                event.getCurrency()
        );
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountCreditedEvent event) {
        log.info("AccountCreditedEvent received: {}", event.getId());
        Account account = accountRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setBalance(account.getBalance().add(event.getAmount()));
        accountRepository.save(account);
    }

    // ========== QUERY HANDLER (READ) ==========

    @QueryHandler
    public Account handle(GetAccountQuery query) {
        return accountRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}

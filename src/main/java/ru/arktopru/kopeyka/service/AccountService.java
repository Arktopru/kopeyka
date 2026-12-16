package ru.arktopru.kopeyka.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.arktopru.kopeyka.domain.Account;
import ru.arktopru.kopeyka.domain.AccountRepository;
import ru.arktopru.kopeyka.domain.LedgerEntry;
import ru.arktopru.kopeyka.domain.LedgerEntryRepository;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final LedgerEntryRepository entries;

    public AccountService(AccountRepository accounts, LedgerEntryRepository entries) {
        this.accounts = accounts;
        this.entries = entries;
    }

    @Transactional
    public Account create(String currency, String title) {
        return accounts.save(new Account(
                currency.toUpperCase(Locale.ROOT),
                title,
                Instant.now()
        ));
    }

    @Transactional(readOnly = true)
    public List<Account> list() {
        return accounts.findAll();
    }

    @Transactional
    public LedgerEntry post(UUID accountId, long amount, String txnId, String description) {
        if (amount == 0) {
            throw new ZeroAmountException();
        }
        Account account = requireAccount(accountId);
        return entries.save(new LedgerEntry(account, -amount, txnId, description, Instant.now()));
    }

    @Transactional(readOnly = true)
    public long balance(UUID accountId) {
        requireAccount(accountId);
        return entries.balanceOf(accountId);
    }

    private Account requireAccount(UUID accountId) {
        return accounts.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}

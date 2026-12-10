package ru.arktopru.kopeyka.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.arktopru.kopeyka.service.AccountService;
import ru.arktopru.kopeyka.web.dto.AccountResponse;
import ru.arktopru.kopeyka.web.dto.BalanceResponse;
import ru.arktopru.kopeyka.web.dto.CreateAccountRequest;
import ru.arktopru.kopeyka.web.dto.CreateEntryRequest;
import ru.arktopru.kopeyka.web.dto.EntryResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest request) {
        return AccountResponse.from(service.create(request.currency(), request.title()));
    }

    @GetMapping
    public List<AccountResponse> list() {
        return service.list().stream().map(AccountResponse::from).toList();
    }

    @PostMapping("/{id}/entries")
    @ResponseStatus(HttpStatus.CREATED)
    public EntryResponse post(@PathVariable UUID id, @Valid @RequestBody CreateEntryRequest request) {
        return EntryResponse.from(service.post(id, request.amount(), request.txnId(), request.description()));
    }

    @GetMapping("/{id}/balance")
    public BalanceResponse balance(@PathVariable UUID id) {
        return new BalanceResponse(id, service.balance(id));
    }
}

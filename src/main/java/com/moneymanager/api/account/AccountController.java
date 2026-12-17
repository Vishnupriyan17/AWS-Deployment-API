package com.moneymanager.api.account;

import com.moneymanager.api.account.dto.AccountRequest;
import com.moneymanager.api.account.dto.AccountResponseDTO;
import com.moneymanager.api.util.CurrentUser;
import com.moneymanager.api.util.Response;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/get-all")
    public ResponseEntity<Response<List<AccountResponseDTO>>> getAll() {
        return Response.ok("Fetched accounts successfully", accountService.getAll(CurrentUser.id()));
    }

    @PostMapping("/create")
    public ResponseEntity<Response<AccountResponseDTO>> create(@Valid @RequestBody AccountRequest request) {
        return Response.ok("Account created successfully", accountService.create(CurrentUser.id(), request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Response<AccountResponseDTO>> update(@PathVariable Long id, @Valid @RequestBody AccountRequest request) {
        return Response.ok("Account updated successfully", accountService.update(id, CurrentUser.id(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Void>> delete(@PathVariable Long id) {
        accountService.delete(id, CurrentUser.id());
        return Response.ok("Account deleted successfully", null);
    }
}

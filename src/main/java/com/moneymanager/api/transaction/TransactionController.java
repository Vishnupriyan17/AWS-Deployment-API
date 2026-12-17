package com.moneymanager.api.transaction;

import com.moneymanager.api.transaction.dto.PageDTO;
import com.moneymanager.api.transaction.dto.SummaryResponseDTO;
import com.moneymanager.api.transaction.dto.TransactionRequest;
import com.moneymanager.api.transaction.dto.TransactionResponseDTO;
import com.moneymanager.api.util.CurrentUser;
import com.moneymanager.api.util.Response;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /** Newest first. from/to are inclusive dates (yyyy-MM-dd); q searches the note. */
    @GetMapping("/get-all")
    public ResponseEntity<Response<PageDTO<TransactionResponseDTO>>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Response.ok("Fetched transactions successfully", transactionService.search(
                CurrentUser.id(), from, to, type, accountId, categoryId, q, page, size));
    }

    @GetMapping("/summary")
    public ResponseEntity<Response<SummaryResponseDTO>> summary(@RequestParam int year, @RequestParam int month) {
        return Response.ok("Fetched summary successfully", transactionService.summary(CurrentUser.id(), year, month));
    }

    @PostMapping("/create")
    public ResponseEntity<Response<TransactionResponseDTO>> create(@Valid @RequestBody TransactionRequest request) {
        return Response.ok("Transaction created successfully", transactionService.create(CurrentUser.id(), request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Response<TransactionResponseDTO>> update(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        return Response.ok("Transaction updated successfully", transactionService.update(id, CurrentUser.id(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Void>> delete(@PathVariable Long id) {
        transactionService.delete(id, CurrentUser.id());
        return Response.ok("Transaction deleted successfully", null);
    }
}

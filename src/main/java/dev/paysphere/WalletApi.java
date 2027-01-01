package dev.paysphere;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class WalletApi {
    record WalletView(long id, String label, long balance) {}
    record TransferRequest(@NotNull UUID requestId, @Positive long sender,
        @Positive long recipient, @Min(1) @Max(WalletRules.LIMIT) long credits) {}
    record TransferView(UUID id, long sender, long recipient, long credits, Instant createdAt) {
        static TransferView from(TransferEntry entry) {
            return new TransferView(entry.id, entry.sender, entry.recipient, entry.credits, entry.createdAt);
        }
    }

    private final WalletRepository wallets;
    private final TransferRepository entries;
    private final Ledger ledger;

    WalletApi(WalletRepository wallets, TransferRepository entries, Ledger ledger) {
        this.wallets = wallets;
        this.entries = entries;
        this.ledger = ledger;
    }

    @GetMapping("/wallets")
    List<WalletView> wallets() {
        return wallets.findAll(Sort.by("id")).stream()
            .map(wallet -> new WalletView(wallet.id, wallet.label, wallet.balance)).toList();
    }

    @GetMapping("/transfers")
    List<TransferView> transfers() {
        return entries.findTop100ByOrderByCreatedAtDescIdDesc().stream().map(TransferView::from).toList();
    }

    @PostMapping(value = "/transfers", consumes = MediaType.APPLICATION_JSON_VALUE)
    TransferView transfer(@Valid @RequestBody TransferRequest request) {
        return TransferView.from(ledger.transfer(request.requestId(), request.sender(), request.recipient(), request.credits()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ProblemDetail> rejected(ResponseStatusException error) {
        var problem = ProblemDetail.forStatusAndDetail(error.getStatusCode(), error.getReason());
        return ResponseEntity.status(error.getStatusCode()).body(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> conflict() {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ledger constraint rejected the transfer.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }
}

package dev.paysphere;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class Ledger {
    private final WalletRepository wallets;
    private final TransferRepository entries;
    private final EntityManager entityManager;

    Ledger(WalletRepository wallets, TransferRepository entries, EntityManager entityManager) {
        this.wallets = wallets;
        this.entries = entries;
        this.entityManager = entityManager;
    }

    @Transactional
    public TransferEntry transfer(UUID requestId, long sender, long recipient, long credits) {
        if (sender == recipient) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose different wallets.");
        }

        // Lock wallets in the same order for transfers in either direction.
        Wallet first = requireWallet(Math.min(sender, recipient));
        Wallet second = requireWallet(Math.max(sender, recipient));
        TransferEntry previous = entries.findById(requestId).orElse(null);
        if (previous != null) {
            if (previous.sender != sender || previous.recipient != recipient || previous.credits != credits) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Request ID already used.");
            }
            return previous;
        }

        Wallet from = first.id == sender ? first : second;
        Wallet to = first.id == recipient ? first : second;
        if (!WalletRules.canTransfer(from.balance, to.balance, credits)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient credits or destination balance limit.");
        }
        WalletRules.Balances next = WalletRules.move(from.balance, to.balance, credits);
        from.balance = next.sender();
        to.balance = next.recipient();

        // Explicit insert matters: a racing duplicate UUID must abort the whole transaction.
        TransferEntry entry = new TransferEntry(requestId, sender, recipient, credits, Instant.now());
        entityManager.persist(entry);
        entityManager.flush();
        return entry;
    }

    private Wallet requireWallet(long id) {
        return wallets.lockById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found."));
    }
}

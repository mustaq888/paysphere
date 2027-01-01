package dev.paysphere;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(name = "transfer_entry")
class TransferEntry {
    @Id UUID id;
    long sender;
    long recipient;
    long credits;
    @Column(name = "created_at")
    Instant createdAt;

    protected TransferEntry() {}

    TransferEntry(UUID id, long sender, long recipient, long credits, Instant createdAt) {
        this.id = id;
        this.sender = sender;
        this.recipient = recipient;
        this.credits = credits;
        this.createdAt = createdAt;
    }
}

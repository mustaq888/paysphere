package dev.paysphere;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface TransferRepository extends JpaRepository<TransferEntry, UUID> {
    List<TransferEntry> findTop100ByOrderByCreatedAtDescIdDesc();
}

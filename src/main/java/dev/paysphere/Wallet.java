package dev.paysphere;

import jakarta.persistence.*;

@Entity
@Table(name = "wallet")
class Wallet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String label;
    long balance;

    protected Wallet() {}
}

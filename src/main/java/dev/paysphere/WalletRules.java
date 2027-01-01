package dev.paysphere;

final class WalletRules {
    static final long LIMIT = 1_000_000_000L;

    private WalletRules() {}

    static boolean canTransfer(long senderBalance, long recipientBalance, long credits) {
        return credits > 0 && credits <= senderBalance && credits <= LIMIT - recipientBalance;
    }

    record Balances(long sender, long recipient) {}

    static Balances move(long senderBalance, long recipientBalance, long credits) {
        if (!canTransfer(senderBalance, recipientBalance, credits)) {
            throw new IllegalArgumentException("Transfer would exceed the available balance or wallet limit.");
        }
        return new Balances(senderBalance - credits, recipientBalance + credits);
    }
}

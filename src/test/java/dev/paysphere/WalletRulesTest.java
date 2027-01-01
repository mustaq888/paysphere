package dev.paysphere;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WalletRulesTest {
    @Test void movesCreditsWithoutChangingTheirTotal() {
        assertEquals(new WalletRules.Balances(70, 50), WalletRules.move(100, 20, 30));
    }

    @Test void rejectsInsufficientBalanceAndOverflow() {
        assertThrows(IllegalArgumentException.class, () -> WalletRules.move(29, 20, 30));
        assertThrows(IllegalArgumentException.class, () -> WalletRules.move(100, WalletRules.LIMIT - 5, 6));
        assertThrows(IllegalArgumentException.class, () -> WalletRules.move(100, 20, 0));
    }
}

package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// tests sur le paiement et les points fidelite
class PaiementTest {

    Clock horloge = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    Product vin = new Product("V01", "Vin", 1500, false);
    Catalogue catalogue = new InMemoryCatalogue(List.of(vin));
    Scale balance = mock(Scale.class);
    PaymentTerminal terminal = mock(PaymentTerminal.class);
    ReceiptPrinter imprimante = mock(ReceiptPrinter.class);
    Checkout caisse;
    Coupon coupon = new Coupon("TEST5", 500, 1000, LocalDate.of(2026, 12, 31));
    
    @BeforeEach
    void init() {
        caisse = new Checkout(catalogue, List.of(), balance, terminal, imprimante, horloge);
    }

    // le terminal doit etre debite du total (avec les remises), pas du sous-total
    @Test
    void terminalChargesTheTotal() {
        when(terminal.charge(anyInt())).thenReturn(true);
        caisse.scan("V01");
        caisse.applyCoupon(coupon);
        caisse.pay();
        verify(terminal).charge(1000);
    }

    // si la carte est refusee, on ne doit pas gagner de points
    @Test
    void refusedPaymentGivesNoPoints() {
        when(terminal.charge(anyInt())).thenReturn(false);
        caisse.scanLoyaltyCard(100);
        caisse.scan("V01");
        caisse.pay();
        assertThat(caisse.loyaltyPoints()).isEqualTo(100);
    }

    // les points se calculent sur le total apres remise : 10 euros -> 10 points
    @Test
    void pointsAreOnTheTotal() {
        caisse.scan("V01");
        caisse.applyCoupon(coupon);
        assertThat(caisse.pointsEarned()).isEqualTo(10);
    }

    // payer un panier vide : exception et le terminal n'est pas appele
    @Test
    void cannotPayEmptyBasket() {
        assertThatThrownBy(() -> caisse.pay())
                .isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(terminal);
    }
}

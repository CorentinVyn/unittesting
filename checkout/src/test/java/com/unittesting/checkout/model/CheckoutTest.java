package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CheckoutTest {

    Clock horloge = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    Product vin = new Product("V01", "Vin", 1500, false);
    Catalogue catalogue = new InMemoryCatalogue(List.of(vin));
    Scale balance = mock(Scale.class);
    PaymentTerminal terminal = mock(PaymentTerminal.class);
    ReceiptPrinter imprimante = mock(ReceiptPrinter.class);
    Checkout caisse;

    @BeforeEach
    void init() {
        caisse = new Checkout(catalogue, List.of(), balance, terminal, imprimante, horloge);
    }

    Coupon coupon = new Coupon("TEST5", 500, 1000, LocalDate.of(2026, 12, 31));

    @Test
    void totalJamaisNegatifQuandOnVideLePanier() {
        caisse.scan("V01");
        assertThat(caisse.applyCoupon(coupon)).isTrue();
        caisse.cancel("V01");
        assertThat(caisse.lines()).isEmpty();
        assertThat(caisse.total()).isEqualTo(0);
    }
}

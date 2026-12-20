package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

// tests sur le ticket de caisse imprime quand on paye
class ReceiptTest {

    Clock horloge = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    Product vin = new Product("V01", "Vin", 1500, false);
    Product cafe = new Product("K01", "Cafe", 365, false);
    Catalogue catalogue = new InMemoryCatalogue(List.of(vin, cafe));
    Scale balance = mock(Scale.class);
    PaymentTerminal terminal = mock(PaymentTerminal.class);
    ReceiptPrinter imprimante = mock(ReceiptPrinter.class);
    Checkout caisse;

    @BeforeEach
    void init() {
        caisse = new Checkout(catalogue, List.of(), balance, terminal, imprimante, horloge);
    }

    Receipt ticketImprime() {
        ArgumentCaptor<Receipt> captor = ArgumentCaptor.forClass(Receipt.class);
        verify(imprimante).print(captor.capture());
        return captor.getValue();
    }

    @Test
    void paiementAccepteImprimeLeTicket() {
        when(terminal.charge(anyInt())).thenReturn(true);
        caisse.scan("V01");
        caisse.pay();
        Receipt ticket = ticketImprime();
        assertThat(ticket.lines()).hasSize(1);
        assertThat(ticket.lines().get(0).product()).isEqualTo(vin);
        assertThat(ticket.total()).isEqualTo(1500);
    }

    @Test
    void paiementRefusePasDeTicket() {
        when(terminal.charge(anyInt())).thenReturn(false);
        caisse.scan("V01");
        caisse.pay();
        verify(imprimante, never()).print(any());
    }

    @Test
    void ticketAvecCoupon() {
        when(terminal.charge(anyInt())).thenReturn(true);
        caisse.scan("V01");
        caisse.applyCoupon(new Coupon("TEST5", 500, 1000, LocalDate.of(2026, 12, 31)));
        caisse.pay();
        Receipt ticket = ticketImprime();
        assertThat(ticket.discounts()).hasSize(1);
        assertThat(ticket.discounts().get(0).amount()).isEqualTo(500);
        assertThat(ticket.total()).isEqualTo(1000);
    }

    @Test
    void pointsSurLeTicket() {
        when(terminal.charge(anyInt())).thenReturn(true);
        caisse.scan("K01");
        caisse.pay();
        assertThat(ticketImprime().pointsEarned()).isEqualTo(4);
    }
}

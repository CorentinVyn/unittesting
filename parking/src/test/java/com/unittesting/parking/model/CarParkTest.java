package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class CarParkTest {

    // le 15 janvier 2026 a 10h00 a Paris (9h00 en UTC), en journee
    HorlogeDeTest horloge = new HorlogeDeTest(Instant.parse("2026-01-15T09:00:00Z"), ZoneId.of("Europe/Paris"));
    Barrier barriereEntree = mock(Barrier.class);
    Barrier barriereSortie = mock(Barrier.class);
    TicketPrinter imprimante = mock(TicketPrinter.class);
    PaymentTerminal terminal = mock(PaymentTerminal.class);
    CarPark createCarPark(int capacite) {
        return new CarPark(capacite, horloge, new Tariff(), barriereEntree, barriereSortie, imprimante, terminal);
    }

    // ---------- entree ----------

    // parking d'une place -> la 2e voiture n'a pas de ticket
    @Test
    void fullCarParkGivesNoTicket() {
        CarPark parking = createCarPark(1);
        parking.enter();
        assertThat(parking.enter()).isEmpty();
    }

    // parking complet -> la barriere ne s'ouvre que pour la 1re voiture
    @Test
    void fullCarParkBarrierStaysClosed() {
        CarPark parking = createCarPark(1);
        parking.enter();
        parking.enter();
        verify(barriereEntree, times(1)).open();
    }

    // ---------- sortie ----------

    // quand une voiture sort sa place est liberée
    @Test
    void exitFreesTheSpace() {
        CarPark parking = createCarPark(2);
        Ticket ticket = parking.enter().get();
        parking.exit(ticket);
        assertThat(parking.freeSpaces()).isEqualTo(2);
    }

    // un ticket ne sert qu'une fois pour sortir
    @Test
    void ticketWorksOnlyOnce() {
        CarPark parking = createCarPark(2);
        Ticket ticket = parking.enter().get();
        parking.exit(ticket);
        assertThat(parking.exit(ticket)).isFalse();
        verify(barriereSortie, times(1)).open();
    }

    // ---------- montant du et paiement ----------

    // on a paye 4,80 € puis on a trop attendu -> on ne paye que le complement
    @Test
    void amountDueMinusAlreadyPaid() {
        when(terminal.charge(anyInt())).thenReturn(true);
        CarPark parking = createCarPark(2);
        Ticket ticket = parking.enter().get();          // entree 10h00
        horloge.advance(Duration.ofMinutes(90));        // 11h30 : 2 heures de jour = 4,80 €
        parking.pay(ticket);
        horloge.advance(Duration.ofMinutes(60));        // 12h30 : 3 heures = 7,20 €
        assertThat(parking.amountDue(ticket)).isEqualTo(240);
    }

    // carte refusee -> le ticket n'est pas paye
    @Test
    void refusedPaymentTicketNotPaid() {
        when(terminal.charge(anyInt())).thenReturn(false);
        CarPark parking = createCarPark(2);
        Ticket ticket = parking.enter().get();
        horloge.advance(Duration.ofMinutes(90));
        assertThat(parking.pay(ticket)).isFalse();
        assertThat(ticket.isPaid()).isFalse();
    }

    // rien a payer (moins de 15 min) -> on ne touche pas au terminal
    @Test
    void nothingToPayNoTerminal() {
        CarPark parking = createCarPark(2);
        Ticket ticket = parking.enter().get();
        assertThat(parking.pay(ticket)).isTrue();
        assertThat(ticket.isPaid()).isTrue();
        verifyNoInteractions(terminal);
    }

    // ticket perdu -> le forfait est de 25,00 €
    @Test
    void lostTicketCosts25Euros() {
        when(terminal.charge(anyInt())).thenReturn(true);
        CarPark parking = createCarPark(2);
        parking.lostTicket();
        verify(terminal).charge(2500);
    }
}

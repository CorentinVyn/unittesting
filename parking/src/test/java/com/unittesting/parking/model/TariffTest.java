package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

class TariffTest {

    Tariff tarif = new Tariff();
    ZoneId paris = ZoneId.of("Europe/Paris");

    // 15 minutes pile -> c'est encore gratuit
    @Test
    void exactly15MinutesIsFree() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 1, 15, 10, 0, 0, 0, paris);
        ZonedDateTime sortie = entree.plusMinutes(15);
        assertThat(tarif.price(entree, sortie)).isEqualTo(0);
    }
}

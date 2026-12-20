package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A first test to start from. Add yours next to it. */
class MoneyTest {

    @Test
    void formatsEurosAndCents() {
        assertThat(Money.format(960)).isEqualTo("9,60 €");
    }

    // toujours deux chiffres pour les centimes
    @ParameterizedTest
    @CsvSource({"5,   '0,05 €'","100, '1,00 €'","960, '9,60 €'"})
    void alwaysTwoDigitsForCents(int centimes, String attendu) {
        assertThat(Money.format(centimes)).isEqualTo(attendu);
    }
}

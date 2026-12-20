package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MoneyTest {

    @Test
    void formatsEurosAndCents() {
        assertThat(Money.format(130)).isEqualTo("1,30 €");
    }

    @ParameterizedTest
    @CsvSource({"5,'0,05 €'","2133,'21,33 €'","-180, '-1,80 €'","-5,'-0,05 €'"})
    void formatsAmounts(int cents, String expected) {
        assertThat(Money.format(cents)).isEqualTo(expected);
    }
}

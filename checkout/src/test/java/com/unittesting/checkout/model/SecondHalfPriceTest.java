package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SecondHalfPriceTest {

    Product chocolat = new Product("C01", "Chocolat", 200, false);
    SecondHalfPrice promo = new SecondHalfPrice("C01");

    @Test
    void uneTablettePasDeReduc() {
        Line ligne = new Line(chocolat, 1, 0);
        Optional<Discount> reduc = promo.apply(List.of(ligne), 200);
        assertThat(reduc).isEmpty();
    }

    @Test
    void deuxTablettesUneReduc() {
        Line ligne = new Line(chocolat, 2, 0);
        Optional<Discount> reduc = promo.apply(List.of(ligne), 400);
        assertThat(reduc.get().amount()).isEqualTo(100);
    }

    @Test
    void troisTablettesUneSeuleReduc() {
        Line ligne = new Line(chocolat, 3, 0);
        Optional<Discount> reduc = promo.apply(List.of(ligne), 600);
        assertThat(reduc.get().amount()).isEqualTo(100);
    }
}

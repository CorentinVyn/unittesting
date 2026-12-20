package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void produitValide() {
        Product p = new Product("123", "Yaourt", 250, false);
        assertThat(p.code()).isEqualTo("123");
        assertThat(p.name()).isEqualTo("Yaourt");
        assertThat(p.price()).isEqualTo(250);
        assertThat(p.byWeight()).isFalse();
    }
    @Test
    void produitAuPoids() {
        Product p = new Product("456", "Pommes", 199, true);
        assertThat(p.byWeight()).isTrue();
    }
    @Test
    void codeNull() {
        assertThatThrownBy(() -> new Product(null, "Yaourt", 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void codeVide() {
        assertThatThrownBy(() -> new Product("", "Yaourt", 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void codeAvecEspaces() {
        assertThatThrownBy(() -> new Product("   ", "Yaourt", 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void nomNull() {
        assertThatThrownBy(() -> new Product("123", null, 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void nomVide() {
        assertThatThrownBy(() -> new Product("123", "", 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void nomAvecEspaces() {
        assertThatThrownBy(() -> new Product("123", "  ", 250, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void prixNegatif() {
        assertThatThrownBy(() -> new Product("123", "Yaourt", -1, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void prixZero() {
        assertThatThrownBy(() -> new Product("123", "Yaourt", 0, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void prixUnCentime() {
        Product p = new Product("123", "Yaourt", 1, false);
        assertThat(p.price()).isEqualTo(1);
    }
}

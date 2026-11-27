package com.example.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {
    @Test
    void productListContainsExpectedInventory() {
        String products = App.productsJson();

        assertTrue(products.contains("COFFEE-001"));
        assertTrue(products.contains("Green Tea"));
        assertTrue(products.contains("\"quantity\":7"));
    }
}

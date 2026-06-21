package com.greensqa.generator.strategy;

import java.util.concurrent.ThreadLocalRandom;

/**
 * PATRÓN STRATEGY - Estrategia concreta para menores de edad.
 * Genera documento a partir de 11000000.
 */
public class MinorDocumentStrategy implements DocumentGeneratorStrategy {

    @Override
    public String generate() {
        // Menores: a partir de 11000000
        long doc = ThreadLocalRandom.current().nextLong(11000000L, 20000000L);
        return String.valueOf(doc);
    }
}

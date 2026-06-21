package com.greensqa.generator.strategy;

import java.util.concurrent.ThreadLocalRandom;

/**
 * PATRÓN STRATEGY - Estrategia concreta para mayores de edad.
 * Genera documento con más de 8 y menos de 12 dígitos.
 */
public class AdultDocumentStrategy implements DocumentGeneratorStrategy {

    @Override
    public String generate() {
        // Dígitos: 9, 10 u 11 (mayor a 8, menor a 12)
        int digits = ThreadLocalRandom.current().nextInt(9, 12);
        long min = (long) Math.pow(10, digits - 1);
        long max = (long) Math.pow(10, digits) - 1;
        long doc = min + ThreadLocalRandom.current().nextLong(max - min + 1);
        return String.valueOf(doc);
    }
}

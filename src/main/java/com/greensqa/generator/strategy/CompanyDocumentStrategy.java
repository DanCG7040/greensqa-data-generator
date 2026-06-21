package com.greensqa.generator.strategy;

import java.util.concurrent.ThreadLocalRandom;

/**
 * PATRÓN STRATEGY - Estrategia concreta para empresas.
 * El documento debe iniciar por "9".
 */
public class CompanyDocumentStrategy implements DocumentGeneratorStrategy {

    @Override
    public String generate() {
        // NIT empresarial: empieza por "9", entre 9 y 11 dígitos totales
        int extraDigits = ThreadLocalRandom.current().nextInt(8, 11); // 8-10 dígitos extras
        StringBuilder sb = new StringBuilder("9");
        for (int i = 0; i < extraDigits; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(0, 10));
        }
        return sb.toString();
    }
}

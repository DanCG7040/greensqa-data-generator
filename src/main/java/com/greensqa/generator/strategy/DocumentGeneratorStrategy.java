package com.greensqa.generator.strategy;

/**
 * PATRÓN DE DISEÑO: STRATEGY
 * Define la interfaz para distintos algoritmos de generación de documentos.
 * Permite cambiar el algoritmo en tiempo de ejecución sin modificar el código cliente.
 */
public interface DocumentGeneratorStrategy {
    String generate();
}

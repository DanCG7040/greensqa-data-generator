package com.greensqa.generator.factory;

import com.greensqa.generator.model.Person;

/**
 * PATRÓN DE DISEÑO: ABSTRACT FACTORY
 * Define el contrato para crear distintos tipos de Person.
 * Desacopla la creación del objeto de su uso.
 */
public interface PersonFactory {
    Person create();
}

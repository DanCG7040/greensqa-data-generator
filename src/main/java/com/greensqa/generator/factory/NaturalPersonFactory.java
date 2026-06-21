package com.greensqa.generator.factory;

import com.github.javafaker.Faker;
import com.greensqa.generator.model.NaturalPerson;
import com.greensqa.generator.model.Person;
import com.greensqa.generator.strategy.AdultDocumentStrategy;
import com.greensqa.generator.strategy.DocumentGeneratorStrategy;
import com.greensqa.generator.strategy.MinorDocumentStrategy;
import com.greensqa.generator.util.LocationData;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PATRÓN FACTORY - Crea instancias de NaturalPerson con datos coherentes.
 * Usa la estrategia correcta de documento según la edad generada.
 */
public class NaturalPersonFactory implements PersonFactory {

    private final Faker faker = new Faker(new Locale("es"));

    @Override
    public Person create() {
        int age = ThreadLocalRandom.current().nextInt(11, 80); // >10 y <80

        // STRATEGY: selecciona  según edad
        DocumentGeneratorStrategy strategy = (age < 18)
                ? new MinorDocumentStrategy()
                : new AdultDocumentStrategy();

        String documentId = strategy.generate();

        // País e idioma
        String[] location = LocationData.randomLocation();
        String country = location[0];
        String city    = location[1];
        String language = LocationData.languageFor(country);

        return new NaturalPerson(
                faker.name().firstName(),
                faker.name().lastName(),
                documentId,
                age,
                city,
                country,
                language
        );
    }
}

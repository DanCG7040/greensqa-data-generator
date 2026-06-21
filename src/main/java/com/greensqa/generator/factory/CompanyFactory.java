package com.greensqa.generator.factory;

import com.github.javafaker.Faker;
import com.greensqa.generator.model.Company;
import com.greensqa.generator.model.Person;
import com.greensqa.generator.strategy.CompanyDocumentStrategy;
import com.greensqa.generator.util.LocationData;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PATRÓN FACTORY - Crea instancias de Company.
 * Las empresas no tienen apellido y su documento inicia en "9".
 */
public class CompanyFactory implements PersonFactory {

    private final Faker faker = new Faker(new Locale("es"));

    @Override
    public Person create() {
        int age = ThreadLocalRandom.current().nextInt(11, 80);

        CompanyDocumentStrategy strategy = new CompanyDocumentStrategy();
        String documentId = strategy.generate();

        String[] location = LocationData.randomLocation();
        String country  = location[0];
        String city     = location[1];
        String language = LocationData.languageFor(country);

        return new Company(
                faker.company().name(),
                documentId,
                age,
                city,
                country,
                language
        );
    }
}

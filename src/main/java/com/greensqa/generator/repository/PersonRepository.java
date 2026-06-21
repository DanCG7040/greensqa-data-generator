package com.greensqa.generator.repository;

import com.greensqa.generator.model.Person;
import java.util.List;

/**
 * SOLID - DIP (Dependency Inversion Principle):
 * Los módulos de alto nivel dependen de esta abstracción, no de implementaciones concretas.
 *
 * SOLID - ISP (Interface Segregation Principle):
 * Interfaz enfocada solo en operaciones de persistencia de Person.
 */
public interface PersonRepository {

    void save(Person person);

    void saveAll(List<Person> persons);

    List<Person> findAll();

    boolean existsByFullName(String fullName);

    boolean existsByDocumentId(String documentId);

    void deleteAll();

    int count();
}

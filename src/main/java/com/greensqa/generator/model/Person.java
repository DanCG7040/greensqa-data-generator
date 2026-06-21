package com.greensqa.generator.model;

/**
 * PILAR: HERENCIA + ENCAPSULAMIENTO
 * Hereda de BaseEntity y encapsula sus atributos con acceso controlado via getters/setters.
 * Es la clase padre de NaturalPerson y Company.
 */
public abstract class Person extends BaseEntity {

    // ENCAPSULAMIENTO: atributos privados, acceso solo por métodos públicos
    private String name;
    private String documentId;
    private int age;
    private String city;
    private String country;
    private String language;

    public Person() {}

    public Person(String name, String documentId, int age, String city, String country, String language) {
        this.name = name;
        this.documentId = documentId;
        this.age = age;
        this.city = city;
        this.country = country;
        this.language = language;
    }

    // ENCAPSULAMIENTO: getters y setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    // Método abstracto que cada subclase debe implementar (POLIMORFISMO)
    public abstract String getLastName();
    public abstract String getFullName();
}

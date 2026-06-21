package com.greensqa.generator.model;

/**
 * PILAR: HERENCIA
 * Extiende Person. Representa una persona natural (tiene apellido).
 *
 * PILAR: POLIMORFISMO
 * Implementa getLastName() y getFullName() de forma distinta a Company.
 */
public class NaturalPerson extends Person {

    private String lastName;

    public NaturalPerson() {}

    public NaturalPerson(String name, String lastName, String documentId, int age,
                         String city, String country, String language) {
        super(name, documentId, age, city, country, language);
        this.lastName = lastName;
    }

    @Override
    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public String getFullName() {
        return getName() + " " + lastName;
    }

    @Override
    public String getEntityType() {
        return "NaturalPerson";
    }

    /**
     * POLIMORFISMO: validación específica para persona natural.
     * Edad entre 10 y 80, documento según si es menor o mayor de edad.
     */
    @Override
    public boolean isValid() {
        if (getAge() <= 10 || getAge() >= 80) return false;
        if (getDocumentId() == null || getDocumentId().isEmpty()) return false;
        if (!getCountry().equalsIgnoreCase("Colombia") && getLanguage().equalsIgnoreCase("Español")) return false;

        // Menores: doc >= 11000000
        if (getAge() < 18) {
            try {
                long doc = Long.parseLong(getDocumentId());
                return doc >= 11000000;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        // Mayores: entre 8 y 12 dígitos (exclusivo)
        String doc = getDocumentId();
        return doc.length() > 8 && doc.length() < 12;
    }

    @Override
    public String toCsvRow() {
        return String.join(",",
                String.valueOf(getId()),
                getName(),
                lastName,
                getDocumentId(),
                String.valueOf(getAge()),
                getCity(),
                getCountry(),
                getLanguage(),
                getEntityType()
        );
    }
}

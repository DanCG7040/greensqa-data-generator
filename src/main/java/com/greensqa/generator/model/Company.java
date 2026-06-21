package com.greensqa.generator.model;

/**
 * PILAR: HERENCIA + POLIMORFISMO
 * Extiende Person. Las empresas NO tienen apellido (retorna vacío).
 * Su documento siempre empieza por "9".
 */
public class Company extends Person {

    public Company() {}

    public Company(String name, String documentId, int age,
                   String city, String country, String language) {
        super(name, documentId, age, city, country, language);
    }

    /**
     * POLIMORFISMO: para Company, apellido es vacío según el enunciado.
     */
    @Override
    public String getLastName() {
        return "";
    }

    @Override
    public String getFullName() {
        return getName(); // Solo el nombre de la empresa
    }

    @Override
    public String getEntityType() {
        return "Company";
    }

    /**
     * POLIMORFISMO: validación específica para empresa.
     * Documento debe empezar por "9".
     */
    @Override
    public boolean isValid() {
        if (getAge() <= 10 || getAge() >= 80) return false;
        if (getDocumentId() == null || !getDocumentId().startsWith("9")) return false;
        if (!getCountry().equalsIgnoreCase("Colombia") && getLanguage().equalsIgnoreCase("Español")) return false;
        return true;
    }

    @Override
    public String toCsvRow() {
        return String.join(",",
                String.valueOf(getId()),
                getName(),
                "",  // Apellido vacío para empresa
                getDocumentId(),
                String.valueOf(getAge()),
                getCity(),
                getCountry(),
                getLanguage(),
                getEntityType()
        );
    }
}

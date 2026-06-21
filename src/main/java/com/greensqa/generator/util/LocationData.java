package com.greensqa.generator.util;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utilidad con datos de países, ciudades e idiomas.
 * Respeta la regla: si el país NO es Colombia, el idioma NO puede ser Español.
 */
public class LocationData {

    // Mapa: país -> {ciudad1, ciudad2, ...}
    private static final Map<String, List<String>> COUNTRY_CITIES = Map.of(
            "Colombia",  List.of("Bogotá", "Medellín", "Cali", "Barranquilla", "Ibagué"),
            "México",    List.of("Ciudad de México", "Guadalajara", "Monterrey", "Puebla"),
            "Argentina", List.of("Buenos Aires", "Córdoba", "Rosario", "Mendoza"),
            "Brasil",    List.of("São Paulo", "Río de Janeiro", "Brasília", "Salvador"),
            "Chile",     List.of("Santiago", "Valparaíso", "Concepción", "Antofagasta"),
            "Perú",      List.of("Lima", "Arequipa", "Trujillo", "Cusco"),
            "Estados Unidos", List.of("New York", "Los Angeles", "Chicago", "Miami"),
            "Francia",   List.of("París", "Lyon", "Marsella", "Niza"),
            "Alemania",  List.of("Berlín", "Múnich", "Hamburgo", "Colonia"),
            "Italia",    List.of("Roma", "Milán", "Florencia", "Venecia")
    );

    // Idioma principal por país (NO puede ser Español si no es Colombia)
    private static final Map<String, String> COUNTRY_LANGUAGE = Map.of(
            "Colombia",       "Español",
            "México",         "Portugués",   // Regla: fuera de Colombia no puede ser Español
            "Argentina",      "Italiano",
            "Brasil",         "Portugués",
            "Chile",          "Inglés",
            "Perú",           "Quechua",
            "Estados Unidos", "Inglés",
            "Francia",        "Francés",
            "Alemania",       "Alemán",
            "Italia",         "Italiano"
    );

    private static final List<String> COUNTRIES = List.copyOf(COUNTRY_CITIES.keySet());

    public static String[] randomLocation() {
        String country = COUNTRIES.get(ThreadLocalRandom.current().nextInt(COUNTRIES.size()));
        List<String> cities = COUNTRY_CITIES.get(country);
        String city = cities.get(ThreadLocalRandom.current().nextInt(cities.size()));
        return new String[]{country, city};
    }

    public static String languageFor(String country) {
        return COUNTRY_LANGUAGE.getOrDefault(country, "Inglés");
    }
}

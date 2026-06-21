package com.greensqa.generator;

import com.greensqa.generator.database.DatabaseConnection;
import com.greensqa.generator.export.CsvExporter;
import com.greensqa.generator.model.Person;
import com.greensqa.generator.repository.MySQLPersonRepository;
import com.greensqa.generator.repository.PersonRepository;
import com.greensqa.generator.service.GeneratorService;
import org.slf4j.Logger;
import com.greensqa.generator.service.EmailService;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada principal de la aplicación.
 * Permite al usuario indicar cuántos registros generar y gestionar ejecuciones pasadas.
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws InterruptedException {

        // Inyección de dependencias manual (SOLID - DIP)
        DatabaseConnection dbConn    = DatabaseConnection.getInstance();
        PersonRepository   repo      = new MySQLPersonRepository(dbConn);
        GeneratorService   service   = new GeneratorService(repo);
        CsvExporter        exporter  = new CsvExporter();

        Scanner scanner = new Scanner(System.in);

        System.out.println("============================================");
        System.out.println("  GreenSQA - Generador de Datos de Prueba  ");
        System.out.println("============================================");
        System.out.println("Registros existentes en BD: " + service.countStoredPersons());
        System.out.println();

        System.out.println("Opciones:");
        System.out.println("  1. Generar nuevos registros");
        System.out.println("  2. Ver registros almacenados");
        System.out.println("  3. Limpiar registros anteriores y generar nuevos");
        System.out.println("  4. Salir");
        System.out.print("Seleccione una opción: ");

        int option = Integer.parseInt(scanner.nextLine().trim());

        switch (option) {
            case 1 -> generateFlow(scanner, service, exporter, false);
            case 2 -> {
                List<Person> stored = service.getAllStoredPersons();
                stored.forEach(p -> System.out.println(p.toCsvRow()));
            }
            case 3 -> {
                service.clearStoredPersons();
                generateFlow(scanner, service, exporter, true);
            }
            case 4 -> System.out.println("Hasta luego.");
            default -> System.out.println("Opción inválida.");
        }
    }

    private static void generateFlow(Scanner scanner, GeneratorService service,
                                     CsvExporter exporter, boolean cleared) throws InterruptedException {

        System.out.print("¿Cuántos registros desea generar? ");
        int count = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("¿Ejecutar en paralelo? (s/n): ");
        boolean parallel = scanner.nextLine().trim().equalsIgnoreCase("s");

        List<Person> generated = service.generate(count, parallel);

        System.out.println("\nRegistros generados:");
        generated.forEach(p -> System.out.println("  " + p.getFullName() +
                " | Doc: " + p.getDocumentId() +
                " | Edad: " + p.getAge() +
                " | " + p.getCity() + ", " + p.getCountry()));

        // Exportar CSV
        String csvPath = exporter.export(generated, "output");
        System.out.println("\nCSV generado en: " + csvPath);

        // 📧 pedir correo al usuario
        System.out.print("Ingrese el correo para enviar el CSV: ");
        String email = scanner.nextLine().trim();

        // 📧 enviar correo
        EmailService emailService = new EmailService();
        emailService.sendCsv(csvPath, email);


        System.out.println("Total en BD: " + service.countStoredPersons());
    }

}

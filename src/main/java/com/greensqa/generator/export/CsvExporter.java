package com.greensqa.generator.export;

import com.greensqa.generator.model.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * SOLID - SRP: única responsabilidad de exportar personas a CSV.
 */
public class CsvExporter {

    private static final Logger logger = LoggerFactory.getLogger(CsvExporter.class);

    private static final String CSV_HEADER =
            "id,nombre,apellido,documento,edad,ciudadResidencia,paisResidencia,idioma,tipo";

    public String export(List<Person> persons, String outputDir) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = outputDir + "/personas_" + timestamp + ".csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(CSV_HEADER);
            persons.forEach(p -> writer.println(p.toCsvRow()));
            logger.info("CSV exportado: {}", filename);
        } catch (IOException e) {
            logger.error("Error exportando CSV: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        return filename;
    }
}

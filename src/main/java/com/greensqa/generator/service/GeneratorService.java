package com.greensqa.generator.service;

import com.greensqa.generator.factory.CompanyFactory;
import com.greensqa.generator.factory.NaturalPersonFactory;
import com.greensqa.generator.factory.PersonFactory;
import com.greensqa.generator.model.Person;
import com.greensqa.generator.repository.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

/**
 * SOLID - SRP: responsabilidad única de orquestar la generación de datos.
 * SOLID - OCP: se puede extender agregando nuevas factories sin modificar este servicio.
 *
 * BONUS: ejecución en paralelo con ExecutorService.
 */
public class GeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(GeneratorService.class);

    private final PersonRepository repository;

    // Conjuntos thread-safe para detectar duplicados en tiempo real
    private final Set<String> usedFullNames   = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<String> usedDocumentIds = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public GeneratorService(PersonRepository repository) {
        this.repository = repository;
        // Cargar nombres y documentos ya existentes en BD para evitar duplicados
        repository.findAll().forEach(p -> {
            usedFullNames.add(p.getFullName());
            usedDocumentIds.add(p.getDocumentId());
        });
    }

    /**
     * Genera N registros de forma paralela.
     * @param count    cantidad de registros a generar
     * @param parallel true = usa múltiples hilos
     */
    public List<Person> generate(int count, boolean parallel) throws InterruptedException {
        List<Person> result = Collections.synchronizedList(new ArrayList<>());
        int threads = parallel ? Runtime.getRuntime().availableProcessors() : 1;
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        logger.info("Generando {} registros con {} hilo(s)...", count, threads);

        List<Future<Person>> futures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            futures.add(executor.submit(this::generateOne));
        }

        for (Future<Person> future : futures) {
            try {
                Person p = future.get(10, TimeUnit.SECONDS);
                if (p != null) result.add(p);
            } catch (ExecutionException | TimeoutException e) {
                logger.warn("Error en generación paralela: {}", e.getMessage());
            }
        }

        executor.shutdown();
        logger.info("Generados {} registros.", result.size());
        return result;
    }

    private Person generateOne() {
        // 70% personas naturales, 30% empresas
        PersonFactory factory = (Math.random() < 0.7)
                ? new NaturalPersonFactory()
                : new CompanyFactory();

        int maxAttempts = 100;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            Person p = factory.create();
            String fullName = p.getFullName().trim();
            String docId    = p.getDocumentId();

            // Verificar unicidad de nombre+apellido y documento
            if (usedFullNames.contains(fullName))    continue;
            if (usedDocumentIds.contains(docId))     continue;
            if (repository.existsByFullName(fullName))   continue;
            if (repository.existsByDocumentId(docId))    continue;

            // Registrar en sets de control
            usedFullNames.add(fullName);
            usedDocumentIds.add(docId);

            // Persistir en BD
            repository.save(p);
            return p;
        }

        logger.warn("No se pudo generar un registro único tras {} intentos.", maxAttempts);
        return null;
    }

    // BONUS - Gestión de ejecuciones pasadas
    public List<Person> getAllStoredPersons() {
        return repository.findAll();
    }

    public void clearStoredPersons() {
        repository.deleteAll();
        usedFullNames.clear();
        usedDocumentIds.clear();
        logger.info("Datos de ejecuciones anteriores eliminados.");
    }

    public int countStoredPersons() {
        return repository.count();
    }
}

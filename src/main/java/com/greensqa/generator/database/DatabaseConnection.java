package com.greensqa.generator.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * PATRÓN DE DISEÑO: SINGLETON
 * Garantiza que solo exista una instancia de la conexión a la base de datos
 * durante todo el ciclo de vida de la aplicación.
 */
public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;

    private final String url;
    private final String username;
    private final String password;

    // Constructor privado: nadie puede instanciar esta clase externamente
    private DatabaseConnection(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * Método estático para obtener la única instancia
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            Properties props = loadProperties();
            instance = new DatabaseConnection(
                    props.getProperty("db.url"),
                    props.getProperty("db.username"),
                    props.getProperty("db.password")
            );
            logger.info("DatabaseConnection (Singleton) inicializada.");
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (is == null) throw new RuntimeException("No se encontró application.properties");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Error cargando configuración de BD", e);
        }
        return props;
    }
}

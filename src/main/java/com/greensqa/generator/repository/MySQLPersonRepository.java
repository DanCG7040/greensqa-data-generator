package com.greensqa.generator.repository;

import com.greensqa.generator.database.DatabaseConnection;
import com.greensqa.generator.model.Company;
import com.greensqa.generator.model.NaturalPerson;
import com.greensqa.generator.model.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SOLID - SRP (Single Responsibility Principle):
 * Esta clase tiene una única responsabilidad: persistir entidades Person en MySQL.
 *
 * SOLID - OCP (Open/Closed Principle):
 * Está abierta para extensión (se puede crear otro repositorio p.ej. PostgreSQLPersonRepository)
 * sin modificar el código existente.
 */
public class MySQLPersonRepository implements PersonRepository {

    private static final Logger logger = LoggerFactory.getLogger(MySQLPersonRepository.class);

    private final DatabaseConnection dbConnection;

    // SOLID - DIP: recibe la conexión como dependencia, no la crea internamente
    public MySQLPersonRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
        initTable();
    }

    private void initTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS persona (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    nombre       VARCHAR(100) NOT NULL,
                    apellido   VARCHAR(100),
                    documento_id VARCHAR(20)  NOT NULL UNIQUE,
                    edad         INT          NOT NULL,
                    ciudad_residencia        VARCHAR(100) NOT NULL,
                    Pais_residencia     VARCHAR(100) NOT NULL,
                    lenguaje    VARCHAR(50)  NOT NULL,
                    tipo_documento VARCHAR(20)  NOT NULL,
                    creado  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            logger.info("Tabla 'persona' verificada/creada correctamente.");
        } catch (SQLException e) {
            logger.error("Error creando tabla: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Person person) {
        String sql = "INSERT INTO persona (nombre, apellido, documento_id, edad, ciudad_residencia, Pais_residencia, lenguaje, tipo_documento) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, person.getName());
            ps.setString(2, person.getLastName());
            ps.setString(3, person.getDocumentId());
            ps.setInt(4, person.getAge());
            ps.setString(5, person.getCity());
            ps.setString(6, person.getCountry());
            ps.setString(7, person.getLanguage());
            ps.setString(8, person.getEntityType());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                person.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            logger.error("Error guardando persona: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void saveAll(List<Person> persons) {
        persons.forEach(this::save);
    }

    @Override
    public List<Person> findAll() {
        List<Person> result = new ArrayList<>();
        String sql = "SELECT * FROM persona ORDER BY creado DESC";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Person p = mapRow(rs);
                result.add(p);
            }
        } catch (SQLException e) {
            logger.error("Error consultando personas: {}", e.getMessage());
        }
        return result;
    }

    @Override
    public boolean existsByFullName(String fullName) {
        String sql = "SELECT COUNT(*) FROM persona WHERE CONCAT(nombre, ' ', IFNULL(apellido,'')) = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            logger.error("Error verificando nombre: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existsByDocumentId(String documentId) {
        String sql = "SELECT COUNT(*) FROM persona WHERE documento_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documentId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            logger.error("Error verificando documento: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void deleteAll() {
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM persona");
            logger.info("Todos los registros eliminados.");
        } catch (SQLException e) {
            logger.error("Error eliminando registros: {}", e.getMessage());
            logger.error("Error eliminando registros: {}", e.getMessage());
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM persona";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            logger.error("Error contando registros: {}", e.getMessage());
            return 0;
        }
    }

    private Person mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("tipo_documento");
        Person p;
        if ("Company".equals(type)) {
            p = new Company(
                    rs.getString("nombre"),
                    rs.getString("documento_id"),
                    rs.getInt("edad"),
                    rs.getString("ciudad_residencia"),
                    rs.getString("pais_residencia"),
                    rs.getString("lenguaje")
            );
        } else {
            p = new NaturalPerson(
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("documento_id"),
                    rs.getInt("edad"),
                    rs.getString("ciudad_residencia"),
                    rs.getString("pais_residencia"),
                    rs.getString("lenguaje")
            );
        }
        p.setId(rs.getInt("id"));
        return p;
    }
}

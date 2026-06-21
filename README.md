# GreenSQA - Generador de Datos de Prueba

Generador de datos ficticios para el cliente Latam. Desarrollado en **Java 11 + Maven + MySQL**.

## Requisitos
- Java 11+
- Maven 3.6+
- MySQL 8+

## Configuración

1. Crear base de datos MySQL:
```sql
CREATE DATABASE greensqa_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Editar credenciales en `src/main/resources/application.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/greensqa_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true
db.username=root
db.password=TU_PASSWORD
```

## Ejecución

```bash
# Compilar
mvn clean package -DskipTests

# Ejecutar
java -jar target/data-generator-1.0.0.jar
```

O directamente con Maven:
```bash
mvn compile exec:java -Dexec.mainClass="com.greensqa.generator.Main"
```

## Arquitectura

### Pilares de POO implementados

| Pilar | Clase |
|-------|-------|
| **Abstracción** | `BaseEntity` — clase abstracta con contrato base |
| **Encapsulamiento** | `Person` — atributos privados con getters/setters |
| **Herencia** | `NaturalPerson` y `Company` extienden `Person` |
| **Polimorfismo** | `isValid()`, `toCsvRow()`, `getFullName()` se comportan distinto en cada subclase |

### Patrones de diseño implementados

| Patrón | Clase(s) |
|--------|----------|
| **Singleton** | `DatabaseConnection` |
| **Factory** | `PersonFactory`, `NaturalPersonFactory`, `CompanyFactory` |
| **Strategy** | `DocumentGeneratorStrategy`, `MinorDocumentStrategy`, `AdultDocumentStrategy`, `CompanyDocumentStrategy` |

### Principios SOLID implementados

| Principio | Descripción |
|-----------|-------------|
| **SRP** | `GeneratorService` solo orquesta; `CsvExporter` solo exporta; `MySQLPersonRepository` solo persiste |
| **OCP** | Nuevas factories o exporters se agregan sin modificar código existente |
| **ISP** | `PersonRepository` es una interfaz enfocada y pequeña |
| **DIP** | `GeneratorService` depende de `PersonRepository` (interfaz), no de `MySQLPersonRepository` directamente |

### Reglas de negocio implementadas

- ✅ Apellido vacío para empresas
- ✅ Combinación nombre+apellido única
- ✅ Edad entre 10 y 80 (exclusivo)
- ✅ Documento de empresa empieza por "9"
- ✅ Documento de menor a partir de 11.000.000
- ✅ Documento de adulto entre 8 y 12 dígitos
- ✅ Documentos únicos
- ✅ País ≠ Colombia → idioma ≠ Español
- ✅ Exportación CSV separado por comas
- ✅ Persistencia en MySQL
- ✅ Gestión de ejecuciones pasadas (ver / limpiar)
- ✅ Ejecución en paralelo con `ExecutorService`

## Output CSV

```
id,nombre,apellido,documento,edad,ciudad,pais,idioma,tipo
1,Carlos,García,1045678901,25,Bogotá,Colombia,Español,NaturalPerson
2,Acme Corp S.A.,,912345678,35,Lima,Perú,Quechua,Company
```

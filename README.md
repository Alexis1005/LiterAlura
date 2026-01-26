# 📚 LiterAlura

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> Aplicación de consola para gestionar un catálogo de libros consumiendo la API de Gutendex y almacenando la información en una base de datos PostgreSQL.

**Proyecto desarrollado como parte del programa Alura Latam - Challenge LiterAlura G9**

---

## 📖 Descripción

LiterAlura es una aplicación de consola interactiva que permite:
- 🔍 Buscar libros por título en la API de Gutendex
- 💾 Guardar libros y autores en una base de datos local
- 📋 Listar libros y autores registrados
- 🎂 Buscar autores vivos en un período determinado
- 🌍 Filtrar libros por idioma

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Uso |
|------------|---------|-----|
| **Java** | 17+ | Lenguaje de programación |
| **Spring Boot** | Framework principal |
| **Spring Data JPA** | Persistencia de datos |
| **PostgreSQL** | 18 | Base de datos |
| **Jackson** | Serialización/Deserialización JSON |
| **Maven** | Gestor de dependencias |
| **API Gutendex** | - | Fuente de datos de libros |

---

## ✨ Características

### 🎯 Funcionalidades principales

1. **Buscar libro por título**
   - Consume la API de Gutendex
   - Guarda el libro con sus autores en la base de datos
   - Previene duplicados

2. **Ver libros registrados**
   - Lista todos los libros guardados
   - Muestra título, idiomas y autores

3. **Ver autores registrados**
   - Lista todos los autores guardados
   - Muestra nombre, años de vida y cantidad de libros

4. **Ver autores vivos en un intervalo de años**
   - Filtra autores que estuvieron vivos en un período específico
   - Maneja autores sin fecha de fallecimiento (aún vivos)

5. **Ver libros por idioma**
   - Filtra libros por idioma seleccionado
   - Soporta: Español (es), Inglés (en), Francés (fr), Portugués (pt)

---

## 📋 Requisitos Previos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

- ☕ **Java JDK 17 o superior**
  ```bash
  java -version
  ```

- 🐘 **PostgreSQL 14 o superior**
  ```bash
  psql --version
  ```

- 📦 **Maven 3.x**
  ```bash
  mvn -version
  ```

- 🔧 **IDE** (recomendado: IntelliJ IDEA, Eclipse o VS Code)

---

## 🚀 Instalación

### 1. Clonar el repositorio
```bash
git clone https://github.com/tu-usuario/literalura.git
cd literalura
```

### 2. Crear la base de datos
```sql
-- Conectarse a PostgreSQL
psql -U postgres

-- Crear base de datos
CREATE DATABASE literalura;

-- Salir
\q
```

### 3. Configurar credenciales
Edita el archivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
```

### 4. Compilar el proyecto
```bash
mvn clean install
```

### 5. Ejecutar la aplicación
```bash
mvn spring-boot:run
```

O desde tu IDE:
- Ejecuta la clase `LiteraluraApplication.java`

---

## 💻 Uso

### Menú Principal

Al ejecutar la aplicación, verás el siguiente menú:

```
----------- MENÚ -----------

1) Buscar libro por título
2) Ver libros registrados
3) Ver autores registrados
4) Ver autores vivos en un intervalo de años
5) Ver libros por idioma

0) Finalizar el programa
```

### Ejemplos de uso

#### 📚 Buscar un libro
```
Opción: 1
Escriba el nombre del título del libro: frankenstein

--- Libro encontrado en la API ---
Título: Frankenstein; Or, The Modern Prometheus
Autor: Shelley, Mary Wollstonecraft

✅ Libro guardado exitosamente en la base de datos!
```

#### 📋 Listar libros
```
Opción: 2

========== LIBROS REGISTRADOS ==========

Título: Frankenstein; Or, The Modern Prometheus
Idiomas: en
Autores: 
  - Shelley, Mary Wollstonecraft
-------------------------------------------
Total de libros: 1
```

#### 🎂 Buscar autores vivos en un período
```
Opción: 4
Ingrese el año inicial del período: 1800
Ingrese el año final del período: 1900

========== AUTORES VIVOS ENTRE 1800 Y 1900 ==========

Nombre: Shelley, Mary Wollstonecraft
Año de nacimiento: 1797
Año de fallecimiento: 1851
Total de autores encontrados: 1
```

---

## 🗂️ Estructura del Proyecto

```
literalura/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/literalura/
│   │   │       ├── model/
│   │   │       │   ├── Autor.java
│   │   │       │   ├── Libro.java
│   │   │       │   ├── AutorDTO.java
│   │   │       │   ├── LibroDTO.java
│   │   │       │   └── ResponseAPI.java
│   │   │       ├── repository/
│   │   │       │   ├── IAutorRepository.java
│   │   │       │   └── ILibroRepository.java
│   │   │       ├── service/
│   │   │       │   ├── APIConsumer.java
│   │   │       │   └── DataConverter.java
│   │   │       ├── view/
│   │   │       │   └── Menu.java
│   │   │       └── LiteraluraApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
├── README.md
└── GUIA-DESARROLLO.md
```

---

## 🗄️ Modelo de Datos

### Diagrama Entidad-Relación

```
┌─────────────────┐         ┌─────────────────┐
│     Libro       │         │     Autor       │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │◄───────►│ id (PK)         │
│ titulo          │  N:M    │ nombre          │
│ lenguajes       │         │ anioNacimiento  │
└─────────────────┘         │ anioFallecimiento│
                            └─────────────────┘
```

### Tablas generadas

- `libros`: Almacena información de libros
- `autores`: Almacena información de autores
- `libro_autor`: Tabla intermedia (ManyToMany)
- `libro_lenguajes`: Almacena los idiomas de cada libro

---

## 🔍 API Utilizada

**Gutendex API**
- URL Base: `https://gutendex.com`
- Endpoint de búsqueda: `/books/?search={query}`
- Documentación: [https://gutendex.com](https://gutendex.com)

### Ejemplo de petición
```
GET https://gutendex.com/books/?search=frankenstein
```
## 🎓 Conceptos Aprendidos

Durante el desarrollo de este proyecto se trabajaron los siguientes conceptos:

### Spring Framework
- ✅ Spring Boot y autoconfiguración
- ✅ Spring Data JPA
- ✅ CommandLineRunner para aplicaciones de consola
- ✅ Inyección de dependencias

### JPA/Hibernate
- ✅ Entidades y anotaciones (`@Entity`, `@Table`, `@Column`)
- ✅ Relaciones `@ManyToMany`
- ✅ `@ElementCollection` para colecciones simples
- ✅ FetchType (EAGER vs LAZY)
- ✅ CascadeType
- ✅ Consultas JPQL personalizadas con `@Query`

### Java Moderno
- ✅ Records (Java 14+)
- ✅ Switch Expressions (Java 14+)
- ✅ Streams API
- ✅ Method References
- ✅ Optional

### Arquitectura
- ✅ Patrón Repository
- ✅ DTO (Data Transfer Object)
- ✅ Separación de capas (Model, Repository, Service, View)

## 👤 Autor

**Alexis Vespa**
- GitHub: https://github.com/Alexis1005
- LinkedIn: https://www.linkedin.com/in/vespaalexis/
- Email: alexis.devsoft@gmail.com

---

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Para cambios importantes:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

---

## 🙏 Agradecimientos

- [Alura Latam](https://www.aluracursos.com/) por el desafío y la formación
- [Gutendex](https://gutendex.com) por proporcionar la API gratuita de libros
- [Project Gutenberg](https://www.gutenberg.org/) por su increíble colección de libros

---
<div align="center">

**⭐ Si este proyecto te fue útil, considera darle una estrella ⭐**

**#AluraLatam #LiterAlura #SpringBoot #Java**

</div>

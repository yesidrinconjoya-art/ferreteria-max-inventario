# Ferretería Max — Módulo de Inventario (Productos)

Evidencia SENA **GA7-220501096-AA2-EV01 – Codificación de módulos del software**
Aprendiz: **Yesid Mauricio Rincón Joya** — Ficha ADSO 3336199

Módulo del ERP Ferretería Max que gestiona el inventario de productos.
Se conecta a **PostgreSQL** por medio de **JDBC** e implementa las cuatro operaciones CRUD:

| Operación     | Opción del menú | Método DAO                       | Sentencia SQL |
|---------------|-----------------|----------------------------------|---------------|
| Inserción     | 1               | `ProductoDAOImpl.insertar()`     | `INSERT`      |
| Consulta      | 2, 3, 4, 5      | `listarTodos()`, `buscarPorId()`, `buscarPorNombre()`, `listarStockBajo()` | `SELECT ... JOIN` |
| Actualización | 6               | `ProductoDAOImpl.actualizar()`   | `UPDATE`      |
| Eliminación   | 7               | `ProductoDAOImpl.eliminar()`     | `DELETE`      |

## Tecnologías

- Java 17 o superior
- Maven 3.8+
- PostgreSQL 14+ (misma base de datos del proyecto Ferretería Max / Supabase)
- Driver JDBC `org.postgresql:postgresql:42.7.4`
- Git y GitHub para el versionamiento

## Arquitectura (capas)

```
src/main/java/co/ferreteriamax/inventario/
├── Main.java                     Punto de entrada: ensambla las capas
├── config/ConexionBD.java        Conexión JDBC (DriverManager + db.properties)
├── modelo/                       Entidades del diagrama de clases
│   ├── Producto.java
│   └── Categoria.java
├── dao/                          Contratos de acceso a datos
│   ├── ProductoDAO.java
│   ├── CategoriaDAO.java
│   └── impl/                     Implementaciones JDBC
│       ├── ProductoDAOImpl.java
│       └── CategoriaDAOImpl.java
├── servicio/ProductoServicio.java  Reglas de negocio y validaciones
├── excepcion/ValidacionException.java
└── vista/MenuProductos.java      Interfaz de consola
```

Flujo: **Vista → Servicio → DAO → JDBC → PostgreSQL**

## Estándares de codificación aplicados

Estándar definido para el proyecto: **Oracle Code Conventions for the Java Programming Language** (complementado con la guía *Google Java Style* para formato: indentación de 4 espacios, llaves en la misma línea, una clase pública por archivo). Para la base de datos se usa *snake_case* en minúsculas.

| Elemento   | Convención | Ejemplos |
|------------|------------|----------|
| Paquetes   | minúsculas, dominio invertido | `co.ferreteriamax.inventario.dao.impl` |
| Clases e interfaces | PascalCase, sustantivos | `Producto`, `ProductoDAO`, `ConexionBD` |
| Métodos    | camelCase, verbos | `insertar()`, `buscarPorCodigo()`, `requiereReabastecimiento()` |
| Variables y atributos | camelCase, nombres descriptivos | `precioVenta`, `stockMinimo`, `idGenerado` |
| Constantes | MAYÚSCULAS con guion bajo | `SQL_INSERTAR`, `ARCHIVO_CONFIGURACION` |
| Tablas y columnas SQL | snake_case | `producto`, `precio_venta`, `id_categoria` |

Buenas prácticas adicionales:

- `PreparedStatement` con parámetros en todas las consultas (previene inyección SQL).
- `try-with-resources` para cerrar conexiones, sentencias y resultados.
- Interfaces DAO separadas de su implementación (patrón DAO).
- Validaciones de negocio antes de tocar la base de datos (precio de venta ≥ precio de compra, código único, categoría existente, stock no negativo).
- Comentarios Javadoc en clases y métodos.

## Cómo ejecutarlo

1. **Crear la base de datos** en PostgreSQL:
   ```sql
   CREATE DATABASE ferreteria_max;
   ```
2. **Ejecutar el script** que crea las tablas y carga datos de ejemplo:
   ```bash
   psql -U postgres -d ferreteria_max -f database/ferreteria_max_inventario.sql
   ```
3. **Configurar la conexión** en `src/main/resources/db.properties`
   (o con las variables de entorno `DB_URL`, `DB_USUARIO`, `DB_CLAVE`):
   ```properties
   db.url=jdbc:postgresql://localhost:5432/ferreteria_max
   db.usuario=postgres
   db.clave=postgres
   ```
4. **Compilar y ejecutar**:
   ```bash
   mvn clean package
   java -jar target/ferreteria-max-inventario.jar
   ```
   También se puede abrir la carpeta como proyecto Maven en NetBeans, IntelliJ IDEA o VS Code y ejecutar la clase `Main`.

## Relación con los artefactos del ciclo de software

- **Diagrama de clases:** las clases `Producto` y `Categoria` corresponden a las entidades del modelo; la relación *Categoría 1 — N Producto* se implementa con la llave foránea `id_categoria`.
- **Casos de uso / historias de usuario:** el actor *Almacenista* (o *Administrador*) registra, consulta, actualiza y elimina productos, y consulta los que tienen stock bajo para reabastecer.
- **Requisitos:** gestión de inventario y alerta de stock mínimo.

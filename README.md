# TechFix - Sistema de Gestión de Servicio Técnico (DSY1102)

Aplicación de escritorio desarrollada en **Java**, **JavaFX** y **MySQL** para administrar clientes, dispositivos y órdenes de reparación del taller electrónico **TechFix**.

## Integrantes
* **Martín Jaña:** Base de datos MySQL, conexión JDBC, modelos y capa DAO.
* **Bastián:** Interfaz gráfica JavaFX (FXML) y controladores.

## Estructura del Proyecto
* `sql/techfix_db.sql`: Script de creación de la base de datos `techfix_db` y datos iniciales.
* `src/main/java/cl/duoc/techfix/techfix/util`: Conexión JDBC (`ConexionDB`).
* `src/main/java/cl/duoc/techfix/techfix/model`: Entidades (`Cliente`, `Dispositivo`, `OrdenServicio`).
* `src/main/java/cl/duoc/techfix/techfix/dao`: Acceso a datos y consultas SQL (`ClienteDAO`, `DispositivoDAO`, `OrdenServicioDAO`).

## Cómo ejecutar el proyecto
1. Ejecutar el script `sql/techfix_db.sql` en un servidor **MySQL** local (`localhost:3306`).
2. Verificar las credenciales en `ConexionDB.java`.
3. Ejecutar la clase `Launcher.java` desde IntelliJ IDEA con Maven.
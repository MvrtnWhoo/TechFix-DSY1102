<div align="center">

  <img src="https://readme-typing-svg.demolab.com?font=Press+Start+2P&size=26&pause=1000&color=22C55E&center=true&vCenter=true&width=720&lines=TechFix+-+Servicio+Tecnico;Sistema+de+Ordenes+DSY1102" alt="TechFix Banner" />

  <img src="https://readme-typing-svg.demolab.com?font=Press+Start+2P&size=10&pause=1000&color=CBD5E1&center=true&vCenter=true&width=720&lines=JAVA+%7C+JAVAFX+%7C+MYSQL+%7C+MAVEN+%7C+ARQUITECTURA+DAO" alt="Subtitulo TechFix" />

  <p>📍 <strong>Duoc UC — Chile</strong> | Evaluación Final Transversal (DSY1102)</p>

  <p>
    <img src="https://img.shields.io/badge/DUOC%20UC-DSY1102-FFB800?style=for-the-badge" alt="Duoc UC" />
    <img src="https://img.shields.io/badge/Estado-En%20Desarrollo-22C55E?style=for-the-badge" alt="Estado" />
    <img src="https://img.shields.io/badge/README-Hecho%20con%20IA-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Hecho con IA" />
  </p>

</div>

---

<div align="center">

<h3>Sobre el Proyecto</h3>

  <p>
    Aplicación de escritorio desarrollada en <strong>Java</strong>, <strong>JavaFX</strong> y <strong>MySQL</strong> para gestionar el flujo completo de atención de un servicio técnico electrónico: registro de clientes, ingreso de dispositivos, diagnóstico técnico, control de estados y borrado lógico mediante estado <code>No Vigente</code>.
  </p>

</div>

---

<div align="center">

<h3>Lenguajes y Herramientas</h3>

  <p>
    <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
    <img src="https://img.shields.io/badge/JavaFX-007396?style=for-the-badge&logo=java&logoColor=white" alt="JavaFX" />
    <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
    <img src="https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven" />
    <img src="https://img.shields.io/badge/IntelliJ%20IDEA-000000?style=for-the-badge&logo=intellijidea&logoColor=white" alt="IntelliJ IDEA" />
    <img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub" />
    <img src="https://img.shields.io/badge/Google%20Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Google Gemini" />
  </p>

</div>

---

<div align="center">
  <h3>Equipo de Desarrollo</h3>
</div>

| Integrante | Rol en el Proyecto | Responsabilidades Principales |
| :--- | :--- | :--- |
| **Martín Jaña** | **Backend & Base de Datos** | Modelado relacional MySQL (`techfix_db`), conexión JDBC (`ConexionDB`), entidades (`model`), patrón DAO con borrado lógico y configuración Git/Maven. |
| **Bastián** | **Frontend & Controladores** | Diseño de interfaces en JavaFX (`hello-view.fxml`), enlace de tablas (`TableView`), formularios y eventos en `HelloController`. |

---

<div align="center">
  <h3>Arquitectura del Proyecto</h3>
</div>

```text
TechFix-DSY1102/
├── sql/
│   └── techfix_db.sql                  # Script de creación y datos iniciales de MySQL
├── src/main/
│   ├── java/
│   │   ├── module-info.java            # Configuración de módulos JavaFX y java.sql
│   │   └── cl/duoc/techfix/techfix/
│   │       ├── util/
│   │       │   └── ConexionDB.java     # Conexión centralizada JDBC con MySQL
│   │       ├── model/
│   │       │   ├── Cliente.java        # Entidad Cliente
│   │       │   ├── Dispositivo.java    # Entidad Dispositivo
│   │       │   └── OrdenServicio.java  # Entidad Orden de Servicio
│   │       ├── dao/
│   │       │   ├── ClienteDAO.java     # Consultas SQL para clientes
│   │       │   ├── DispositivoDAO.java # Consultas SQL para equipos
│   │       │   └── OrdenServicioDAO.java # CRUD completo y filtro 'No Vigente'
│   │       ├── HelloApplication.java   # Arranque de ventana principal JavaFX
│   │       ├── HelloController.java    # Controlador de eventos de interfaz
│   │       └── Launcher.java           # Punto de entrada de la aplicación
│   └── resources/cl/duoc/techfix/techfix/
│       └── hello-view.fxml             # Vista gráfica principal
└── pom.xml                             # Dependencias Maven (JavaFX + mysql-connector-j)
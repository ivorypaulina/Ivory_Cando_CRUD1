# Sistema de Registro de Pacientes – JavaFX + MySQL
## CRUD con JDBC y Patrón DAO

---

## Estructura del Proyecto

```
clinica_pacientes/
├── src/
│   ├── Main.java
│   ├── modelo/
│   │   └── Paciente.java
│   ├── dao/
│   │   ├── PacienteDAO.java
│   │   └── PacienteDAOImpl.java
│   ├── util/
│   │   └── Conexion.java
│   ├── controlador/
│   │   └── PacienteController.java
│   └── vista/
│       └── paciente.fxml
├── lib/
│   └── mysql-connector-j-9.x.x.jar   ← debes descargar este JAR
└── clinica_db.sql
```

---

## Pasos para ejecutar el proyecto

### 1. Crear la base de datos en MySQL

Abre MySQL Workbench o la terminal y ejecuta:

```sql
-- En terminal:
mysql -u root -p < clinica_db.sql
```

O copia y pega el contenido de `clinica_db.sql` en MySQL Workbench y ejecútalo.

---

### 2. Descargar el driver JDBC de MySQL

1. Ve a: https://dev.mysql.com/downloads/connector/j/
2. Descarga **mysql-connector-j-9.x.x.jar** (Platform Independent).
3. Copia el JAR dentro de la carpeta **`lib/`** del proyecto.

---

### 3. Configurar credenciales en Conexion.java

Edita el archivo `src/util/Conexion.java` y ajusta:

```java
private static final String URL     = "jdbc:mysql://localhost:3306/clinica_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
private static final String USUARIO = "root";   // ← tu usuario MySQL
private static final String CLAVE   = "root";   // ← tu contraseña MySQL
```

---

### 4. Configurar el proyecto en IntelliJ IDEA (Java 26 / SDK 26)

#### a) Abrir el proyecto
- **File → Open** → selecciona la carpeta `clinica_pacientes`.

#### b) Configurar SDK
- **File → Project Structure → Project**
  - Project SDK: **Java 26**
  - Language Level: **26**

#### c) Agregar el JAR del driver MySQL
- **File → Project Structure → Libraries → + → Java**
  - Selecciona: `lib/mysql-connector-j-9.x.x.jar`
  - Aplica y acepta.

#### d) Agregar JavaFX al proyecto (si no está incluido en el SDK)
1. Descarga JavaFX 22+ desde: https://gluonhq.com/products/javafx/
2. **File → Project Structure → Libraries → +** → apunta a la carpeta `lib` del SDK de JavaFX.
3. En **Run → Edit Configurations → VM Options** agrega:

```
--module-path /ruta/a/javafx-sdk-22/lib
--add-modules javafx.controls,javafx.fxml
```

> **Nota:** Si usas IntelliJ con el plugin de JavaFX o JDK que ya incluye JavaFX, este paso puede omitirse.

#### e) Marcar src como Sources Root
- Clic derecho sobre la carpeta `src` → **Mark Directory as → Sources Root**.

#### f) Ejecutar
- Busca `Main.java` → clic derecho → **Run 'Main'**.

---

### 5. Configurar en NetBeans (alternativa)

1. **File → New Project → Java with Ant → Java Application**.
2. Copia las carpetas `src` y `lib` al proyecto.
3. Clic derecho en el proyecto → **Properties → Libraries → Add JAR/Folder** → selecciona el JAR de MySQL.
4. Para JavaFX, añade también el JAR de JavaFX o usa el módulo incluido.
5. Ejecuta `Main.java`.

---

## Funcionalidades implementadas

| Funcionalidad         | Estado |
|-----------------------|--------|
| INSERT paciente       | ✅ |
| SELECT (listar todos) | ✅ |
| UPDATE paciente       | ✅ |
| DELETE paciente       | ✅ |
| Buscar por cédula     | ✅ |
| Validaciones completas| ✅ |
| Alert de errores      | ✅ |
| Alert de confirmación | ✅ |
| Cédula no editable al actualizar | ✅ |
| Búsqueda en tiempo real (TableView) | ✅ (+2 pts extra) |

---

## Errores frecuentes y soluciones

| Error | Solución |
|-------|----------|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | El JAR de MySQL no está en el classpath. Agrégalo en Libraries. |
| `Communications link failure` | MySQL no está corriendo. Inicia el servidor. |
| `Access denied for user 'root'` | Contraseña incorrecta en `Conexion.java`. |
| `NullPointerException` en controles | Falta `@FXML` o el `fx:id` no coincide con el atributo. |
| `Unknown column` en SQL | La BD no está actualizada. Ejecuta de nuevo el script SQL. |

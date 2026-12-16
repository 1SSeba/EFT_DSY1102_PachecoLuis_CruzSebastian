# Fogón Austral Catering

Aplicación de escritorio para gestionar eventos de matrimonio, cumpleaños y catering corporativo. Requiere JDK 21, Maven y MySQL 8.0.16 o superior.

## Primera ejecución

1. Inicia el servidor MySQL y ejecuta [el esquema](src/main/resources/sql/esquema.sql) en MySQL Workbench. El script crea la base `fogon_austral` y sus tablas si aún no existen. Si usas XAMPP, inicia MySQL en su panel y usa la pestaña Importar de phpMyAdmin.
2. Por defecto se usa `jdbc:mysql://localhost:3306/fogon_austral` con usuario `root` y clave vacía para desarrollo local. Puedes cambiar estos valores con las variables de entorno `FOGON_DB_URL`, `FOGON_DB_USER` y `FOGON_DB_PASSWORD` en la configuración de ejecución de IntelliJ o en la terminal que inicia Maven. Al cambiar las variables reinicia la aplicación.
3. En IntelliJ, abre el proyecto Maven con JDK 21. Abre `src/main/java/org/example/Launcher.java` y pulsa el triángulo verde junto a `main`. Desde PowerShell también puedes iniciar la aplicación con `mvn javafx:run`.

## Uso

Pulsa **Registrar evento**. Para el primer evento se habilita el registro de cliente nuevo. Luego puedes seleccionar ese cliente por nombre y RUT. La tabla muestra el costo en pesos chilenos y el abono, o «Al contado» para cumpleaños. Selecciona una fila para editarla o eliminarla.

La ficha dejó el sorteo en blanco. Esta versión usa R2 (máximo cuatro eventos por cliente, incluidos los pagados) e I3 (filtro por tipo combinado con búsqueda por código, nombre o RUT).

## Modelo entidad-relación normalizado

```mermaid
erDiagram
    cliente ||--o{ evento : solicita
    cliente {
        varchar rut PK
        varchar nombre
        varchar telefono
        varchar correo
    }
    evento {
        char codigo PK
        varchar rut FK
        varchar tipo
        date fecha
        int invitados
        varchar lugar
        varchar estado
        int horas
        boolean torta
        varchar tema
        boolean animacion
        varchar servicio
    }
```

Cada evento pertenece a un cliente. El DAO limita a cuatro los eventos por cliente dentro de la transacción de guardado. Los datos de contacto dependen del RUT y se guardan una sola vez. Los datos del evento dependen de su código. Los campos específicos que no corresponden al tipo de evento quedan en NULL. El modelo calcula el costo y el abono al consultar los eventos.

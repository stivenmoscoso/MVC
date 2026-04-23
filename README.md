# PracticaMVC

Aplicacion Java con patron MVC + DAO + JDBC para gestionar usuarios y productos.

El proyecto puede conectarse a `MySQL` o `PostgreSQL`, pero usa una sola conexion activa a la vez. La base de datos activa se define en `src/main/resources/database.properties`.

## 1. Requisitos

Antes de ejecutar la aplicacion, asegúrate de tener instalado:

- Java 17
- Maven 3.9+ o una version compatible
- Una instancia local de `PostgreSQL` o `MySQL`
- Un cliente SQL para ejecutar scripts:
  - PostgreSQL: `psql`, DBeaver, pgAdmin, DataGrip, etc.
  - MySQL: `mysql`, DBeaver, MySQL Workbench, DataGrip, etc.

## 2. Archivos importantes

- `src/main/resources/database.properties`: define la base de datos activa
- `src/main/resources/app.properties`: define el tipo de vista (`swing` o `console`)
- `src/main/java/com/app/Main.java`: punto de entrada de la aplicacion
- `src/main/resources/schema.sql`: archivo de referencia; no debe ejecutarse completo en ambos motores sin separar el SQL correspondiente

## 3. Como funciona la seleccion de base de datos

El proyecto tiene ambos drivers JDBC en `pom.xml`:

- `com.mysql:mysql-connector-j`
- `org.postgresql:postgresql`

Para cambiar de motor debes editar `database.properties` y dejar activa solo una configuracion.

Ejemplo para PostgreSQL:

```properties
db.url=jdbc:postgresql://localhost:5432/appdb
db.user=postgres
db.password=123456
db.driver=org.postgresql.Driver
```

Ejemplo para MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/appdb
db.user=root
db.password=Stiven1992
db.driver=com.mysql.cj.jdbc.Driver
```

Importante:

- Puedes tener ambas instancias levantadas al mismo tiempo.
- La aplicacion solo se conectara a la base que quede activa en `database.properties`.
- Si cambias usuario, puerto o password en tu maquina, tambien debes actualizar ese archivo.

## 4. Crear la instancia local de PostgreSQL

### Opcion recomendada: Docker

Si tienes Docker Desktop, puedes crear la instancia con:

```bash
docker run --name practice-postgres ^
  -e POSTGRES_PASSWORD=123456 ^
  -e POSTGRES_DB=appdb ^
  -p 5432:5432 ^
  -d postgres:16
```

Con esto se crea:

- contenedor: `practice-postgres`
- usuario: `postgres`
- password: `123456`
- base de datos: `appdb`
- puerto local: `5432`

Verifica que este arriba con:

```bash
docker ps
```

### Opcion nativa

Si ya instalaste PostgreSQL en tu maquina:

1. Abre `psql` o tu cliente SQL.
2. Crea la base de datos si todavia no existe:

```sql
CREATE DATABASE appdb;
```

3. Conectate a `appdb`.
4. Ejecuta este script:

```sql
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE INDEX IF NOT EXISTS idx_nombre ON usuarios(nombre);

CREATE TABLE IF NOT EXISTS producto (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0
);

INSERT INTO producto (nombre, categoria, precio, stock) VALUES
('Teclado', 'Perifericos', 120.50, 15),
('Mouse', 'Perifericos', 80.00, 30),
('Monitor', 'Pantallas', 950.99, 8);
```

### Configuracion para usar PostgreSQL

Deja `src/main/resources/database.properties` asi:

```properties
db.url=jdbc:postgresql://localhost:5432/appdb
db.user=postgres
db.password=123456
db.driver=org.postgresql.Driver
```

## 5. Crear la instancia local de MySQL

### Opcion recomendada: Docker

Si tienes Docker Desktop, puedes crear la instancia con:

```bash
docker run --name practice-mysql ^
  -e MYSQL_ROOT_PASSWORD=Stiven1992 ^
  -e MYSQL_DATABASE=appdb ^
  -p 3306:3306 ^
  -d mysql:8.3
```

Con esto se crea:

- contenedor: `practice-mysql`
- usuario: `root`
- password: `Stiven1992`
- base de datos: `appdb`
- puerto local: `3306`

Verifica el contenedor con:

```bash
docker ps
```

### Opcion nativa

Si ya instalaste MySQL en tu maquina:

1. Abre `mysql` o tu cliente SQL.
2. Ejecuta este script:

```sql
CREATE DATABASE IF NOT EXISTS appdb;
USE appdb;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE INDEX idx_nombre ON usuarios(nombre);

CREATE TABLE IF NOT EXISTS producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0
);

INSERT INTO producto (nombre, categoria, precio, stock) VALUES
('Teclado', 'Perifericos', 120.50, 15),
('Mouse', 'Perifericos', 80.00, 30),
('Monitor', 'Pantallas', 950.99, 8);
```

### Configuracion para usar MySQL

Deja `src/main/resources/database.properties` asi:

```properties
db.url=jdbc:mysql://localhost:3306/appdb
db.user=root
db.password=Stiven1992
db.driver=com.mysql.cj.jdbc.Driver
```

## 6. Configurar el tipo de vista

El archivo `src/main/resources/app.properties` controla si la app abre vista grafica o consola:

```properties
app.name=MVC Demo
app.version=1.0
view.type=swing
```

Opciones:

- `view.type=swing`: interfaz grafica
- `view.type=console`: interfaz por terminal

Si estas probando desde consola y no quieres interfaz grafica, cambia a:

```properties
view.type=console
```

## 7. Compilar y ejecutar la aplicacion

Ubicate en la carpeta del proyecto:

```bash
cd new_practice
```

### Compilar

```bash
mvn clean compile
```

### Ejecutar

Puedes ejecutarla desde tu IDE corriendo la clase:

```text
com.app.Main
```

Si prefieres Maven:

```bash
mvn exec:java -Dexec.mainClass=com.app.Main
```

Nota:

- La primera vez Maven descargara dependencias.
- Si tu entorno no tiene configurado el plugin `exec`, puedes ejecutar la clase principal desde IntelliJ o agregar el plugin de Maven Exec a tu configuracion local si lo necesitas.

## 8. Flujo recomendado para probar ambas bases

Ademas del CRUD general, el modulo de productos ahora incluye estas pruebas funcionales:

- buscar productos por categoria
- actualizar stock de un producto por ID

### Probar con PostgreSQL

1. Levanta la instancia local de PostgreSQL.
2. Crea la base `appdb`.
3. Ejecuta el script SQL de PostgreSQL.
4. Configura `database.properties` para PostgreSQL.
5. Ejecuta la app.

### Probar con MySQL

1. Levanta la instancia local de MySQL.
2. Crea la base `appdb`.
3. Ejecuta el script SQL de MySQL.
4. Configura `database.properties` para MySQL.
5. Ejecuta la app.

## 9. Validaciones rapidas antes de ejecutar

Antes de abrir la aplicacion, revisa:

- que el motor correspondiente este levantado
- que la base `appdb` exista
- que las tablas `usuarios` y `producto` existan
- que `database.properties` apunte al motor correcto
- que usuario, password y puerto coincidan con tu entorno local

## 10. Problemas comunes

### Error de conexion

Revisa:

- puerto incorrecto
- motor apagado
- usuario o password incorrectos
- `database.properties` configurado para un motor distinto al que levantaste

### Error por tabla no encontrada

Significa que la base existe, pero no ejecutaste el script SQL del motor correspondiente.

### Error por sintaxis SQL

No ejecutes el mismo bloque SQL en ambos motores. PostgreSQL y MySQL no usan exactamente la misma sintaxis para claves autoincrementales.

## 11. Resumen rapido

- PostgreSQL local: `localhost:5432`, base `appdb`, usuario `postgres`, password `123456`
- MySQL local: `localhost:3306`, base `appdb`, usuario `root`, password `Stiven1992`
- La app usa un solo motor a la vez
- El cambio de motor se hace en `src/main/resources/database.properties`

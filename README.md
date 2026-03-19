# Microservicio para Ordenes de pago

## Resumen del microservicio
Microservicio reactivo (Spring WebFlux + R2DBC) que implementa la gestión de Payment Orders: envío (submit), consulta completa de una orden y consulta de estado. La API REST fue generada con OpenAPI y expone endpoints para crear y consultar órdenes. Además incluye:

- Auditoría de peticiones en base de datos (`audit_log`).
- Scripts SQL en `docker/mysql/init/` para inicializar/limpiar el esquema (00-cleanup.sql y schema.sql).

---

## Requerimientos
- Java 17
- Maven 3.x (o usar el wrapper incluido `mvnw` / `mvnw.cmd`)
- Docker y Docker Compose (para despliegue local reproducible)
- (Opcional) cliente `mysql` para consultas directas

---

## Instalación y Ejecución
1. Clona el repositorio y entra en la carpeta del proyecto:

```bash
git clone <repo-url> msvc_paymentOrders2
cd msvc_paymentOrders2
```

2. Crear el archivo de variables de entorno local a partir del ejemplo y editar valores sensibles:

Windows (cmd.exe):

```cmd
copy .env.example .env
```

PowerShell / Unix:

```bash
cp .env.example .env
```

3. Rellena `.env` con las credenciales y valores para tu entorno.

---

## Compilación local
Compilar el proyecto con Maven (sin ejecutar tests para un build rápido):

Windows:

```cmd
mvnw.cmd -DskipTests package
```

Unix / Mac:

```bash
./mvnw -DskipTests package
```

El jar resultante se ubicará en `target/` (p. ej. `target/payments-0.0.1-SNAPSHOT.jar`).

---

## Generación de cobertura de pruebas
El proyecto integra JaCoCo. Para ejecutar tests y generar reporte de cobertura:

```bash
# Ejecutar tests
./mvnw test
# o en Windows
mvnw.cmd test
```

Después del run, el reporte se encuentra en:

```
target/site/jacoco/index.html
```

---

## Ejecución local (sin Docker)
Puedes ejecutar la aplicación directamente con Maven o con el jar generado.

Con Maven:

```bash
./mvnw spring-boot:run
```

O ejecutando el jar:

```bash
java -jar target/payments-0.0.1-SNAPSHOT.jar
```

La aplicación leerá las variables de entorno (por ejemplo `SPRING_R2DBC_URL`) y la configuración en `src/main/resources/application.yml`.

---

## Ejecución con Docker
Se incluye un `Dockerfile` y un `docker-compose.yml` de ejemplo.

Levantar el stack (app + MySQL + init scripts):

```bash
cd /d D:\desarrollo\workspace\msvc_paymentOrders2
docker compose up --build -d
```
Visualizar los logs:

```bash
cd /d D:\desarrollo\workspace\msvc_paymentOrders2
docker compose logs -f paymentorders
docker compose logs -f db
```

Puntos importantes:
- El contenedor MySQL monta los scripts `docker/mysql/init` en `/docker-entrypoint-initdb.d`.
- Un servicio `db-init` (one-shot) aplica `00-cleanup.sql` y `schema.sql` para limpiar/crear tablas cuando lo ejecutes.
- El puerto MySQL en host está mapeado por defecto a `3307:3306` para evitar conflictos con MySQL local. Ajusta si lo prefieres.

Ver logs:
```bash
docker compose logs -f paymentorders
docker compose logs -f db
```

Parar y limpiar (incluye volúmenes):
```bash
docker compose down -v
```

---

## Servicio de auditoría
La auditoría persiste en la tabla `audit_log` en la base `payments`. Contiene campos como `request_id`, `path`, `method`, `status`, `payload`, `created_at`.

Ejemplo para consultar auditoría desde el host (MySQL mapeado a 3307):

```bash
mysql -h 127.0.0.1 -P 3307 -u root -p
# dentro de mysql:
USE payments;
SELECT * FROM audit_log ORDER BY created_at DESC LIMIT 100;
```

O usando `docker exec`:
```bash
docker exec -it msvc_paymentorders2-db-1 mysql -uroot -pexample -e "USE payments; SELECT * FROM audit_log ORDER BY created_at DESC LIMIT 100;"
```

---

## Servicios expuestos (endpoints principales)
API generada (base-path `/payment-initiation`):

  - POST /payment-initiation/payment-orders
  
  	Request:
  
  ```cmd
	  {
	    "externalId": "ext-1314",
	    "debtorIban": "ES7921000813610123456789",
	    "creditorIban": "ES7921000813610123456789",
	    "amount": 100.00,
	    "currency": "EUR",
	    "remittanceInfo": "Pago factura 2026-03",
	    "requestedExecutionDate": "2026-03-15"
	}
  ```
  
  	Response:
  
  ```cmd
	{
	    "paymentOrderId": "ext-1314",
	    "status": "PENDING"
	}
  ```
  - GET /payment-initiation/payment-orders/{id}
  
  	Response:

  ```cmd
	{
	    "paymentOrderId": "ext-1314",
	    "status": "PENDING"
	}
  ```
  - GET /payment-initiation/payment-orders/{id}/status
  
  	Response:

  ```cmd
	{
	    "paymentOrderId": "ext-1314",
	    "status": "PENDING",
	    "lastUpdate": "2026-03-13T22:41:17Z"
	}
  ```

OpenAPI / Swagger:
- `GET /v3/api-docs`
- Swagger UI (si está habilitado): `http://localhost:8080/swagger-ui.html` o `http://localhost:8080/swagger-ui/index.html`


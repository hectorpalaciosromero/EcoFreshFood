# EcoFreshFood

Plataforma integral de e-commerce basada en microservicios, diseñada para gestionar la trazabilidad, auditoría de calidad y venta de alimentos frescos.

## 📝 Resumen del Proyecto
El sistema implementa un flujo completo de supply chain para alimentos:
1. **Proveedores / Admin**: Dan de alta lotes de alimentos en estado pendiente.
2. **Inspectores**: Auditan físicamente la comida y la aprueban en el sistema.
3. **Clientes**: Exploran el catálogo de productos aprobados, agregan al carrito y generan órdenes.
4. **Sistema Core**: Valida inventario, procesa órdenes, gestiona concurrencia y dispara eventos asíncronos para notificaciones y analítica.

## 🏗️ Arquitectura y Tecnologías
La infraestructura sigue el patrón *Database-per-Service* y arquitectura orientada a eventos (EDA).

**Stack Tecnológico:**
- **Backend:** Java 21, Spring Boot 3.3.x
- **Frontend:** Angular 18, RxJS, TailwindCSS
- **Service Mesh & Cloud:** Spring Cloud (Gateway, Eureka Server, Config Server, OpenFeign)
- **Persistencia:** MySQL 8.0 (5 instancias independientes)
- **Mensajería Asíncrona:** RabbitMQ
- **Resiliencia:** Resilience4j (Circuit Breaker, Retries en comunicación síncrona)
- **Observabilidad:** Prometheus, Grafana, Zipkin (Traces distribuidos)
- **Seguridad:** Autenticación Stateless con JWT validado a nivel de API Gateway.

```text
[ Frontend Angular 18 ] 
          │
          ▼
[ API Gateway (Spring Cloud) ] ── (Filtro Seguridad JWT)
          │
          ├──► user-service         (MySQL) -> Gestión de identidades y roles
          ├──► product-service      (MySQL) -> Catálogo
          ├──► quality-service      (MySQL) -> Auditoría de alimentos
          ├──► inventory-service    (MySQL) -> Control de stock y reservas
          ├──► order-service        (MySQL) -> Orquestador de compras
          └──► report-service       (Agregador) -> Analítica de negocio
```

## ⚙️ Microservicios Core
* **`user-service`**: Login y registro. Emite tokens JWT.
* **`product-service`**: CRUD de productos. Solo muestra al cliente productos que tengan estatus `APPROVED`.
* **`quality-service`**: Uso exclusivo de inspectores. Emite el evento `quality.approved` a RabbitMQ.
* **`inventory-service`**: Mantiene el conteo exacto de stock.
* **`order-service`**: Valida con `product-service` (vía Feign) y descuenta de `inventory-service`. Dispara evento `order.created`.
* **`notification-service`**: Escucha eventos en RabbitMQ y envía recibos/alertas.
* **`report-service`**: Agrega datos para dashboards administrativos.

---

## 🚀 Guía de Despliegue Local

### Prerrequisitos
- Docker Engine & Docker Compose instalados.
- **Memoria RAM**: Asignar mínimo **6GB a 8GB** a Docker/WSL2 (se levantan múltiples JVMs y DBs).

### Pasos para iniciar
1. Clonar el repositorio y configurar variables de entorno:
```bash
cp .env.example .env
```
2. Levantar la infraestructura completa (Bases de datos, RabbitMQ, Microservicios y Frontend):
```bash
docker compose up -d --build
```
3. **Importante:** Esperar ~3 minutos. Los servicios dependen de que `config-server` y `eureka-server` estén saludables antes de iniciar. Puedes revisar el estado con:
```bash
docker compose ps
```

### Accesos y Puertos

| Servicio | URL | Credenciales |
|---|---|---|
| **Aplicación Web (Cliente/Inspector)** | `http://localhost:4200` | admin@ecofreshfood.com / inspector@ecofreshfood.com |
| **API Gateway** | `http://localhost:8080` | - |
| **Eureka (Service Discovery)** | `http://localhost:8761` | - |
| **RabbitMQ (Management)** | `http://localhost:15672` | guest / guest |
| **Grafana (Dashboards)** | `http://localhost:3000` | admin / ecofresh123 |
| **Zipkin (Distributed Tracing)** | `http://localhost:9411` | - |

## 📖 Documentación de APIs (Swagger UI)
Cada servicio documenta sus propios endpoints mediante OpenAPI/Swagger. Accede a ellos localmente en:
- Users: `http://localhost:8081/swagger-ui.html`
- Products: `http://localhost:8082/swagger-ui.html`
- Orders: `http://localhost:8083/swagger-ui.html`
- Quality: `http://localhost:8084/swagger-ui.html`
- Reports: `http://localhost:8086/swagger-ui.html`

## 🧹 Mantenimiento

Para detener el ecosistema preservando los datos de los volúmenes de MySQL:
```bash
docker compose down
```

Para hacer un "Hard Reset" (destruye contenedores y borra todas las bases de datos de volumen):
```bash
docker compose down -v
```

---
*Desarrollado por Hector Palacios*  
**Copyright © 2026 Hector Palacios. Todos los derechos reservados.**

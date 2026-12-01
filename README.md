# Backend Clínica Veterinaria PETSALUD

Backend REST (Spring Boot 3.3.6, Java 17, Maven) con **autenticación por usuario y contraseña**,
**autorización por rol** y una **suite de pruebas unitarias** (JUnit 5 + Mockito + Spring Security Test)
con reporte de cobertura **JaCoCo**.

> Asignatura Desarrollo Backend II (PBY2202) – Semana 6: *Aplicando mecanismos de autenticación en
> microservicios y validando su implementación con pruebas unitarias.*

## Tecnologías

| Herramienta | Uso |
|---|---|
| Spring Boot 3.3.6 / Java 17 | Framework y lenguaje |
| Spring Security (HTTP Basic + BCrypt) | Autenticación y roles |
| Spring Data JPA + MySQL | Persistencia |
| JUnit 5, Mockito, Spring Security Test | Pruebas unitarias y de seguridad |
| JaCoCo 0.8.12 | Cobertura de código |

## Estructura

```
src/main/java/com/petsalud/backendpetsalud
├── model/        Entidades y reglas de negocio (Cita, Mascota, Propietario, ExpedienteMedico,
│                 RegistroMedico, Producto, Venta, DetalleVenta, Usuario, enums)
├── repository/   Interfaces Spring Data JPA
├── service/      CitaService, ExpedienteService, VentaService
├── controller/   Endpoints REST (/api/citas, /api/expedientes, /api/ventas)
├── dto/          Objetos de entrada/salida (evitan exponer entidades JPA)
├── security/     SecurityConfig (roles) y CustomUserDetailsService
├── exception/    Excepciones de dominio y GlobalExceptionHandler (404/400/409/403)
└── config/       DataInitializer (usuarios y datos de demostración)

src/test/java/com/petsalud/backendpetsalud
├── model/        CitaTest, MascotaTest, ExpedienteMedicoTest, VentaTest   (reglas de dominio)
├── service/      CitaServiceTest, VentaServiceTest, ExpedienteServiceTest (Mockito)
├── security/     CustomUserDetailsServiceTest
└── controller/   *ControllerSecurityTest (@WebMvcTest + @WithMockUser: 401 / 403 / 2xx por rol)
```

## Matriz de autorización

| Endpoint | Anónimo | CLIENTE | VETERINARIO | ADMINISTRADOR |
|---|:-:|:-:|:-:|:-:|
| `POST /api/citas` (agendar) | 401 | ✅ | 403 | ✅ |
| `PUT /api/citas/{id}/cancelar` | 401 | ✅ | 403 | ✅ |
| `PUT /api/citas/{id}/completar` | 401 | 403 | ✅ | ✅ |
| `GET /api/citas/{id}` | 401 | ✅ | ✅ | ✅ |
| `GET/POST /api/expedientes/mascota/{id}/registros` | 401 | 403 | ✅ | ✅ |
| `POST /api/ventas` | 401 | ✅ | 403 | ✅ |

## Cómo ejecutar

Requisitos: JDK 17+ y (solo para levantar la API) MySQL. **Las pruebas no necesitan base de datos.**

```bash
# Pruebas + reportes + verificación de cobertura mínima (70 % de líneas)
./mvnw clean verify            # Windows: mvnw.cmd clean verify
# o solo pruebas
./mvnw test
```

Reportes generados:

* Resultados: `target/surefire-reports/` (TXT y XML)
* Cobertura HTML: `target/site/jacoco/index.html` · XML: `target/site/jacoco/jacoco.xml`

Levantar la API (variables opcionales `DB_URL`, `DB_USER`, `DB_PASSWORD`):

```bash
./mvnw spring-boot:run
```

Usuarios de demostración (se crean al iniciar con la BD vacía; **cámbialos fuera de un entorno de pruebas**):
`admin/admin123`, `vet/vet123`, `cliente/cliente123`.

```bash
curl -u cliente:cliente123 -X POST localhost:8080/api/citas \
     -H "Content-Type: application/json" \
     -d '{"mascotaId":1,"veterinarioId":2,"fechaHora":"2030-01-01T10:00:00"}'
```

## Qué validan las pruebas

* **Cita**: programación válida, rol veterinario obligatorio, fecha futura (valores límite), transiciones de estado
  (AGENDADA → COMPLETADA/CANCELADA), reprogramación.
* **ExpedienteMedico**: registros completos, acceso solo para VETERINARIO/ADMINISTRADOR, historial de solo lectura.
* **Mascota / Propietario**: asignación bidireccional, reasignación, múltiples mascotas, consistencia con citas y expediente.
* **Venta / Producto**: total, descuento de stock, stock insuficiente, cantidades límite, alerta de reabastecimiento, puntos.
* **Servicios**: conflicto de horarios, recursos inexistentes, atomicidad de la venta (Mockito).
* **Seguridad**: 401 sin credenciales, 403 con rol incorrecto, 2xx con rol correcto en cada endpoint.

## Alcance

El sistema de notificaciones (recordatorios y promociones) del caso no forma parte de las entidades evaluadas esta semana
y queda como trabajo futuro.
...

## Integración continua

`.github/workflows/ci.yml` ejecuta `./mvnw verify` en cada push y publica los reportes como artefactos.

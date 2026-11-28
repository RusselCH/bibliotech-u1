# BiblioTech · Estrategia integral de pruebas del software

Producto Académico U1 · Pruebas y Despliegue del Software · Universidad Peruana Unión

Sistema de préstamos de biblioteca (Spring Boot 3 + Angular 19) con su estrategia de pruebas por niveles:
JUnit 5, camino básico, Mockito, JaCoCo, @WebMvcTest, @SpringBootTest, Angular (TestBed /
HttpTestingController), Cypress y Postman/Newman.

## Entorno

| Herramienta | Versión usada |
|---|---|
| Java (JDK) | 17 |
| Maven | 3.9.11 (incluido con `mvnw` / `mvnw.cmd`, se descarga solo) |
| Spring Boot | 3.4.5 |
| Node.js | 20 o 22 |
| Angular CLI | 19 |
| Cypress | 14 |
| Newman | 6 |
| PostgreSQL | 16/17 (opcional: el perfil `demo` usa H2 en memoria) |

## Estructura

```
bibliotech/
├── backend/            Spring Boot (controller, service, repository, model)
│   └── src/test/java/pe/edu/upeu/bibliotech/
│       ├── unitarias/      JUnit 5 (RN-01, RN-02) + camino básico (RN-03, RN-04)
│       ├── mockito/        PrestamoService, LibroService, EstudianteService con @Mock
│       └── integracion/    @WebMvcTest y @SpringBootTest
├── frontend/           Angular: libros/ (Pantalla 1) y prestamos/ (Pantalla 2) + *.spec.ts
├── e2e/                Cypress: 3 flujos
├── postman/            coleccion.json y entorno.json
└── docs/               informe, grafos de flujo y capturas
```

## Reglas de negocio

| Código | Función | Endpoint |
|---|---|---|
| RN-01 | Registrar libro (ISBN obligatorio y único, título y autor obligatorios, ejemplares ≥ 0) | `GET/POST /api/libros`, `GET /api/libros/{id}` |
| RN-02 | Registrar estudiante (DNI de 8 dígitos y único, nombre obligatorio, estado ACTIVO) | `GET/POST /api/estudiantes` |
| RN-03 | Registrar préstamo (libro existe, ejemplares > 0, estudiante ACTIVO, máx. 3 activos) | `GET/POST /api/prestamos` |
| RN-04 | Devolver libro (préstamo existe y ACTIVO; sube un ejemplar) | `PUT /api/prestamos/{id}/devolucion` |

## Cómo ejecutar

### 1. Backend

```bash
cd backend
# Windows: mvnw.cmd ...   Linux/Mac/Git Bash: ./mvnw ...
mvnw.cmd test                                  # unitarias + camino básico + Mockito
mvnw.cmd verify                                # + @WebMvcTest/@SpringBootTest + JaCoCo (mínimo 80 %)
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo   # API en :8081 con H2 y datos de ejemplo
```

Reporte de cobertura: `backend/target/site/jacoco-total/index.html`.

Para usar PostgreSQL en lugar de H2, crear la base `bibliotech` y ejecutar sin perfil, definiendo
`DB_URL`, `DB_USER` y `DB_PASSWORD` como variables de entorno (las credenciales no se guardan en el repositorio).

### 2. Frontend

```bash
cd frontend
npm install
npx ng test --watch=false --code-coverage     # pruebas Angular (reporte en coverage/)
npx ng serve                                  # http://localhost:4200
```

### 3. E2E con Cypress (backend en perfil demo + frontend levantados)

```bash
cd e2e
npm install
npx cypress run
```

### 4. API con Newman (backend en perfil demo)

```bash
npm install -g newman
newman run postman/coleccion.json -e postman/entorno.json
```

> La colección y el flujo 3 de Cypress usan los datos de ejemplo del perfil `demo`
> (estudiante 2 INACTIVO, libro 3 sin ejemplares). Reinicie el backend para partir de cero.

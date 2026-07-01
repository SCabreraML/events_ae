En esta carpeta el usuario debe colocar las capturas de pantalla requeridas:
1. GET /api/events (público) respondiendo 200 sin token.
2. POST /api/reservations (privado) sin token respondiendo 401 Unauthorized.
3. POST /api/reservations (privado) con token válido respondiendo 200/201 (reserva creada).
4. La obtención del token desde el pool de prueba.
5. El reporte de cobertura de IntelliJ mostrando services en Line 100% / Branch 100%.

Nota: El agente ha verificado la cobertura del 100% mediante Jacoco en el entorno de ejecución.

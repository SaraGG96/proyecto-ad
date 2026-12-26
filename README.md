# Proyecto AD Gestión de panadería

## Requisitos
JDK 21, Docker Desktop.

## Arrancar en desarrollo
copy .env.example .env  
docker compose up -d db  
.\gradlew.bat bootRun


## Todo en Docker
docker compose --profile full up --build

abrir http://localhost:8080


## Estado frente a la rúbrica

Los estados de esta lista describen lo que se puede comprobar en el repositorio: **Hecho** está implementado, **Parcial** está empezado pero no cubre todo el requisito y **Pendiente** no tiene evidencia suficiente aquí. Los vídeos, la presentación y el trabajo de equipo pueden realizarse fuera del repositorio; añadid sus enlaces o archivos cuando estén preparados.

### Funcionalidad del proyecto

**Supuesto del proyecto — Hecho.** La panadería recibe reservas anticipadas de productos. Los clientes las preparan desde la aplicación y el personal consulta y resuelve las reservas para organizar los pedidos.

**Inicio de sesión y roles — Parcial.** Spring Security protege las áreas según el rol. Los clientes registrados tienen `USER`; el personal y la administración usan `PERSONAL` y `ADMIN`. El registro público no permite crear administradores. Falta un modo público de solo lectura: actualmente, salvo las páginas de acceso y registro, se exige iniciar sesión. Las sesiones JWT no están implementadas; la rúbrica las presenta como recomendación y también como extra.

**CRUD de entidades y relaciones — Parcial.**

- `Usuario`: el cliente se registra y el administrador puede consultar, editar y eliminar cuentas.
- `Reserva`: el cliente puede crear y consultar sus reservas; el personal cambia su estado; el cliente puede cancelarlas y el administrador puede eliminarlas.
- `Producto`: el administrador puede editar nombres y precios desde `/admin/menu` y eliminar artículos. Al eliminar uno, se borran solo sus líneas de las reservas; las reservas se conservan. 
- Las reservas se relacionan con el usuario y con sus líneas; cada línea se relaciona con un producto. Las líneas se crean junto con la reserva y se eliminan con ella, pero no se pueden editar independientemente desde la interfaz. El código utiliza relaciones `ManyToOne` y `OneToMany`. Falta ofrecer la gestión completa de las relaciones y no se ven implementados los tres tipos distintos que pide la rúbrica (`1:1`, `1:N` y `N:N`).

**Lógica del proyecto — Hecho.** El flujo principal de reservas está implementado: seleccionar fecha y productos, crear la reserva, consultar su estado, completarla o rechazarla desde el portal de personal, y cancelarla o eliminarla según el rol. El catálogo inicial contiene únicamente los productos y precios actuales de la panadería. 

**Vistas Thymeleaf y navegación — Parcial.** Hay vistas para los portales de cliente, personal y administración, con enlaces entre algunas secciones. Falta un menú común que permita moverse claramente entre las secciones una vez iniciada la sesión.

**API REST — Pendiente.** Los controladores actuales sirven vistas Thymeleaf y procesan formularios. Falta un `RestController` para una entidad que exponga operaciones HTTP `GET`, `POST`, `PUT` y `DELETE`.

**Pruebas — Hecho.** Hay pruebas de la capa de servicio y de la capa web con `MockMvc`. Las pruebas de exportación CSV se ejecutan con:

```powershell
.\gradlew.bat test --tests com.equipo.proyecto.service.ExportadorReservasCsvTest --tests com.equipo.proyecto.controller.ReservaControllerTest
```

**Base de datos — Hecho.** La aplicación utiliza MySQL y puede conectarse a un host configurado. Docker Compose levanta MySQL localmente.

### 4. Biblioteca nueva integrada — Hecho

La biblioteca integrada es **Apache Commons CSV**. Se usa para exportar las reservas que el personal ve en `/personal`: se puede descargar el día filtrado o todas las reservas, con columnas de fecha, cliente, producto, cantidad, importes y estado. El archivo usa punto y coma como separador y codificación UTF-8. No requiere configuración adicional. La prueba y el comando para ejecutarla están indicados en el apartado «Pruebas».

### 5. Documentación — Parcial

- **Supuesto del proyecto — Hecho.** Descrito arriba; ampliar si el equipo tiene más supuestos o reglas de negocio.
- **Diagrama ER con notación Crow’s Foot — Pendiente.**
- **Propuestas de mejora, opciones y control de errores — Parcial.** La aplicación ya valida formularios y muestra errores en varios flujos; falta documentar propuestas de mejora y explicar el control de errores de forma sistemática.
- **Conclusiones, opinión, dedicación temporal y cualificación estimada — Pendiente.** 

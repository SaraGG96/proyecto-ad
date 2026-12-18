# Proyecto AD Gestión de panadería

## Requisitos
JDK 21, Docker Desktop.

## Arrancar en desarrollo
copy .env.example .env  
docker compose up -d db  
.\gradlew.bat bootRun

abrir http://localhost:8080

## Todo en Docker
docker compose --profile full up --build

El perfil `full` también inicia la aplicación en el puerto 8080. No lo ejecutes a la vez que `bootRun`; detén una instancia antes de iniciar la otra.

## Registro e inicio de sesión

Desde la página inicial, un cliente puede crear una cuenta con un nombre de usuario único y una contraseña de entre 8 y 72 caracteres. Las contraseñas se guardan usando BCrypt y las cuentas registradas reciben el rol `USER`; el formulario público no permite crear cuentas `ADMIN`.

Después de iniciar sesión, el cliente accede a `/cliente`. La sección de reservas todavía es una página provisional y se completará cuando se implemente esa funcionalidad.

El portal de personal no permite el registro público. Mientras la aplicación no esté en producción, se crea automáticamente la cuenta `personal` al iniciar si todavía no existe. Configura `PERSONAL_PASSWORD` en tu fichero `.env` (no se guarda en el repositorio); en Docker Compose se pasa esa misma variable al contenedor. Al iniciar sesión desde el portal de personal, la cuenta se dirige a `/personal`, que por ahora es una página provisional. Las rutas `/cliente` y `/personal` solo están disponibles para su rol correspondiente.

## Reservas de clientes

En `/cliente`, cada cliente puede reservar productos del catálogo provisional con las cantidades que necesite. El catálogo de ejemplo se añade a la base de datos al iniciar la aplicación si todavía no hay productos. Cada envío crea una reserva pendiente con el nombre y precio de los productos en ese momento; las reservas quedan asociadas a la cuenta y siguen disponibles al volver a iniciar sesión. El personal puede marcar una reserva pendiente como completada o rechazarla desde `/personal`. El cliente puede cancelar cualquiera de sus reservas, incluso si ya estaba completada o rechazada; en ese caso el estado pasa a cancelada y se actualiza también en el portal de personal.

El portal de personal muestra las reservas agrupadas por día y producto, con el nombre del cliente y la cantidad en cada línea. Se puede seleccionar un día para filtrar la lista o volver a mostrar todos los días.

## Contexto

Esta será una app ideada a la gestión de una panadería, para facilitar la gestión de los empleados a la hora de administrar las reservas de los clientes.  
La App en si misma ofrecerá un portal para que el cliente se registre e identifique, en el que podrá efectuar sus reservas, y también el portal dedicado al trabajador donde se gestionarán las compras.

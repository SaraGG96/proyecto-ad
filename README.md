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

El portal de personal no permite el registro público. Mientras la aplicación no esté en producción, se crean automáticamente las cuentas `personal` y `admin` al iniciar si todavía no existen. Configura `PERSONAL_PASSWORD` y `ADMIN_PASSWORD` en tu fichero `.env` (no se guardan en el repositorio); en Docker Compose se pasan esas variables al contenedor. Ambas cuentas acceden desde el portal de personal y se dirigen a `/personal`. El administrador ve las herramientas exclusivas de administración; por ahora, puede eliminar reservas. Las rutas `/cliente`, `/personal` y `/admin` están protegidas según el rol correspondiente.

## Reservas de clientes

En `/cliente`, cada cliente puede elegir el día de la reserva (hoy o una fecha futura) y reservar productos del catálogo provisional con las cantidades que necesite. El catálogo de ejemplo se añade a la base de datos al iniciar la aplicación si todavía no hay productos. Cada envío crea una reserva pendiente con el nombre y precio de los productos en ese momento; las reservas quedan asociadas a la cuenta y siguen disponibles al volver a iniciar sesión. El personal puede marcar una reserva pendiente como completada o rechazarla desde `/personal`. El cliente puede cancelar cualquiera de sus reservas, incluso si ya estaba completada o rechazada; en ese caso el estado pasa a cancelada y se actualiza también en el portal de personal.

El portal de personal muestra las reservas agrupadas por día y producto, con el nombre del cliente y la cantidad en cada línea. Se puede seleccionar un día para filtrar la lista o volver a mostrar todos los días.

El administrador puede gestionar todas las cuentas desde «Gestionar usuarios» en el portal de personal: cambiar nombre, rol y opcionalmente la contraseña, o eliminar una cuenta y sus reservas. No se muestran contraseñas guardadas; si el administrador modifica su propia cuenta, tendrá que iniciar sesión de nuevo. La aplicación impide eliminar o degradar al último administrador.

## Contexto

Esta será una app ideada a la gestión de una panadería, para facilitar la gestión de los empleados a la hora de administrar las reservas de los clientes.  
La App en si misma ofrecerá un portal para que el cliente se registre e identifique, en el que podrá efectuar sus reservas, y también el portal dedicado al trabajador donde se gestionarán las compras.

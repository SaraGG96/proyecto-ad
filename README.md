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

## Contexto

Esta será una app ideada a la gestión de una panadería, para facilitar la gestión de los empleados a la hora de administrar las reservas de los clientes.  
La App en si misma ofrecerá un portal para que el cliente se registre e identifique, en el que podrá efectuar sus reservas, y también el portal dedicado al trabajador donde se gestionarán las compras.

# Proyecto AD Gestión de panadería

## Requisitos
JDK 21, Docker Desktop.

## Arrancar en desarrollo
copy .env.example .env  
docker compose up -d db  
.\gradlew bootRun

abrir http://localhost:8080

## Todo en Docker
docker compose --profile full up --build

## Contexto

Esta será una app ideada a la gestión de una panadería, para facilitar la gestión de los empleados a la hora de administrar las reservas de los clientes.  
La App en si misma ofrecerá un portal para que el cliente se registre e identifique, en el que podrá efectuar sus reservas, y también el portal dedicado al trabajador donde se gestionarán las compras.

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

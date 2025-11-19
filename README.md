# Sistema de Gestion para comedores universitarios

En este repositorio se encuentra el código fuente desarrollado por estudiantes de la Facultad de Ingeniería de la Universidad de Buenos Aires como parte de un trabajo práctico de la materia Ingeniería de Software I. El sitio permite la creación de usuarios y la gestión de ingredientes, menús, promociones y otros recursos de un comedor universitario.

## Componentes y Tecnologia Utilizadas

### [Backend](./backend/README.md)

Proyecto desarrollado en Java/Spring Boot, encargado de implementar la lógica de dominio y gestionar las operaciones del sistema.

### [Frontend](./frontend/README.md)

Aplicación desarrollada en TypeScript/React, que ofrece una interfaz clara y amigable para interactuar con la lógica de negocio.

### [Ingress](./ingress/README.md)

Servicio basado únicamente en Docker, que se encarga de redirigir las solicitudes HTTP a los contenedores correspondientes según su configuración.
Permite unificar múltiples servicios bajo un mismo dominio.

### Base de datos
Se utiliza el sistema gestor de base de datos PostgreSQL, que permite almacenar de forma persistente la información del sistema.

### Docker
Se utiliza para garantizar entornos seguros y facilmente desplegables. Cada parte del sistema se ejecuta dentro de su propio contenedor, dando independencia y facilitando la configuracion de los mismos

### Git
Se utiliza como sistema de control de versiones para organizar y facilitar el desarrollo entre varios colaboradores.

### Gestion de tareas
Se utiliza Jira para planificar y realizar un seguimiento sobre las tareas a implementar. Permite organizar y coordinar el avance del proyecto.

## Ejecucion local del sistema
1. Ubicarse en el directorio raiz del TP en una terminal
2. Con docker ejecutando, levantar los contenedores utilizando el siguiente comando:
```bash
   docker compose up -d --build --remove-orphans
   ```
3. Ingresar a la [pagina](http://localhost:20300) desde un navegador.
4. Ademas, se proveen diferentes puertos para ejecutar aplicaciones que nos ayudaron a desarrollar la aplicacion.
   - [Adminer](http://localhost:20302): Herramienta de gestion de bases de datos, permite visualizar los datos mediante una interfaz.
   - [Swagger](http://localhost:20300/api/swagger-ui/index.html): Herramienta que permite escribir, diseñar, utilizar y consumir APIs RESTful.

## Análisis de Diseño

Antes de iniciar el desarrollo realizamos un análisis completo del flujo y funcionamiento esperado del sitio web. En la carpeta **`/docs`** se encuentran todos los artefactos generados durante esta etapa, incluyendo:

* **UX Personas**
* **Historias de usuario**
* **Mapas de empatía**

Estos documentos nos permitieron comprender mejor a nuestros usuarios, sus necesidades y los escenarios de uso del sistema.

Además, en esta misma carpeta se detalla la **metodología de trabajo** adoptada y el progreso documentado de cada **planing poker** y **sprint**, mostrando la evolución del proyecto a lo largo del proceso de desarrollo.

## CI/CD

El proyecto esta diseñado para hacer un deploy en un servidor en la nube.

![Server layout, showing how all the containers nest](docs/server.png)

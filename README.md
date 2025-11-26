# Sistema de Gestión para Comedores Universitarios

## TA046 - Ingeniería de Software I - Curso 2

### **Integrantes del proyecto**

* 111691 — Florencia Lopez Ovenza @mlopezo1
* 111696 — Manuel Peñalva @Manupenalva
* 111753 — Diego Cortez @diegoocortez
* 111828 — Fabricio Batastini @Fbatastini
* 111942 — Facundo Barrasso @FacundoBarrasso
* 112180 — Facundo Madotta @fmadotta

---

## **Descripción**

Este repositorio contiene el código fuente desarrollado por estudiantes de la Facultad de Ingeniería de la Universidad de Buenos Aires como parte del trabajo práctico de la materia *Ingeniería de Software I*.
El sistema permite la creación de usuarios y la gestión de ingredientes, menús, promociones y otros recursos de un comedor universitario.

---

## **Componentes y Tecnologías Utilizadas**

### **[Backend](./backend/README.md)**

Proyecto desarrollado en **Java/Spring Boot**, encargado de implementar la lógica de dominio y gestionar las operaciones del sistema.

### **[Frontend](./frontend/README.md)**

Aplicación desarrollada en **TypeScript/React**, que provee una interfaz clara y amigable para interactuar con la lógica de negocio.

### **[Ingress](./ingress/README.md)**

Servicio basado en **Docker**, responsable de redirigir las solicitudes HTTP a los contenedores correspondientes, unificando múltiples servicios bajo un mismo dominio.

### **Base de datos**

Se utiliza **PostgreSQL** como sistema gestor para almacenar de forma persistente los datos del sistema.

### **Docker**

Docker se emplea para garantizar entornos seguros y fácilmente desplegables.
Cada componente del sistema se ejecuta en su propio contenedor, brindando independencia y facilitando la configuración.

### **Git**

Se utiliza **Git** como sistema de control de versiones, lo que permite organizar y facilitar el trabajo colaborativo.

### **Gestión de tareas**

Se utiliza **Jira** para planificar, asignar y seguir las tareas del proyecto. Esto permite coordinar el trabajo y visualizar el progreso de cada sprint.

---

## **Ejecución local del sistema**

1. Ubicarse en el directorio raíz del TP desde una terminal.
2. Con Docker ejecutándose, levantar los contenedores con el siguiente comando:

```bash
docker compose up -d --build --remove-orphans
```

3. Acceder al sitio desde un navegador:
   👉 **[http://localhost:20300](http://localhost:20300)**

4. Se proveen además varias herramientas útiles para el desarrollo:

   * **Adminer:** [http://localhost:20302](http://localhost:20302)
     Permite gestionar la base de datos desde una interfaz gráfica.
   * **Swagger:** [http://localhost:20300/api/swagger-ui/index.html](http://localhost:20300/api/swagger-ui/index.html)
     Permite documentar y probar la API REST de forma interactiva.

---

## **Análisis de Diseño**

Antes de iniciar el desarrollo, realizamos un análisis completo del flujo y funcionamiento esperado del sistema.
En la carpeta **`/docs`** se encuentran todos los artefactos generados durante esta etapa, incluyendo:

* **UX Personas**
* **Historias de usuario**
* **Mapas de empatía**

Estos documentos ayudaron a comprender mejor a los usuarios y sus necesidades.

En esta misma carpeta también se detalla la **metodología de trabajo**, así como los registros de cada **Planning Poker** y **Sprint**, mostrando la evolución del proyecto.

## Metodología de trabajo
A lo largo del proyecto adoptamos una metodología de trabajo basada en **Scrum**, organizando el desarrollo en sprints y documentando cada instancia en la carpeta **`/docs`**, donde se registran los *Planning Poker*, *Daily Scrums*, *Sprint Reviews* y *Sprint Retrospectives*.

### **Asignación de roles**

Para cada sprint distribuimos los roles Scrum entre los integrantes del grupo de manera rotativa, con el objetivo de que todos pudieran experimentar diferentes responsabilidades.
La asignación se realizó al azar, con la única restricción de **no repetir roles de alta responsabilidad** (Scrum Master, Product Owner, QA) hasta que cada integrante hubiera pasado por ellos al menos una vez.
El rol de desarrollador, naturalmente, se repitió entre los miembros del equipo.

### **Rol del QA**

El rol de **Quality Assurance (QA)** tuvo una participación clave en cada sprint. Sus responsabilidades incluyeron:

* Validar el correcto funcionamiento de cada nueva funcionalidad.
* Verificar criterios de aceptación definidos en las historias de usuario.
* Probar la integración entre frontend y backend.

El trabajo del QA permitió asegurar que los incrementos entregados en cada sprint cumplieran con los estándares de calidad acordados.

---

## **Decisiones Tomadas**

* El encargado también puede cambiar el estado de los pedidos.
* Un pedido que está siendo preparado no puede ser cancelado.
* El rol del usuario se envía a través del token (proporcionado por la cátedra).
* La zona horaria es fija (Argentina), ya que el sistema corresponde a un comedor de la UBA y no consideramos necesario adaptarse a la zona horaria del cliente.
* Un menu no puede tener un ingrediente repetido, si puede tener mas de 1 en cantidad pero no se puede poner como dos ingredientes. Si eso pasa, aparece un mensaje de error y se crea con solo un ingrediente de esos dos iguales.

### Roles en Token JWT

Si bien no es recomendable o realista, los token JWT de sesiones contienen dentro suyo los roles respectivos de cada usuario. Esto puede generar que mediante algun programa de edición JWT, el rol autocontenido del token pueda ser modificado, permitiendole a un usuario acceder a más privilegios de los que debería poseer. Sin embargo, nos guiamos por la implementación previa del ejemplo y optamos por mantener esta decisión, para evitar comparar con la base de datos ante cada consulta realizada por un usuario del sistema. A pesar de esto, una mejor práctica hubiera sido implementar una caché, que se encargue de brindar el rol, sin necesidad de guardarlo en el token de sesion, evitando así problemas de seguridad en la página


---

## **CI/CD**

El proyecto está diseñado para realizar el despliegue en un servidor en la nube.

![Server layout, showing how all the containers nest](docs/server.png)

## **Implementacion** 

### Uso de patrones

* Factory: A la hora de implementar evaluadores en promociones, se utiliza factory para decidir que tipo de evaluator instanciar segun el enum de beneficios o condiciones.
* Strategy: Las instancias de evaluator que se hacen en promociones, implementan una interfaz que permite validar las columnas necesarias para guardar las condiciones/beneficios en la base de datos, chequear el descuento que aplican o evaluar el cumplimiento de las condiciones necesarias
* Interpreter: Utilizado para chequear un conjunto de varios tipos de condiciones elaboradas, a la hora de chequear si una imagen cuenta con el formato correcto
  * La clase ProfileImageValidator utiliza el patron interpreter formando un arbol, que anida los validadores de formato jpeg, jpg o svg, con una condicion or, para asi validar que el formato de imagen sea correcto




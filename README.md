# 🦷 OdontoAsociados Online

### Gestión odontológica fácil, organizada y eficiente.

Aplicación web para la gestión integral de consultorios odontológicos.

![Estado](https://img.shields.io/badge/Estado-En%20desarrollo-1677C8?style=for-the-badge)
![SENA](https://img.shields.io/badge/SENA-Tecnólogo%20ADSO-005A9C?style=for-the-badge)
![PMV](https://img.shields.io/badge/PMV-3%20módulos-2E8B57?style=for-the-badge)

📂 [Repositorio del proyecto en GitHub](https://github.com/Natsumychan/odontoasociados-online)

---

## 📑 Tabla de contenido

- [🦷 OdontoAsociados Online](#-odontoasociados-online)
    - [Gestión odontológica fácil, organizada y eficiente.](#gestión-odontológica-fácil-organizada-y-eficiente)
  - [📑 Tabla de contenido](#-tabla-de-contenido)
  - [📝 Descripción](#-descripción)
  - [🎯 Objetivo](#-objetivo)
  - [📌 Alcance del PMV](#-alcance-del-pmv)
  - [👥 Roles del sistema](#-roles-del-sistema)
  - [🛠️ Tecnologías utilizadas](#️-tecnologías-utilizadas)
    - [Frontend](#frontend)
    - [Backend](#backend)
    - [Base de datos](#base-de-datos)
  - [🏗️ Arquitectura del proyecto](#️-arquitectura-del-proyecto)
    - [Componentes](#componentes)
  - [📁 Estructura del repositorio](#-estructura-del-repositorio)
  - [⚙️ Requisitos previos](#️-requisitos-previos)
  - [🚀 Instalación y configuración](#-instalación-y-configuración)
    - [1. Clonar el repositorio](#1-clonar-el-repositorio)
    - [2. Configurar la base de datos](#2-configurar-la-base-de-datos)
    - [3. Configurar las variables de entorno del backend](#3-configurar-las-variables-de-entorno-del-backend)
    - [4. Configuración de application.properties](#4-configuración-de-applicationproperties)
    - [5. Ejecutar el backend](#5-ejecutar-el-backend)
    - [6. Instalar y ejecutar el frontend](#6-instalar-y-ejecutar-el-frontend)
  - [🔐 Seguridad](#-seguridad)
  - [🧪 Pruebas](#-pruebas)
    - [Herramienta de pruebas](#herramienta-de-pruebas)
  - [📸 Evidencias visuales](#-evidencias-visuales)
  - [📊 Estado del proyecto](#-estado-del-proyecto)
  - [👩‍💻 Autoría](#-autoría)
    - [🔗 Repositorio](#-repositorio)

---

## 📝 Descripción

**OdontoAsociados Online** es una aplicación web orientada a facilitar la administración de consultorios odontológicos mediante herramientas digitales que permiten organizar la información de los pacientes, gestionar las citas y administrar los tratamientos y registros de historia clínica.

El proyecto está enfocado inicialmente en consultorios odontológicos de **La Ceja, Antioquia, Colombia**.

## 🎯 Objetivo

Desarrollar una solución web que permita centralizar y organizar los procesos administrativos y clínicos básicos de un consultorio odontológico, facilitando el acceso a la información de acuerdo con los roles y permisos de cada usuario.

## 📌 Alcance del PMV

El producto mínimo viable contempla tres módulos principales:

| 👤 Gestión de pacientes | 📅 Gestión de citas | 🦷 Tratamientos e historias clínicas |
|---|---|---|
| Registro, consulta y administración de la información de los pacientes. | Programación y consulta de citas odontológicas. | Organización de tratamientos y registros clínicos. |

> **Nota:** El módulo de facturación no forma parte del alcance del PMV actual.

## 👥 Roles del sistema

| Rol | Responsabilidad general |
|---|---|
| 🛡️ Administrador | Administración de usuarios y control de accesos. |
| 🩺 Odontólogo | Gestión de tratamientos y registros clínicos. |
| 🗓️ Recepcionista | Apoyo en la administración de pacientes y citas. |
| 👤 Paciente | Consulta de su información, citas y tratamientos. |

Los permisos de acceso se diferencian según las responsabilidades de cada rol.

## 🛠️ Tecnologías utilizadas

### Frontend

![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=323330)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)

- React Router DOM.
- Lucide.

### Backend

![Java](https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

- Java 21.
- Spring Boot 3.5.7.
- Spring Security.
- JSON Web Token (JWT).
- BCrypt.
- MapStruct.

### Base de datos

![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

## 🏗️ Arquitectura del proyecto

El sistema utiliza una arquitectura cliente-servidor. El frontend desarrollado con React consume los servicios REST implementados en Spring Boot, mientras que el backend gestiona la comunicación con MySQL.

```mermaid
flowchart TD
    A["👤 Usuario"] --> B["💻 Frontend<br/>React + Vite"]
    B <-->|"HTTP / JSON"| C["⚙️ Backend<br/>Spring Boot"]
    C --> D["🔐 Spring Security + JWT"]
    D --> E[("🗄️ MySQL")]
```

### Componentes

| Componente | Tecnología | Función |
|---|---|---|
| 💻 Interfaz de usuario | React | Presentación e interacción con el sistema. |
| ⚙️ Servidor de aplicaciones | Spring Boot | Procesamiento de solicitudes y lógica del negocio. |
| 🔐 Seguridad | Spring Security y JWT | Autenticación y control de acceso. |
| 🗄️ Persistencia | MySQL | Almacenamiento de la información. |

## 📁 Estructura del repositorio

El proyecto se encuentra organizado en un único repositorio de GitHub, con directorios independientes para el frontend y el backend.

```text
odontoasociados-online/
│
├── Backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── .env.example
│   └── pom.xml
│
├── Frontend/
│   └── src/
│
├── DataBase/
│   └── esquema.sql
│
└── README.md
```

## ⚙️ Requisitos previos

Antes de instalar el proyecto, es necesario contar con:

- ☕ Java Development Kit (JDK) 21.
- 🟢 Node.js y npm.
- 🗄️ MySQL Server.
- 📦 Maven o el Maven Wrapper incluido en el backend.
- 🔧 Git.

## 🚀 Instalación y configuración

### 1. Clonar el repositorio

Abrir una terminal y ejecutar:

```bash
git clone https://github.com/Natsumychan/odontoasociados-online.git
cd odontoasociados-online
```

### 2. Configurar la base de datos

1. Iniciar el servidor MySQL.
2. Crear la base de datos que se utilizará para el proyecto.
3. Ejecutar el script `DataBase/esquema.sql` para crear la estructura de las tablas.
4. Verificar que el nombre de la base de datos coincida con el configurado en `DB_URL`.

### 3. Configurar las variables de entorno del backend

El backend utiliza variables de entorno para evitar que las credenciales de conexión a MySQL y la clave secreta de JWT queden escritas directamente en el código fuente.

Dentro del directorio `Backend` se encuentra el archivo `.env.example`, que sirve como plantilla de configuración.

**Paso 1.** Crear una copia de `.env.example` y nombrarla `.env`.

**Paso 2.** Configurar las variables según el entorno local:

```properties
# Configuración de conexión a MySQL
DB_URL=jdbc:mysql://localhost:3306/nombre_base_datos?useSSL=false&serverTimezone=UTC
DB_USERNAME=tu_usuario_mysql
DB_PASSWORD=tu_contrasena_mysql

# Configuración JWT
JWT_SECRET=reemplazar_por_una_clave_segura_de_al_menos_32_bytes
JWT_EXPIRATION=3600000
```

**Descripción de las variables:**

| Variable | Descripción |
|---|---|
| `DB_URL` | Dirección de conexión al servidor MySQL y nombre de la base de datos. |
| `DB_USERNAME` | Usuario configurado en MySQL. |
| `DB_PASSWORD` | Contraseña del usuario de MySQL. |
| `JWT_SECRET` | Clave secreta para firmar los tokens JWT. |
| `JWT_EXPIRATION` | Tiempo de expiración del token, expresado en milisegundos. |

Consideraciones:

- Si el usuario de MySQL no tiene contraseña, `DB_PASSWORD` puede quedar vacío.
- `JWT_SECRET` debe ser una clave segura de al menos 32 bytes.
- `JWT_EXPIRATION=3600000` establece una duración de una hora para los tokens.
- Los valores del ejemplo deben reemplazarse por los correspondientes al entorno de ejecución.

> 🔒 **Importante:** El archivo `.env` contiene información sensible y no debe publicarse en GitHub. El archivo `.env.example` sí debe incluirse en el repositorio, ya que contiene nombres de variables y valores de referencia, sin credenciales reales.

### 4. Configuración de application.properties

El archivo `Backend/src/main/resources/application.properties` utiliza referencias a las variables de entorno:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION:3600000}
```

De esta manera, los valores de configuración se obtienen desde el entorno local y no quedan almacenados directamente en el archivo de propiedades.

### 5. Ejecutar el backend

Abrir una terminal en el directorio `Backend` y ejecutar en Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

También puede utilizarse Maven instalado localmente:

```bash
mvn spring-boot:run
```

### 6. Instalar y ejecutar el frontend

Abrir una segunda terminal, ingresar al directorio `Frontend` y ejecutar:

```bash
npm install
```

Luego iniciar el servidor de desarrollo:

```bash
npm run dev
```

Abrir en el navegador la dirección local indicada por Vite en la terminal.

## 🔐 Seguridad

El proyecto incorpora mecanismos de seguridad para proteger el acceso a los recursos de la aplicación:

- 🔑 Autenticación mediante documento y contraseña.
- 🔒 Protección de contraseñas mediante BCrypt.
- 🎫 Autenticación basada en tokens JWT.
- 🛡️ Control de acceso mediante roles.
- 🔐 Protección de endpoints que requieren autenticación.
- 👥 Validación del estado de los usuarios.
- ⚙️ Externalización de credenciales y claves sensibles mediante variables de entorno.

## 🧪 Pruebas

Se han realizado pruebas de API mediante Postman para verificar el comportamiento de los servicios implementados.

Entre las verificaciones realizadas se encuentran:

- Inicio de sesión con credenciales válidas e inválidas.
- Acceso a endpoints protegidos.
- Consulta de usuarios.
- Consulta de pacientes.
- Consulta de odontólogos.
- Consulta de citas.
- Validación de solicitudes incorrectas.
- Manejo de recursos inexistentes.
- Respuestas ante usuarios inactivos.

### Herramienta de pruebas

![Postman](https://img.shields.io/badge/Postman-FF6C37?style=for-the-badge&logo=postman&logoColor=white)

## 📸 Evidencias visuales

En esta sección se podrán incorporar capturas reales de los prototipos, interfaces implementadas y pruebas de API.

> Las imágenes deben corresponder a evidencias reales del proyecto y no a ilustraciones de referencia.

Cuando las capturas estén guardadas en el repositorio, pueden agregarse de esta manera:

**Prototipos de interfaz**

![Prototipos de OdontoAsociados Online](docs/images/mi_perfil.png)
![Prototipos de OdontoAsociados Online](docs/images/inicio_agendar_cita_fecha.png)
![Prototipos de OdontoAsociados Online](docs/images/inicio_agendar_cita_hora.png)
![Prototipos de OdontoAsociados Online](docs/images/inicio_agendar_cita_hora_confirmada.png)

**Interfaces implementadas**

![Interfaz del sistema](docs/images/hero.png)
![Interfaz del sistema](docs/images/login.png)
![Interfaz del sistema](docs/images/footer.png)

**Pruebas de API**

![Pruebas de API en Postman](docs/images/postman_test.png)

*Nota: las rutas anteriores son ejemplos. Deben reemplazarse por las ubicaciones reales de las imágenes cuando se incorporen al repositorio.*

## 📊 Estado del proyecto

![Desarrollo](https://img.shields.io/badge/Proyecto-En%20desarrollo-1677C8?style=flat-square)

El proyecto se desarrolla como parte de la etapa productiva del programa Tecnólogo en Análisis y Desarrollo de Software del SENA.

El alcance actual corresponde a los tres módulos definidos para el producto mínimo viable:

- Gestión de pacientes.
- Gestión de citas.
- Tratamientos e historias clínicas.

La documentación y las evidencias se actualizan conforme avanza la implementación.

## 👩‍💻 Autoría

Proyecto desarrollado como parte del programa:

**Tecnólogo en Análisis y Desarrollo de Software – SENA**

📍 La Ceja, Antioquia, Colombia.

### 🔗 Repositorio

[![GitHub](https://img.shields.io/badge/GitHub-OdontoAsociados--Online-181717?style=for-the-badge&logo=github)](https://github.com/Natsumychan/odontoasociados-online)

---

<p align="center">
  🦷 **OdontoAsociados Online**
  *Tu consultorio, en buenas manos.*
</p>
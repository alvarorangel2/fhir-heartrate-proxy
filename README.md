# fhir-heartrate-proxy

<div align="center">

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-00758F?style=for-the-badge&logo=mysql&logoColor=white)
![FHIR](https://img.shields.io/badge/FHIR-R5-E05D44?style=for-the-badge&logo=data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI+PHBhdGggZmlsbD0id2hpdGUiIGQ9Ik0xMiAyQzYuNDggMiAyIDYuNDggMiAxMnM0LjQ4IDEwIDEwIDEwIDEwLTQuNDggMTAtMTBTMTcuNTIgMiAxMiAyem0tMiAxNWwtNS01IDEuNDEtMS40MUwxMCAxNC4xN2w3LjU5LTcuNTlMMTkgOGwtOSA5eiIvPjwvc3ZnPg==&logoColor=white)
![HAPI FHIR](https://img.shields.io/badge/HAPI_FHIR-7.0.2-4A90D9?style=for-the-badge)
![Estado](https://img.shields.io/badge/Estado-TFG_2024-green?style=for-the-badge)

**Aplicación para la integración de un sensor de frecuencia cardíaca en un entorno sanitario estandarizado**

*Trabajo Fin de Grado — Grado en Ingeniería de Tecnologías de Telecomunicación (rama Telemática)*

Universidad de Sevilla · Escuela Técnica Superior de Ingeniería · Dpto. Ingeniería Telemática · 2024

</div>

---

## 📋 Tabla de contenidos

1. [Descripción](#-descripción)
2. [Arquitectura del sistema](#-arquitectura-del-sistema)
3. [Modos de operación](#-modos-de-operación)
4. [Recursos FHIR utilizados](#-recursos-fhir-utilizados)
5. [Estructura del código](#-estructura-del-código)
6. [Requisitos previos](#-requisitos-previos)
7. [Instalación](#-instalación)
8. [Configuración de la base de datos](#-configuración-de-la-base-de-datos)
9. [Uso](#-uso)
10. [Formato del archivo de entrada](#-formato-del-archivo-de-entrada)
11. [Ejemplos](#-ejemplos)
12. [Líneas futuras](#-líneas-futuras)
13. [Contexto académico](#-contexto-académico)

---

## 📖 Descripción

**fhir-heartrate-proxy** es un sistema proxy desarrollado en Java que actúa como intermediario entre un sensor de frecuencia cardíaca y un servidor FHIR R5. Su objetivo es transformar y transmitir mediciones cardíacas a un entorno sanitario interoperable y estandarizado, siguiendo la especificación **HL7 FHIR R5**.

El proxy lee datos de medición desde un fichero de texto estructurado (que simula la salida de un sensor real), los persiste en una base de datos **MySQL** para trazabilidad local, y los envía al servidor **HAPI FHIR** público en el formato de recursos estándar `Patient`, `Device` y `Observation`, utilizando terminología **LOINC**.

---

## 🏗️ Arquitectura del sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                        FUENTE DE DATOS                          │
│                                                                 │
│   ┌──────────────────────────────────────────┐                  │
│   │  Sensor de frecuencia cardíaca (simulado) │                  │
│   │           Fichero .txt en D:/             │                  │
│   └────────────────────┬─────────────────────┘                  │
└────────────────────────│────────────────────────────────────────┘
                         │ Lee y parsea
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                     PROXY JAVA (Este proyecto)                   │
│                                                                 │
│   ┌───────────────┐    ┌────────────────┐    ┌───────────────┐  │
│   │   Main.java   │───▶│ DatosPaciente  │───▶│  Database.java│  │
│   │  (Menú CLI)   │    │  .java         │    │  (Persistencia│  │
│   │               │    │  (Parsing CSV) │    │   MySQL)      │  │
│   └───────┬───────┘    └────────────────┘    └───────────────┘  │
│           │                                                     │
│           │ sendData()                                          │
│           ▼                                                     │
│   ┌───────────────┐                                             │
│   │   Fhir.java   │                                             │
│   │  (Mapeo FHIR  │                                             │
│   │  + Envío REST)│                                             │
│   └───────┬───────┘                                             │
└───────────│─────────────────────────────────────────────────────┘
            │
            │  ┌──────────────────────────────┐
            ├─▶│   MySQL (localhost:3306)      │
            │  │   Base de datos: mydatabase   │
            │  └──────────────────────────────┘
            │
            │  ┌──────────────────────────────┐
            └─▶│   HAPI FHIR Server (R5)      │
               │   https://hapi.fhir.org/     │
               │   Recursos: Patient, Device, │
               │             Observation      │
               └──────────────────────────────┘
```

### Flujo de datos

```
Fichero .txt  →  DatosPaciente (parsing)  →  Database (MySQL)
                                          →  Fhir.java → HAPI FHIR Server
                                                ├── Search/Create Patient
                                                ├── Search/Create Device
                                                └── Create Observation(s)
```

---

## ⚙️ Modos de operación

El sistema soporta dos modos de recepción de datos, detectados automáticamente por el número de campos en cada línea del fichero de entrada:

### Modo I — Frecuencia Instantánea (pulso a pulso)

Recibe **múltiples valores de frecuencia** medidos pulso a pulso durante la sesión. Cada valor se envía como un componente (`ObservationComponent`) independiente dentro de una única `Observation` FHIR.

- **Campos en el fichero**: 6 (ver [Formato del archivo de entrada](#-formato-del-archivo-de-entrada))
- **Identificador interno**: `modo = "I"`
- **Nota FHIR**: *"La medición fue realizada pulso a pulso"*

### Modo M — Frecuencia Media

Recibe un **único valor promedio** de frecuencia cardíaca junto con la duración total de la medición en segundos.

- **Campos en el fichero**: 7 (ver [Formato del archivo de entrada](#-formato-del-archivo-de-entrada))
- **Identificador interno**: `modo = "M"`
- **Nota FHIR**: *"La duración de la medición fue de X segundos"*

---

## 🏥 Recursos FHIR utilizados

Todos los recursos siguen la especificación **HL7 FHIR R5** y utilizan **terminología LOINC** para los códigos de observación.

| Recurso FHIR | Descripción | Comportamiento |
|---|---|---|
| `Device` | Representa el sensor de FC | Búsqueda por `identifier`; se crea si no existe |
| `Patient` | Representa al paciente | Búsqueda por `identifier`; se crea si no existe |
| `Observation` (peso) | Peso corporal del paciente | Solo se crea al registrar un paciente nuevo |
| `Observation` (estatura) | Estatura del paciente | Solo se crea al registrar un paciente nuevo |
| `Observation` (frec. cardíaca) | Medición de FC | Se crea en cada medición |

### Códigos LOINC

| Código | Descripción | Unidad |
|---|---|---|
| `29463-7` | Body Weight (Peso) | `kg` |
| `8302-2` | Body Height (Estatura) | `cm` |
| `8867-4` | Heart Rate (Frecuencia Cardíaca) | `beats/min` |

---

## 🗂️ Estructura del código

```
AppProject/
├── src/
│   └── main/
│       ├── java/
│       │   └── main/
│       │       ├── Main.java           # Punto de entrada: menú CLI + orquestación
│       │       ├── DatosPaciente.java  # Modelo de datos + parsing del fichero .txt
│       │       ├── Database.java       # Conexión MySQL + persistencia
│       │       └── Fhir.java           # Mapeo a recursos FHIR + envío al servidor
│       └── resources/
│           └── logback.xml             # Configuración de logging (SLF4J)
├── target/
│   └── AppProject-0.0.1-SNAPSHOT.jar  # JAR compilado
├── pom.xml                             # Dependencias Maven
└── README.md
```

### Descripción de las clases

#### `Main.java`
Clase principal con un bucle de menú interactivo por consola. Solicita el nombre del fichero de entrada (sin ruta ni extensión), invoca `DatosPaciente.obtener()` para parsear todas las mediciones, y las procesa secuencialmente con un intervalo de **20 segundos** entre cada una para evitar colisiones temporales en el servidor FHIR.

#### `DatosPaciente.java`
Modelo POJO que encapsula los datos de una medición. El método estático `obtener(String archivo)` lee el fichero `D:/[archivo].txt` línea a línea, detecta el modo por el número de campos (6 → Instantánea, 7 → Media) y devuelve una lista de objetos `DatosPaciente`. Espera **1 segundo** entre líneas para evitar fechas duplicadas.

#### `Database.java`
Gestiona la persistencia local en MySQL. Comprueba si el paciente ya existe antes de insertarlo (idempotente). Usa sentencias preparadas (`PreparedStatement`) para insertar en las tablas `pacientes` y `frecuencia`, con ramas de lógica separadas según el modo de medición.

#### `Fhir.java`
Núcleo de integración FHIR. Crea un `FhirContext` R5 y un cliente REST genérico apuntando a `https://hapi.fhir.org/baseR5`. Para cada medición: busca el `Device` y el `Patient` por su `identifier`; los crea si no existen (con observaciones de peso y estatura para pacientes nuevos); y siempre crea una nueva `Observation` de frecuencia cardíaca con la fecha, referencia al paciente y al dispositivo.

---

## 📦 Requisitos previos

- **Java JDK 11+**
- **Apache Maven 3.6+**
- **MySQL Server 8.0+** (o MySQL Workbench 8.0 CE)
- **Eclipse IDE** (recomendado) o cualquier IDE con soporte Maven
- Conexión a Internet (para comunicarse con `hapi.fhir.org`)

---

## 🚀 Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/fhir-heartrate-proxy.git
cd fhir-heartrate-proxy
```

### 2. Instalar dependencias Maven

```bash
mvn install
```

Maven descargará automáticamente:

| Dependencia | Versión |
|---|---|
| `hapi-fhir-base` | 7.0.2 |
| `hapi-fhir-client` | 7.0.2 |
| `hapi-fhir-structures-r5` | 7.0.2 |
| `slf4j-api` + `slf4j-simple` | 2.0.13 |
| `woodstox-core` | 6.6.1 |
| `stax2-api` | 4.2.2 |
| `mysql-connector-j` | 8.3.0 |

### 3. Compilar el proyecto

```bash
mvn package
```

Genera el JAR en `target/AppProject-0.0.1-SNAPSHOT.jar`.

---

## 🗄️ Configuración de la base de datos

### 1. Crear la base de datos

```sql
CREATE DATABASE mydatabase;
USE mydatabase;
```

### 2. Crear las tablas

#### Tabla `pacientes`

Almacena los datos demográficos y físicos de cada paciente (se inserta una única vez).

```sql
CREATE TABLE pacientes (
    idPaciente      VARCHAR(50)  NOT NULL PRIMARY KEY,
    idDispositivo   VARCHAR(50)  NOT NULL,
    peso_kg         INT          NOT NULL,
    altura_cm       INT          NOT NULL,
    fecha_nacimiento VARCHAR(20) NOT NULL
);
```

#### Tabla `frecuencia`

Almacena cada medición de frecuencia cardíaca. Los campos `frec_media` y `tiempo_medicion` solo se rellenan en modo M; `frec_instantanea` solo en modo I.

```sql
CREATE TABLE frecuencia (
    id               INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    idPaciente       VARCHAR(50)  NOT NULL,
    fecha            VARCHAR(30)  NOT NULL,
    frec_media       INT,
    tiempo_medicion  INT,
    frec_instantanea VARCHAR(500),
    modo             VARCHAR(1)   NOT NULL,
    FOREIGN KEY (idPaciente) REFERENCES pacientes(idPaciente)
);
```

### 3. Configurar las credenciales de conexión

> ⚠️ **Importante:** Las credenciales de conexión están definidas en `Database.java` (líneas 16–18). Edítalas antes de ejecutar:

```java
String url      = "jdbc:mysql://localhost:3306/mydatabase";
String user     = "tu_usuario";
String password = "tu_contraseña";
```

---

## ▶️ Uso

### Ejecutar desde Eclipse

1. Abre el proyecto como **Maven Project** en Eclipse
2. Ejecuta `Main.java` como **Java Application**

### Ejecutar desde línea de comandos

```bash
java -jar target/AppProject-0.0.1-SNAPSHOT.jar
```

### Menú de la aplicación

```
======================================
|          MENÚ PRINCIPAL            |
======================================
| 1. Realizar simulación             |
| 2. Salir                           |
======================================
Seleccione una opción: 1

Introduzca las medidas que desee leer: mediciones_prueba
```

> El sistema buscará el fichero en `D:/mediciones_prueba.txt`.
> Tras procesar cada medición, esperará **20 segundos** antes de pasar a la siguiente.

### Salida esperada por medición

```
Procesando datos de la medición numero 1
Persistiendo datos...
Los datos del nuevo paciente han sido correctamente guardados en la base de datos
Los datos de la nueva medicion de frecuencia cardiaca han sido correctamente guardados en la base de datos
Enviando datos al servidor FHIR...
Dispositivo existente en la base de datos del servidor FHIR
El ID asociado es: Device/12345
No se ha encontrado ningun paciente que coincida con los datos obtenidos
Se va a proceder a la creacion de uno nuevo
Recurso Paciente creado con ID: https://hapi.fhir.org/baseR5/Patient/67890/_history/1
Observacion de peso creada con ID: https://hapi.fhir.org/baseR5/Observation/...
Observacion de estatura creada con ID: https://hapi.fhir.org/baseR5/Observation/...
Observacion de frecuencia cardiaca creada con ID: https://hapi.fhir.org/baseR5/Observation/...
```

---

## 📄 Formato del archivo de entrada

El fichero debe estar en **`D:/[nombre].txt`**, con una medición por línea, en formato CSV (campos separados por comas).

### Modo I — Frecuencia Instantánea (6 campos)

```
idDispositivo, idPaciente, peso_kg, altura_cm, fecha_nacimiento, valores_frecuencia
```

| Campo | Tipo | Descripción |
|---|---|---|
| `idDispositivo` | String | Identificador del sensor |
| `idPaciente` | String | Identificador del paciente |
| `peso_kg` | Integer | Peso en kilogramos |
| `altura_cm` | Integer | Estatura en centímetros |
| `fecha_nacimiento` | String `yyyy-MM-dd` | Fecha de nacimiento |
| `valores_frecuencia` | String | Valores en bpm separados por **espacio** |

### Modo M — Frecuencia Media (7 campos)

```
idDispositivo, idPaciente, peso_kg, altura_cm, fecha_nacimiento, frec_media, tiempo_segundos
```

| Campo | Tipo | Descripción |
|---|---|---|
| `idDispositivo` | String | Identificador del sensor |
| `idPaciente` | String | Identificador del paciente |
| `peso_kg` | Integer | Peso en kilogramos |
| `altura_cm` | Integer | Estatura en centímetros |
| `fecha_nacimiento` | String `yyyy-MM-dd` | Fecha de nacimiento |
| `frec_media` | Integer | Frecuencia media en bpm |
| `tiempo_segundos` | Integer | Duración de la medición en segundos |

> 💡 Un mismo fichero puede mezclar líneas de ambos modos. El proxy detecta el modo automáticamente por el número de campos.

---

## 💡 Ejemplos

### Fichero de ejemplo mixto — `D:/mediciones_prueba.txt`

```
DISP-001, PAC-001, 75, 175, 1990-05-15, 68 72 71 75 70 73 74
DISP-001, PAC-002, 82, 180, 1985-11-22, 71, 120
DISP-002, PAC-001, 75, 175, 1990-05-15, 68 69 72 70 71
DISP-002, PAC-003, 60, 163, 1998-03-08, 65, 60
```

- **Líneas 1 y 3**: Modo I — paciente `PAC-001`, 7 y 5 valores instantáneos respectivamente
- **Líneas 2 y 4**: Modo M — pacientes `PAC-002` y `PAC-003`, frecuencia media con duración

### Observación FHIR generada (Modo I)

```json
{
  "resourceType": "Observation",
  "status": "final",
  "code": {
    "coding": [{
      "system": "http://loinc.org",
      "code": "8867-4",
      "display": "Heart Rate"
    }]
  },
  "note": [{ "text": "La medición fue realizada pulso a pulso" }],
  "component": [
    { "valueQuantity": { "value": 68, "unit": "beats/min" } },
    { "valueQuantity": { "value": 72, "unit": "beats/min" } },
    { "valueQuantity": { "value": 71, "unit": "beats/min" } }
  ],
  "subject": { "reference": "Patient/67890" },
  "device": { "reference": "Device/12345" }
}
```

### Observación FHIR generada (Modo M)

```json
{
  "resourceType": "Observation",
  "status": "final",
  "code": {
    "coding": [{
      "system": "http://loinc.org",
      "code": "8867-4",
      "display": "Heart Rate"
    }]
  },
  "valueQuantity": { "value": 71, "unit": "beats/min" },
  "note": [{ "text": "La duración de la medición fue de 120 segundos" }],
  "subject": { "reference": "Patient/99999" },
  "device": { "reference": "Device/12345" }
}
```

---

## 🔭 Líneas futuras

- [ ] **Parametrizar la configuración**: mover URL de BD, credenciales y URL del servidor FHIR a un fichero `config.properties` o variables de entorno, eliminando los valores hardcodeados
- [ ] **Integración con sensor real**: reemplazar la lectura de fichero por una conexión Bluetooth/BLE o serie al sensor hardware
- [ ] **Soporte para más recursos FHIR**: añadir `Practitioner`, `Encounter` o `DiagnosticReport` para contextos clínicos más completos
- [ ] **Interfaz gráfica**: desarrollar una GUI básica que reemplace el menú de consola
- [ ] **Validación FHIR**: integrar el validador de HAPI para verificar los recursos antes de enviarlos
- [ ] **Tests unitarios**: añadir cobertura de pruebas con JUnit para las clases `DatosPaciente` y `Fhir`
- [ ] **Docker Compose**: contenedorizar la aplicación junto con MySQL para facilitar el despliegue
- [ ] **Servidor FHIR local**: configurar una instancia HAPI FHIR local en lugar de depender del servidor público

---

## 🎓 Contexto académico

Este proyecto ha sido desarrollado como **Trabajo Fin de Grado** del **Grado en Ingeniería de Tecnologías de Telecomunicación (rama Telemática)** en la **Universidad de Sevilla**.

| | |
|---|---|
| **Centro** | Escuela Técnica Superior de Ingeniería (ETSI) |
| **Departamento** | Ingeniería Telemática |
| **Titulación** | Grado en Ingeniería de Tecnologías de Telecomunicación — Telemática |
| **Año** | 2024 |

El trabajo aborda la problemática de la interoperabilidad en entornos sanitarios digitales, proponiendo una solución basada en el estándar HL7 FHIR R5 para la integración de dispositivos médicos wearables en sistemas de información hospitalaria (HIS).

---

<div align="center">

Desarrollado con ☕ y Java · Universidad de Sevilla · 2024

</div>

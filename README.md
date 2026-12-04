# Users Management — Spring Boot, Arquitectura Hexagonal y DDD

Aplicación de gestión de usuarios construida con Java 17 y Spring Boot. La API REST es el punto de entrada activo. El código de la antigua CLI se conserva como adaptador inactivo y no posee un contenedor de dependencias independiente.

Spring es el único *composition root*: `Main` inicia el contexto y las dependencias se resuelven mediante configuración y component scanning de Spring.

## Verificación

```bash
# macOS/Linux: ejecutar una vez si el wrapper no tiene permiso de ejecución
chmod +x ./mvnw
./mvnw clean test
./mvnw clean package
```

### Windows

Para iniciar la API localmente sin instalar MySQL, Docker ni configurar claves
externas, abre una terminal en la raíz del proyecto y ejecuta:

```cmd
run-local.cmd
```

En PowerShell, usa `.\run-local.cmd`.

El script compila y ejecuta la aplicación con una base H2 persistente en
`.environments`. Genera un secreto JWT local en cada arranque. En este modo los
correos se omiten; para enviarlos se necesita una clave API válida de Brevo. La API y
Swagger quedan disponibles en `http://localhost:8080` y
`http://localhost:8080/swagger-ui/index.html`. El administrador inicial es
`admin@example.com` / `Admin1234!`; cambia la contraseña inmediatamente.

#### Conectar MySQL o TiDB

```powershell
java --version
git --version
mysql --version
```

Clona el repositorio y prepara la configuración local:

```powershell
New-Item -ItemType Directory -Force C:\dev | Out-Null
Set-Location C:\dev
git clone https://github.com/DeividPatino/SistemasDistribuidos3erCorte.git
Set-Location .\SistemasDistribuidos3erCorte
New-Item -ItemType Directory -Force .environments
Copy-Item .\application-secrets.properties.example `
  .\.environments\application-secrets.properties
notepad .\.environments\application-secrets.properties
```

Usa una ruta local simple como `C:\dev` en lugar de una carpeta sincronizada por
OneDrive o una ruta con espacios o caracteres acentuados.

Edita el archivo y reemplaza los valores de ejemplo. Para MySQL local usa
`db.host=localhost`, `db.port=3306`, `db.ssl-mode=DISABLED` y las credenciales de
MySQL. Para TiDB usa sus credenciales y agrega `db.ssl-mode=VERIFY_IDENTITY`.
Configura también JWT y, si vas a probar el envío de correos, la API key REST de
Brevo y un remitente verificado.

Con MySQL iniciado, crea las tablas desde PowerShell:

```powershell
Get-Content .\src\main\resources\schema.sql |
  mysql.exe -h localhost -P 3306 -u root -p
```

Ejecuta la verificación y luego inicia la API:

```powershell
.\mvnw.cmd --batch-mode clean verify
.\mvnw.cmd spring-boot:run
```

Abre `http://localhost:8080/swagger-ui/index.html`. El esquema crea el administrador
inicial `admin@example.com` con contraseña `Admin1234!`; cámbiala inmediatamente
después del primer inicio de sesión.

## Secretos para conexión MySQL/TiDB

Para el modo MySQL/TiDB, copia `application-secrets.properties.example` como
`.environments/application-secrets.properties` y reemplaza los valores de ejemplo.
Este archivo contiene la conexion local a MySQL, la semilla JWT y las credenciales de
Brevo. La carpeta `.environments` esta excluida de Git y del contexto de Docker.

El modo local H2 iniciado por `run-local.cmd` no requiere este archivo.

En produccion no se utiliza este archivo: los secretos deben configurarse mediante las
variables de entorno `DB_*`, `JWT_SECRET` y `BREVO_*` del proveedor de despliegue.

## Docker Compose local

Copiar `compose.env.example` como `.env`, reemplazar todos los valores y ejecutar:

```bash
docker compose up --build
```

Compose se detiene con un error si falta `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`,
`JWT_SECRET`, `BREVO_API_KEY` o `BREVO_FROM_ADDRESS`. El archivo `.env` esta excluido
de Git y del contexto de construccion Docker. Los puertos de MySQL y la API se publican
solo en `127.0.0.1`.

## Despliegue en Render

El archivo `render.yaml` define el servicio web, el build con Docker y el despliegue
automático de cada commit que llegue a la rama `main`.

1. Crear un Blueprint en Render y seleccionar este repositorio.
2. Completar en el panel los valores requeridos de TiDB: `DB_HOST`, `DB_PORT`,
   `DB_USERNAME` y `DB_PASSWORD`. `DB_SSL_MODE` queda configurado como
   `VERIFY_IDENTITY`; `DB_NAME` usa `crud_usuarios`.
3. Configurar `BREVO_API_KEY` y `BREVO_FROM_ADDRESS` con la clave API REST y un
   remitente verificado en Brevo. `JWT_SECRET` se genera automáticamente.
4. Ejecutar `src/main/resources/schema.sql` una vez en la instancia TiDB para crear
   el esquema y el usuario administrador inicial.
5. Desplegar el Blueprint. La API quedará disponible en el subdominio
   `onrender.com` asignado por Render y Swagger UI en `/swagger-ui/index.html`.

Después del primer despliegue, inicia sesión con el administrador inicial y cambia
su correo y contraseña de inmediato mediante `PUT /api/users/{id}`. El registro
público siempre asigna el rol `MEMBER`; solo un administrador autenticado puede
asignar otros roles al actualizar una cuenta.

## macOS Catalina (10.15)

Catalina es una versión antigua de macOS y ya no está entre las versiones admitidas
por Docker Desktop actual. En Catalina, usa MySQL instalado localmente o una base de
datos remota TiDB; el microservicio puede ejecutarse con Java y el Maven Wrapper.

1. Instala Git (si hace falta, ejecuta `xcode-select --install`), un JDK 17 para
   macOS Intel y MySQL compatible con macOS 10.15. Verifica con `java --version`,
   `git --version` y `mysql --version`.
2. Clona este repositorio y entra al directorio:

   ```bash
   git clone https://github.com/DeividPatino/SistemasDistribuidos3erCorte.git
   cd SistemasDistribuidos3erCorte
   chmod +x ./mvnw
   ```

3. Inicia MySQL y crea las tablas y el administrador inicial:

   ```bash
   mysql -h localhost -P 3306 -u root -p < src/main/resources/schema.sql
   ```

4. Copia la plantilla de secretos, edítala y reemplaza todos los marcadores:

   ```bash
   mkdir -p .environments
   cp application-secrets.properties.example .environments/application-secrets.properties
   nano .environments/application-secrets.properties
   ```

   Para MySQL local, deja `db.host=localhost`, `db.port=3306` y
   `db.ssl-mode=DISABLED`; configura el usuario y contraseña de MySQL. Para TiDB,
   usa el host, puerto `4000`, usuario y contraseña de TiDB, y
   `db.ssl-mode=VERIFY_IDENTITY`. Configura también una clave API REST de Brevo
   (`brevo.local.api-key` con prefijo `xkeysib-`), un remitente verificado
   (`brevo.local.from.address`) y un secreto JWT Base64 de al menos 32 bytes
   (`jwt.secret`, que puedes generar con `openssl rand -base64 32`).
5. Desde la raíz del proyecto, ejecuta y verifica:

   ```bash
   ./mvnw clean test
   ./mvnw spring-boot:run
   ```

   La API escucha en `http://localhost:8080`; verifica su documentación en
   `http://localhost:8080/swagger-ui/index.html`. El esquema crea el administrador
   inicial `admin@example.com` con contraseña `Admin1234!`; cámbiala inmediatamente
   después del primer inicio de sesión.

Las credenciales nunca deben guardarse en `application.properties` ni en
`render.yaml`. Para desarrollo local, usa el archivo ignorado
`.environments/application-secrets.properties`; en produccion, configura las variables
de entorno en el proveedor de despliegue.

## Notificaciones por correo

Los correos transaccionales se envian con `POST /v3/smtp/email` de Brevo. La llamada
se ejecuta fuera del hilo HTTP en el executor `notificationExecutor` y dispone de
timeouts, reintentos para errores de red/408/429/5xx con backoff exponencial, circuit
breaker e idempotencia para evitar duplicados durante los reintentos.

Variables requeridas: `BREVO_API_KEY` y `BREVO_FROM_ADDRESS`. El remitente debe estar
verificado en Brevo. Los parametros de resiliencia `BREVO_CONNECT_TIMEOUT`,
`BREVO_READ_TIMEOUT`, `BREVO_RETRY_*` y `BREVO_CIRCUIT_*` son opcionales y tienen
valores predeterminados en `application.properties`.

# Pedidos360 en AWS Academy Learner Lab

```
Navegador ──HTTPS──> API Gateway (HTTP API) ─┬─ /api/*  (JWT Entra) ──> EC2:8082 BFF ──> microservicios
                                             └─ /*      (sin JWT)  ──> EC2:80  frontend (Nginx)
EC2 (Docker Compose): BFF, catalog, orders, notifications, rabbit-admin,
                      2 RabbitMQ, 3 Kafka (KRaft), Kafka UI, frontend
RDS PostgreSQL: pedidosdb, catalogodb
```

El frontend sale por API Gateway porque el login de Microsoft exige HTTPS
(la única excepción es `localhost`). Con `http://IP-de-la-EC2` no funcionaría.

## 0. Antes de empezar
- En el curso: **Start Lab**, espera el círculo verde y abre la consola con **AWS**.
- Trabaja siempre en **us-east-1**.
- Mira el saldo del laboratorio. Apaga lo que no uses.
- En **AWS Details** descarga la llave `labsuser.pem` (key pair `vockey`).

## 1. EC2
EC2 > Launch instance:

| Campo | Valor |
| --- | --- |
| Name | `pedidos360` |
| AMI | Ubuntu Server 24.04 LTS (x86_64) |
| Instance type | `t3.large` (8 GB; con menos no alcanza) |
| Key pair | `vockey` |
| Storage | 30 GB gp3 |

Security group nuevo `pedidos360-ec2`, reglas de entrada:

| Puerto | Origen | Uso |
| --- | --- | --- |
| 22 | My IP | SSH |
| 80 | 0.0.0.0/0 | Frontend (lo llama API Gateway) |
| 8082 | 0.0.0.0/0 | BFF (lo llama API Gateway; exige JWT) |
| 15672, 15673 | My IP | Consolas RabbitMQ |
| 8090 | My IP | Kafka UI (no tiene login) |

No abras 5432, 5672, 8080, 8081, 8083, 8084 ni los de Kafka.

Después: **Elastic IPs > Allocate > Associate** a la instancia. Así la IP no cambia
al reiniciar el laboratorio. Anótala como `IP`.

## 2. Base de datos (RDS)
RDS > Create database > **Standard create** > PostgreSQL:
- Template: Free tier o Dev/Test, **Single-AZ**.
- Identifier `pedidos360-db`, usuario `postgres`, contraseña propia (solo letras y números evita problemas).
- Clase `db.t3.micro`, 20 GB gp3, sin autoscaling de almacenamiento.
- Misma VPC que la EC2, **Public access: No**.
- Security group nuevo `pedidos360-rds`. Luego edítalo: entrada PostgreSQL 5432 con origen = `pedidos360-ec2`.
- Monitoring: desactiva **Enhanced monitoring** (el laboratorio no lo permite).

Copia el **Endpoint** cuando quede Available.

Plan B si RDS falla: deja `APP_DB_HOST=postgres` y se usa el contenedor. Funciona,
pero la pauta pide base de datos cloud y RDS lo demuestra mejor.

## 3. Subir el proyecto y desplegar
Desde tu PC (PowerShell, en la carpeta donde está el ZIP y la llave):

```powershell
scp -i labsuser.pem Ped360-v3-main.zip ubuntu@IP:~
ssh -i labsuser.pem ubuntu@IP
```

Si Windows rechaza la llave por permisos:
`icacls labsuser.pem /inheritance:r /grant:r "$($env:USERNAME):(R)"`

En la EC2:

```bash
sudo apt-get update && sudo apt-get install -y unzip
unzip Ped360-v3-main.zip && cd Ped360-v3-main
sudo bash scripts/aws/preparar-ec2.sh
exit            # y vuelve a entrar con ssh
cd Ped360-v3-main
cp .env.example .env
nano .env
```

En `.env` cambia:

```
DB_USER=postgres
DB_PASSWORD=<la de RDS>
APP_DB_HOST=<endpoint de RDS>
RABBITMQ_PASSWORD=<una contraseña fuerte>
RABBITMQ_ERLANG_COOKIE=<texto largo aleatorio, solo letras y números>
NG_CONFIG=production
FRONTEND_PORT=80
```

```bash
bash scripts/aws/crear-bases-rds.sh
bash scripts/aws/desplegar.sh        # la primera vez tarda bastante
bash scripts/ep4/aplicar-politicas.sh
docker compose ps                    # todo debe quedar healthy / running
```

Si un servicio no levanta: `docker compose logs --tail=80 <servicio>`.

## 4. API Gateway
### Opción rápida (CloudShell)
Abre **CloudShell** en la consola, sube `scripts/aws/crear-api-gateway.sh`
(Actions > Upload file) y ejecuta `bash crear-api-gateway.sh IP`.

### Opción por consola (la que conviene saber explicar en el video)
1. API Gateway > Create API > **HTTP API** > Build. Nombre `pedidos360-api`. Stage `$default` con auto-deploy.
2. **Routes** > crea `GET`, `POST`, `PUT`, `PATCH` y `DELETE` sobre `/api/{proxy+}` (no uses `ANY`, atraparía los preflight OPTIONS).
3. **Integrations** > HTTP URI, método `ANY`, URL `http://IP:8082/api/{proxy}`. Asóciala a esas 5 rutas.
4. **Authorization** > JWT authorizer `entra-jwt`:
   - Identity source: `$request.header.Authorization`
   - Issuer: `https://login.microsoftonline.com/76d549dd-1b81-4a0d-97d5-09040b6180c4/v2.0`
   - Audience: `17ee25a4-2f2f-44f0-b467-5133a1e81e24` y `api://17ee25a4-2f2f-44f0-b467-5133a1e81e24`
   - Asígnalo a las 5 rutas `/api`.
5. Ruta `GET /` con integración `http://IP:80/`, y ruta `GET /{proxy+}` con integración `http://IP:80/{proxy}`. Ambas sin authorizer.
6. **CORS**: origin `http://localhost:4200`, headers `authorization,content-type`, methods `GET,POST,PUT,PATCH,DELETE,OPTIONS`.

Copia la **Invoke URL** (`https://xxxx.execute-api.us-east-1.amazonaws.com`).

### Paso obligatorio después (en ambas opciones)
En la EC2, en `.env`, sin `/` al final:

```
FRONTEND_ALLOWED_ORIGINS=https://xxxx.execute-api.us-east-1.amazonaws.com,http://localhost:4200
```

y ejecuta `docker compose up -d bff`. Sin esto, crear o editar da **403**.

## 5. Microsoft Entra ID
- App **SPA** (`d383250f-...`) > Authentication > plataforma *Single-page application* >
  agrega la Invoke URL como Redirect URI, sin `/` final.
- App **API** (`17ee25a4-...`): scope `access_as_user`; en Manifest,
  `requestedAccessTokenVersion` = `2`.
- App roles `Admin`, `Operador`, `Cliente` asignados a tus usuarios de prueba
  (Enterprise applications > Users and groups).

Si tienes 401 con un token recién emitido, pégalo en https://jwt.ms y compara
`iss` y `aud` con el authorizer y con `JWT_ISSUER_URI` / `JWT_AUDIENCES`.
Si `iss` empieza con `https://sts.windows.net/`, el token es v1: corrige el manifest
y vuelve a iniciar sesión. No muestres tokens completos en el video.

## 6. Comprobaciones
```bash
URL=https://xxxx.execute-api.us-east-1.amazonaws.com
curl -i $URL/api/catalog/products                                  # 401 sin token
curl -i -H "Authorization: Bearer abc" $URL/api/catalog/products   # 401 token inválido
curl -i -H "Authorization: Bearer $TOKEN" $URL/api/catalog/products # 200
```
`TOKEN`: en el navegador, F12 > Network > una petición a `/api` > header Authorization.

Endpoints del administrador de RabbitMQ (token con rol Admin), bajo `$URL/api/admin`:

| Método y ruta | Acción |
| --- | --- |
| `POST /rabbit/queues` `{"name":"demo.queue"}` | Crear cola |
| `POST /rabbit/exchanges` `{"name":"demo.exchange","type":"topic"}` | Crear exchange |
| `POST /rabbit/bindings` `{"exchangeName":"demo.exchange","queueName":"demo.queue","routingKey":"demo.*"}` | Crear binding |
| `DELETE /rabbit/queues/demo.queue`, `DELETE /rabbit/exchanges/demo.exchange` | Eliminar |

Kafka se administra desde Kafka UI (`http://IP:8090`).

Clústeres:
```bash
docker exec pedidos360-rabbitmq1 rabbitmq-diagnostics cluster_status
docker exec pedidos360-rabbitmq1 rabbitmqctl list_queues name messages consumers policy
docker exec pedidos360-kafka1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka1:9092 --describe --topic pedidos.eventos.v1
```

## 7. Demo de DLQ para el video
Para que los mensajes **queden visibles** en las DLQ, apaga su consumidor:

```bash
sed -i 's/^DLQ_CONSUMER_ENABLED=.*/DLQ_CONSUMER_ENABLED=false/' .env
docker compose up -d notifications
bash scripts/ep4/publicar-mensajes-demo.sh 3 true
```
Muestra las 3 `.dlq` en la consola RabbitMQ (`http://IP:15672`). Después vuelve a
`true`, ejecuta `docker compose up -d notifications` y muestra los logs con
`docker compose logs --tail=40 notifications`. También puedes forzar el fallo
desde el frontend, en **Eventos**.

## 8. Cada vez que vuelvas al laboratorio
1. Start Lab. Verifica que la EC2 y RDS estén encendidas (RDS puede requerir Start manual).
2. `cd Ped360-v3-main && docker compose up -d && docker compose ps`
3. Al terminar: **Stop** a la EC2 y a RDS. La Elastic IP y los discos siguen
   consumiendo un poco de crédito. No borres nada antes de que te evalúen.

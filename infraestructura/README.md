# Veranum Core - Infraestructura Cloud EP3

## Arquitectura

Sistema distribuido desarrollado con Java 17, Spring Boot,
Spring Security, JWT, MySQL, Docker y AWS.

| Microservicio | Puerto | Pruebas |
|---|---:|---:|
| Core Usuario | 8081 | 4 |
| Core Reserva | 8082 | 20 |
| Core Habitacion | 8083 | 11 |
| Core Pago | 8084 | 15 |
| Total | | 50 |

## Repositorios

- https://github.com/ViktorD30/veranum_coreusuario
- https://github.com/ViktorD30/veranum_corereserva
- https://github.com/ViktorD30/veranum_corehabitacion
- https://github.com/ViktorD30/veranum_corepago

Rama de entrega: feature/ep3-ci-cd

## Archivos de infraestructura

- stack-veranum-cloud.yaml: definicion del stack Swarm.
- gateway-default.conf: configuracion NGINX API Gateway.
- lambda_function.py: funcion serverless para reservas.

## Docker Swarm

Se implementaron dos instancias EC2 Ubuntu:
un nodo Manager y un nodo Worker.

Inicializacion en el Manager:

    sudo docker swarm init --advertise-addr IP_PRIVADA_MANAGER

Obtener comando de incorporacion del Worker:

    sudo docker swarm join-token worker

Ejecutar el comando join generado en el Worker.

Verificar el cluster:

    sudo docker node ls

Crear red overlay si no existe:

    sudo docker network create --driver overlay --attachable veranum-cloud-network

Antes del despliegue se requiere configurar MySQL,
sus bases de datos, volumen persistente, Docker Secrets,
acceso a ECR y los roles IAM correspondientes.

Validar definicion del stack:

    sudo docker stack config -c stack-veranum-cloud.yaml

Desplegar desde el Manager, con los recursos previos configurados:

    sudo docker stack deploy -c stack-veranum-cloud.yaml --with-registry-auth --resolve-image never veranum-cloud

Consultar servicios:

    sudo docker service ls

## Integracion y despliegue continuo

Cada microservicio contiene su Dockerfile, workflow GitHub
Actions y script de despliegue mediante AWS Systems Manager.

Etapas:

1. Descargar codigo fuente.
2. Compilar con Maven y ejecutar pruebas.
3. Construir imagen Docker.
4. Publicar imagen en Amazon ECR.
5. Preparar imagen en Manager y Worker.
6. Actualizar servicio mediante digest SHA256.
7. Validar disponibilidad HTTP y replicas.
8. Ejecutar rollback ante fallos de despliegue.

Core Habitacion y Core Pago incluyen aprovisionamiento
automatico de sus repositorios ECR.

## Ejecuciones exitosas

- Usuario: https://github.com/ViktorD30/veranum_coreusuario/actions/runs/46530143027
- Reserva: https://github.com/ViktorD30/veranum_corereserva/actions/runs/46534944414
- Habitacion: https://github.com/ViktorD30/veranum_corehabitacion/actions/runs/46538438512
- Pago: https://github.com/ViktorD30/veranum_corepago/actions/runs/46538612272

## API Gateway

NGINX centraliza las solicitudes en el puerto 8080.

Instalacion en el Manager desde este directorio:

    sudo docker run -d \
      --name veranum-api-gateway \
      --restart unless-stopped \
      --network veranum-cloud-network \
      -p 127.0.0.1:8080:8080 \
      -v "$PWD/gateway-default.conf:/etc/nginx/conf.d/default.conf:ro" \
      nginx:alpine

El Gateway controla rutas, presencia del encabezado Bearer
y limitacion de solicitudes.

Spring Security valida los JWT y permisos de usuario.

Se verificaron solicitudes sin autenticacion HTTP 401,
rutas inexistentes HTTP 404 y acceso autenticado HTTP 200
a los cuatro microservicios.

El acceso externo se realiza mediante tunel SSH.
Los Security Groups restringen el acceso directo al backend.

## Comunicacion asincrona

Core Reserva publica un evento RESERVA_CREADA en Amazon SQS.
AWS Lambda consume el mensaje y genera un comprobante JSON
en Amazon S3.

Configuracion:

- Region: us-east-1
- Cola: veranum-reservas-queue
- Funcion: veranum-procesar-reserva
- Runtime: Python 3.13
- Handler: lambda_function.lambda_handler
- Memoria: 128 MB
- Timeout: 15 segundos
- Bucket: veranum-comprobantes-ep3
- Variable Lambda: BUCKET_COMPROBANTES
- Batch size SQS: 1

Para desplegar la funcion, empaquetar lambda_function.py
en un ZIP, configurar el runtime y handler, asignar un rol IAM
con permisos SQS, S3 y CloudWatch, definir la variable
BUCKET_COMPROBANTES y habilitar el disparador SQS.

## Prueba funcional

Crear una reserva autenticada mediante POST /api/v1/reservas.

Se verifico la reserva 3 con HTTP 201, estado CONFIRMADA
y costo total de 90000 CLP.

El evento fue publicado en SQS y procesado por Lambda,
generando el objeto:

    comprobantes/reserva-3-creada.json

Estado de procesamiento: PROCESADO.

Consulta del comprobante:

    aws s3 cp s3://veranum-comprobantes-ep3/comprobantes/reserva-3-creada.json -

## Escalabilidad

    sudo docker service scale veranum-cloud_corehabitacion=2
    sudo docker service ps veranum-cloud_corehabitacion
    sudo docker service scale veranum-cloud_corehabitacion=1

Se verificaron 36 solicitudes HTTP 200 durante las
pruebas con una y dos replicas, distribuidas entre
Manager y Worker durante el escalamiento.

## Resultados

- 50 pruebas automatizadas locales exitosas.
- Cuatro pipelines CI/CD exitosos.
- Cuatro imagenes ECR desplegadas mediante digest.
- Cinco servicios operativos.
- Escalamiento horizontal verificado.
- Rollback nativo validado en un servicio aislado.
- Integracion Gateway, Reserva, SQS, Lambda y S3 verificada.

## Seguridad y limitaciones

No publicar contrasenas, claves SSH, JWT ni credenciales AWS.

Las credenciales temporales de AWS Academy se almacenan
en GitHub Secrets y deben renovarse cuando expiren.

La automatizacion de aprovisionamiento cubre ECR.
MySQL, SQS, Lambda y S3 requieren configuracion inicial.

El disparador Lambda fue reactivado manualmente durante
la prueba final.

El rollback no revierte modificaciones de base de datos.
MySQL utiliza almacenamiento local persistente en el Manager.
El Gateway tiene una unica instancia.
La estrategia stop-first puede producir interrupciones breves.
La prueba de concurrencia no constituye un benchmark exhaustivo.

Los identificadores AWS y referencias del stack corresponden
al entorno academico implementado y deben adaptarse al
reproducir el proyecto en otra cuenta.
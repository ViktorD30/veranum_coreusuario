# Despliegue automatizado de Core Usuario

## Objetivo

Automatizar el despliegue de Core Usuario en Docker Swarm
mediante GitHub Actions, Amazon ECR y AWS Systems Manager.

## Requisitos

- Cluster Docker Swarm operativo.
- Nodo Manager y nodo Worker.
- AWS CLI y agente AWS SSM.
- Permisos de acceso a Amazon ECR.
- Bash, curl y flock.
- Base de datos y secretos Docker previamente configurados.

## Instalacion en el Manager

Desde la raiz del repositorio en Ubuntu:

    bash -n scripts/veranum-deploy-coreusuario.sh

    sudo install -o root -g root -m 0755 \
      scripts/veranum-deploy-coreusuario.sh \
      /usr/local/sbin/veranum-deploy-coreusuario.sh

## Ejecucion

    sudo /usr/local/sbin/veranum-deploy-coreusuario.sh \
      sha256:DIGEST_DE_LA_IMAGEN

Reemplazar DIGEST_DE_LA_IMAGEN por el valor hexadecimal
de 64 caracteres obtenido desde Amazon ECR.

GitHub Actions realiza esta ejecucion mediante AWS SSM.

## Validaciones

- Identificacion del nodo Manager.
- Validacion de la cuenta AWS.
- Autenticacion temporal en Amazon ECR.
- Descarga de la imagen mediante digest.
- Actualizacion del servicio Docker Swarm.
- Verificacion de replicas y respuesta HTTP.
- Rollback ante fallos de actualizacion.
- Codigo de salida para informar el resultado al pipeline.

## Consideraciones

El despliegue utiliza una replica y la estrategia stop-first,
por lo que puede producir una interrupcion temporal.

El rollback recupera la configuracion anterior del servicio,
pero no revierte modificaciones en la base de datos.

El script no contiene credenciales AWS ni claves privadas.

El despliegue continuo fue verificado mediante GitHub Actions,
ejecucion numero 5, commit 6f8aa46.

La prueba efectiva de rollback ante un fallo esta pendiente.

La referencia de imagen del stack YAML debe sincronizarse
despues de cada despliegue exitoso.

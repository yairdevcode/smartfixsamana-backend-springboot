# Proceso de desarrollo de Smartfix Samaná

Este documento describe cómo se trabaja un cambio desde que se planea hasta que queda en producción. Se ajustó en diciembre de 2026 a partir de los resultados de la verificación del software (GA11-AA2) y de las lecciones aprendidas en [LECCIONES-APRENDIDAS.md](LECCIONES-APRENDIDAS.md).

## Metodología

El proyecto usa Scrum adaptado a un equipo de una persona: la misma persona cumple los roles de Product Owner, Scrum Master y desarrollador. Se mantienen los eventos que aportan control sobre la calidad:

| Elemento de Scrum | Cómo se aplica en Smartfix Samaná |
|---|---|
| Product Backlog | Funcionalidades pendientes y defectos del registro (DEF-xxx), ordenados por severidad e impacto en el taller |
| Sprint | Una semana |
| Sprint Planning | Se eligen los elementos del sprint y se escriben sus criterios de aceptación con salidas exactas (código HTTP, mensaje, valor) |
| Daily | Revisión corta del avance contra el registro PSP del día |
| Sprint Review | Se revisa en producción lo que se entregó, con la prueba de humo como evidencia |
| Retrospectiva | Se actualizan las lecciones aprendidas y las propuestas de mejora (PIP) |
| Incremento | Código en master que cumple la Definición de Terminado |

## Secuencia de trabajo de un cambio

### Antes del ajuste

1. Escribir el código.
2. Probar a mano cuando había tiempo.
3. Hacer merge a master.
4. GitHub Actions desplegaba en el VPS sin compilar, sin pruebas y sin respaldo de la base de datos.

### Después del ajuste

1. **Planear.** Abrir el registro PSP (`psp INICIO Planeacion`) y escribir los criterios de aceptación con salidas exactas. Una salida como «401 o 403» no se acepta (lección L01).
2. **Crear la rama.** `fix/<defecto>` para correcciones y `feat/<funcionalidad>` para lo nuevo.
3. **Reproducir y escribir la prueba primero.** Para un defecto, la prueba debe fallar antes de corregir. Ese resultado en rojo es la evidencia del «antes» (L06, L08).
4. **Corregir o implementar.**
5. **Buscar el mismo patrón en todo el proyecto** con `grep` antes de dar el cambio por terminado (L09).
6. **Verificar en local.** `./mvnw test` en el backend, `npx ng test --watch=false` en el frontend y `./scripts/pruebas-api.sh http://localhost:8080 --escritura` con el backend arriba.
7. **Subir la rama.** GitHub Actions corre las pruebas en cada push.
8. **Abrir un pull request a master.** El merge solo se hace con las pruebas en verde.
9. **Despliegue automático** al hacer merge: pruebas → respaldo de MySQL → despliegue → prueba de humo → etiqueta `prod-AAAAMMDD-HHMM`. Si la prueba de humo falla, el servidor vuelve al commit anterior.
10. **Cerrar.** Actualizar el registro de defectos, guardar la evidencia del antes y del después y cerrar el registro PSP con su postmortem por fase (L12).

## Definición de Terminado

Un elemento del backlog está terminado cuando cumple todo esto:

- [ ] Tiene criterios de aceptación con salidas exactas y todos se cumplen.
- [ ] Tiene al menos una prueba automática que lo cubre; si es un defecto, esa prueba falló antes de la corrección.
- [ ] Se buscó el mismo patrón en el resto del código.
- [ ] `./mvnw test` y `npx ng test --watch=false` pasan completas en local.
- [ ] Las pruebas de GitHub Actions están en verde en el pull request.
- [ ] El mensaje de commit sigue Conventional Commits (`fix:`, `feat:`, `test:`, `ci:`, `docs:`).
- [ ] No hay contraseñas, tokens ni claves en el código ni en las capturas de evidencia.
- [ ] La prueba de humo pasó en producción después del despliegue.
- [ ] El registro de defectos y el registro PSP están actualizados.

## Flujo de despliegue

Archivo: `.github/workflows/deploy.yml`.

| Trabajo | Cuándo corre | Qué hace |
|---|---|---|
| Pruebas automatizadas | Cada push y cada pull request | `./mvnw -B test` con H2 en memoria; guarda los reportes de Surefire |
| Respaldo y despliegue | Solo en master y solo si las pruebas pasaron | Guarda el commit anterior, respalda MySQL en `/opt/smartfix/backups` (conserva 7), actualiza y reconstruye el contenedor |
| Prueba de humo | Después del despliegue | `GET /customers/1` sin token debe dar 401 con `WWW-Authenticate`; un login inválido debe dar 401 |
| Etiqueta de versión | Si la prueba de humo pasa | Crea la etiqueta `prod-AAAAMMDD-HHMM` en el commit desplegado |
| Reversión automática | Si el despliegue o la prueba de humo fallan | Vuelve el servidor al commit anterior; la base de datos no se toca |

Si el respaldo no se puede crear o queda incompleto, el despliegue se cancela.

### Restaurar un respaldo

```bash
cd /opt/smartfix
ls -lh backups/
gunzip -c backups/smartfix_AAAAMMDD_HHMMSS.sql.gz \
  | docker compose exec -T <servicio_mysql> sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot'
```

## Protección de la rama master

En GitHub, en *Settings → Branches*, la regla de master pide que el trabajo «Pruebas automatizadas» pase antes de permitir el merge. Así ningún cambio llega a producción sin pruebas, aunque el merge se haga desde la web.

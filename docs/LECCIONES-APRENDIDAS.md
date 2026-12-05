# Lecciones aprendidas en la verificación de Smartfix Samaná

Estas lecciones salen de dos ciclos de verificación: el de la guía 9 (agosto y septiembre de 2026, 57 casos de prueba) y el de la guía 11 (diciembre de 2026, corrección de DEF-001 y DEF-002 con registro PSP). El informe completo es la evidencia GA11-220501098-AA2-EV02.

Cada lección tiene una acción. El estado se actualiza en cada retrospectiva.

## Tres ideas para recordar

1. Si la aserción acepta «401 o 403», la prueba no distingue entre un sistema correcto y uno con un defecto.
2. Un defecto se cierra con la prueba que lo encontró en verde, y después se busca el mismo patrón en el resto del código.
3. Automatizar un despliegue sin pruebas ni respaldo solo hace más rápido llevar un error a producción.

## Diseño y ejecución de pruebas

| N.º | Lección | Acción |
|---|---|---|
| L01 | Una salida esperada ambigua esconde defectos | Aserciones con códigos exactos (401, 404, 400) |
| L02 | Las pruebas deben poder repetirse en cualquier orden | Cada prueba prepara sus propios datos |
| L03 | Conocer el ambiente evita falsos fallos | En producción nginx quita el prefijo `/api`; documentar las rutas de cada ambiente |
| L04 | Un tiempo alto no siempre es un defecto | El login tarda más por BCrypt; interpretar cada valor con su contexto |
| L05 | Lo que se repite a mano consume el tiempo de pruebas | `scripts/pruebas-api.sh` obtiene el token y corre los casos |

## Corrección y verificación de defectos

| N.º | Lección | Acción |
|---|---|---|
| L06 | Confirmar el estado real antes de actuar | Reproducir el defecto antes de corregirlo |
| L07 | Una corrección no termina hasta que pasa su prueba | Cerrar un defecto solo con su prueba en verde |
| L08 | Medir antes y después demuestra la corrección | Guardar la evidencia del antes y del después |
| L09 | Revisar el código encuentra lo que la ejecución no ve | Después de cada corrección, buscar el patrón en todo el proyecto |
| L10 | Un defecto descartado también se registra | Mantener el estado «Descartado» en el registro de defectos |

## Proceso, registro y despliegue

| N.º | Lección | Acción |
|---|---|---|
| L11 | El registro solo sirve si es persistente y empieza en la planeación | Función `psp` en `~/.bashrc` y registro abierto desde la planeación |
| L12 | Un total que coincide puede esconder desviaciones | Comparar plan y real por fase en cada postmortem |
| L13 | Las herramientas también producen falsos fallos | Guardar todos los archivos antes de compilar y sacar un token nuevo después de cada reinicio |
| L14 | Automatizar el despliegue sin controles traslada el riesgo a producción | Pruebas, respaldo, prueba de humo, reversión y etiqueta en `deploy.yml` |

## Estado de las acciones (diciembre de 2026)

| N.º | Acción | Estado |
|---|---|---|
| A1 | Códigos exactos en las aserciones de Postman y JMeter | Pendiente para el siguiente ciclo de pruebas |
| A2 | Validar valores monetarios con `@PositiveOrZero` y `@Valid` (DEF-007, DEF-008, DEF-012) | Aplicada |
| A3 | Script de pruebas de la API que obtenga el token solo | Aplicada (`scripts/pruebas-api.sh`) |
| A4 | Buscar el patrón de cada defecto y corregir DEF-009 | Aplicada; la búsqueda encontró DEF-011 y DEF-012 |
| A5 | Cabecera `WWW-Authenticate` en las respuestas 401 (DEF-010) | Aplicada |
| A6 | Pruebas, respaldo y etiqueta de versión en el despliegue | Aplicada |
| A7 | Función de registro permanente desde la planeación | Aplicada en el equipo de desarrollo |
| A8 | Diferencias entre ambientes en el plan de pruebas | Pendiente para el siguiente ciclo de pruebas |
| A9 | Suite completa antes de cada merge | Automatizada en GitHub Actions |
| A10 | Evidencia del antes y del después en cada corrección | En curso, en cada corrección |

Ver también: [PROCESO-DE-DESARROLLO.md](PROCESO-DE-DESARROLLO.md).

# Pruebas del sistema

**Fecha de ejecución:** 2026-12-11

**Gateway:** `http://localhost:8090`

**Frontend:** `http://localhost:8080`

**Base de datos:** PostgreSQL 16

## Entorno probado

Se levantó la pila con Docker Compose. Los 7 contenedores (`vet-postgres`, `vet-eureka`, `vet-gateway`, `vet-ms-usuarios`, `vet-ms-clinica`, `vet-ms-inventario` y `vet-frontend`) estuvieron `healthy`. Eureka registró 5 servicios `UP`: `API-GATEWAY`, `MS-USUARIOS`, `MS-CLINICA`, `MS-INVENTARIO` y `FRONTEND-WEB`.

Las pruebas se ejecutaron el 2026-12-11 entre las 18:39 y las 18:40 (hora informada por los servicios). Se registraron **79 comprobaciones PASS y 0 FAIL**: 64 solicitudes HTTP y 15 aserciones de conteo, persistencia, stock y fallback. Los cuerpos de respuesta de la tabla son extractos fieles observados en esa ejecución; el script imprime las respuestas completas al repetirse.

## Pruebas de API vía Gateway

| ID | Servicio | Método y ruta | Caso | Esperado | Obtenido | Cuerpo observado (resumen real) | Estado |
|---|---|---|---|---:|---:|---|---|
| API-01 | Usuarios | GET `/api/usuarios/ping` | Disponibilidad | 200 | 200 | `{"servicio":"ms-usuarios","estado":"OK",...}` | PASS |
| API-02 | Clínica | GET `/api/clinica/ping` | Disponibilidad | 200 | 200 | `{"servicio":"ms-clinica","estado":"OK",...}` | PASS |
| API-03 | Inventario | GET `/api/inventario/ping` | Disponibilidad | 200 | 200 | `{"servicio":"ms-inventario","estado":"OK",...}` | PASS |
| API-04 | Clínica | GET `/api/clinica/resumen` | Totales iniciales | 200 | 200 | `{"totalMascotas":4,"totalVeterinarios":4,"totalCitas":4,"citasProgramadas":2,"totalHistorias":3}` | PASS |
| API-05 | Clínica | GET `/api/clinica/mascotas` | Listar y contar semillas | 200 | 200 | Arreglo JSON con 4 mascotas; incluye Kiwi, Luna, Max y Rocky | PASS |
| API-06 | Clínica | GET `/api/clinica/mascotas/1` | Obtener mascota existente | 200 | 200 | Objeto JSON de Max (`id:1`) | PASS |
| API-07 | Clínica | GET `/api/clinica/mascotas/999999999` | Mascota inexistente | 404 | 404 | `Mascota con id 999999999 no existe` | PASS |
| API-08 | Clínica | GET `/api/clinica/veterinarios` | Listar y contar semillas | 200 | 200 | Arreglo JSON con 4 veterinarios | PASS |
| API-09 | Clínica | GET `/api/clinica/veterinarios/1` | Obtener veterinario existente | 200 | 200 | Objeto JSON de Laura Gómez (`id:1`) | PASS |
| API-10 | Clínica | GET `/api/clinica/veterinarios/999999999` | Veterinario inexistente | 404 | 404 | `Veterinario con id 999999999 no existe` | PASS |
| API-11 | Clínica | GET `/api/clinica/citas` | Listar y contar semillas | 200 | 200 | Arreglo JSON con 4 citas; incluye Luna y Max | PASS |
| API-12 | Clínica | GET `/api/clinica/historias` | Listar y contar semillas | 200 | 200 | Arreglo JSON con 3 historias; incluye Rocky, Luna y Max | PASS |
| API-13 | Clínica | GET `/api/clinica/historias/mascota/1` | Historias de Max | 200 | 200 | Arreglo JSON con 1 historia (`Parásitos intestinales`) | PASS |
| API-14 | Inventario | GET `/api/inventario/medicamentos` | Listar y contar semillas | 200 | 200 | Arreglo JSON con 6 medicamentos | PASS |
| API-15 | Inventario | GET `/api/inventario/medicamentos/1` | Obtener medicamento existente | 200 | 200 | Objeto JSON de Carprofeno 75 mg (`id:1`) | PASS |
| API-16 | Inventario | GET `/api/inventario/medicamentos/999999999` | Medicamento inexistente | 404 | 404 | `Medicamento con id 999999999 no existe` | PASS |
| API-17 | Clínica | POST `/api/clinica/mascotas` | Crear mascota temporal | 201 | 201 | Objeto JSON creado (`id:8`, nombre QA con identificador de ejecución) | PASS |
| API-18 | Clínica | POST `/api/clinica/mascotas` | Nombre obligatorio vacío | 400 | 400 | `Datos inválidos`; detalle: `El nombre es obligatorio` | PASS |
| API-19 | Clínica | PUT `/api/clinica/mascotas/8` | Actualizar mascota temporal | 200 | 200 | Objeto JSON actualizado (`id:8`, `QA Mascota editada ...`) | PASS |
| API-20 | Clínica | POST `/api/clinica/veterinarios` | Crear veterinario temporal | 201 | 201 | Objeto JSON creado (`id:7`, correo QA temporal) | PASS |
| API-21 | Clínica | POST `/api/clinica/veterinarios` | Correo inválido | 400 | 400 | `Datos inválidos`; detalle: `El correo no tiene un formato válido` (ver nota 1) | PASS |
| API-22 | Clínica | POST `/api/clinica/veterinarios` | Correo duplicado | 409 | 409 | `Ya existe un veterinario con el correo laura.gomez@vetclinica.com` | PASS |
| API-23 | Clínica | PUT `/api/clinica/veterinarios/7` | Actualizar veterinario temporal | 200 | 200 | Objeto JSON actualizado (`id:7`, `QA Veterinario editado ...`) | PASS |
| API-24 | Clínica | POST `/api/clinica/citas` | Crear cita temporal | 201 | 201 | Objeto JSON (`id:7`, estado `PROGRAMADA`, mascotas y veterinario temporales) | PASS |
| API-25 | Clínica | GET `/api/clinica/citas/veterinario/7` | Filtrar citas por veterinario | 200 | 200 | Arreglo JSON con la cita temporal | PASS |
| API-26 | Clínica | POST `/api/clinica/citas` | Motivo vacío | 400 | 400 | `Datos inválidos`; detalle: `El motivo es obligatorio` | PASS |
| API-27 | Clínica | POST `/api/clinica/citas` | Mascota inexistente | 404 | 404 | `Mascota con id 999999999 no existe` | PASS |
| API-28 | Clínica | POST `/api/clinica/citas` | Veterinario inexistente | 404 | 404 | `Veterinario con id 999999999 no existe` | PASS |
| API-29 | Clínica | PUT `/api/clinica/citas/7` | Actualizar estado de cita | 200 | 200 | Objeto JSON actualizado con estado `CANCELADA` | PASS |
| API-30 | Clínica | DELETE `/api/clinica/mascotas/8` | Borrar mascota con cita | 409 | 409 | `No se puede eliminar la mascota ... porque tiene citas registradas` | PASS |
| API-31 | Clínica | DELETE `/api/clinica/veterinarios/7` | Borrar veterinario con cita | 409 | 409 | `No se puede eliminar al veterinario ... porque tiene citas asignadas` | PASS |
| API-32 | Inventario | POST `/api/inventario/medicamentos` | Crear medicamento temporal | 201 | 201 | Objeto JSON creado (`id:9`, stock inicial 5) | PASS |
| API-33 | Inventario | POST `/api/inventario/medicamentos` | Stock negativo | 400 | 400 | `Datos inválidos`; detalle: `El stock no puede ser negativo` | PASS |
| API-34 | Inventario | POST `/api/inventario/medicamentos` | Precio negativo | 400 | 400 | `Datos inválidos`; detalle: `El precio no puede ser negativo` | PASS |
| API-35 | Inventario | PUT `/api/inventario/medicamentos/9` | Actualizar medicamento temporal | 200 | 200 | Objeto JSON actualizado con precio 1200.00 y stock 5 | PASS |
| API-36 | Inventario | PUT `/api/inventario/medicamentos/9/descontar` | Descontar 2 unidades | 200 | 200 | Objeto JSON con stock 3 | PASS |
| API-37 | Inventario | GET `/api/inventario/medicamentos/9` | Leer stock tras descuento | 200 | 200 | Objeto JSON confirma `stock:3` | PASS |
| API-38 | Inventario | PUT `/api/inventario/medicamentos/9/descontar` | Descontar más de lo disponible | 409 | 409 | `No hay stock suficiente de 'QA Medicamento editado ...': disponible 3, solicitado 4` | PASS |
| API-39 | Clínica | POST `/api/clinica/historias` | Crear historia sin medicamento | 201 | 201 | Objeto JSON creado (`id:8`, `medicamentoId:null`, `cantidad:null`) | PASS |
| API-40 | Clínica | POST `/api/clinica/historias` | Crear historia con medicamento | 201 | 201 | Objeto JSON creado (`id:9`, `medicamentoId:9`, `cantidad:1`) | PASS |
| API-41 | Clínica | GET `/api/clinica/historias/mascota/8` | Leer historias de mascota temporal | 200 | 200 | Arreglo JSON con 2 historias temporales | PASS |
| API-42 | Clínica | POST `/api/clinica/historias` | Medicamento sin cantidad | 400 | 400 | `La cantidad es obligatoria cuando se indica un medicamento` | PASS |
| API-43 | Clínica | GET `/api/clinica/historias` | Conteo antes de errores de medicamento | 200 | 200 | Arreglo JSON con 5 historias (semillas y temporales) | PASS |
| API-44 | Clínica | POST `/api/clinica/historias` | Medicamento inexistente | 404 | 404 | `Medicamento con id 999999999 no existe` | PASS |
| API-45 | Clínica | GET `/api/clinica/historias` | Verificar que 404 no guardó historia | 200 | 200 | Arreglo JSON conserva 5 historias | PASS |
| API-46 | Clínica | POST `/api/clinica/historias` | Stock insuficiente para historia | 409 | 409 | `No hay stock suficiente ... disponible 2, solicitado 999` | PASS |
| API-47 | Clínica | GET `/api/clinica/historias` | Verificar que 409 no guardó historia | 200 | 200 | Arreglo JSON conserva 5 historias | PASS |
| API-48 | Clínica | PUT `/api/clinica/historias/8` | Actualizar historia temporal | 200 | 200 | Objeto JSON actualizado (`id:8`) | PASS |
| API-49 | Clínica | DELETE `/api/clinica/historias/9` | Eliminar historia con medicamento | 204 | 204 | Cuerpo vacío | PASS |
| API-50 | Clínica | GET `/api/clinica/historias` | Conteo antes de probar fallback | 200 | 200 | Arreglo JSON con 4 historias | PASS |
| API-51 | Clínica / Resilience4j | POST `/api/clinica/historias` | Inventario detenido; fallback | 503 | 503 | `El servicio de inventario no está disponible en este momento` | PASS |
| API-52 | Clínica | GET `/api/clinica/historias` | Verificar que fallback no guardó historia | 200 | 200 | Arreglo JSON conserva 4 historias | PASS |
| API-53 | Inventario | GET `/api/inventario/ping` | Recuperación tras reiniciar servicio | 200 | 200 | `{"servicio":"ms-inventario","estado":"OK",...}` | PASS |
| API-54 | Clínica | DELETE `/api/clinica/citas/7` | Limpiar cita temporal | 204 | 204 | Cuerpo vacío | PASS |
| API-55 | Clínica | DELETE `/api/clinica/mascotas/8` | Mascota aún tiene historia | 409 | 409 | `No se puede eliminar la mascota ... porque tiene registros de historia clínica` | PASS |
| API-56 | Clínica | DELETE `/api/clinica/historias/8` | Limpiar historia temporal | 204 | 204 | Cuerpo vacío | PASS |
| API-57 | Clínica | DELETE `/api/clinica/mascotas/8` | Limpiar mascota temporal | 204 | 204 | Cuerpo vacío | PASS |
| API-58 | Clínica | DELETE `/api/clinica/veterinarios/7` | Limpiar veterinario temporal | 204 | 204 | Cuerpo vacío | PASS |
| API-59 | Inventario | DELETE `/api/inventario/medicamentos/9` | Limpiar medicamento temporal | 204 | 204 | Cuerpo vacío | PASS |
| API-60 | Clínica | GET `/api/clinica/mascotas` | Conteo final | 200 | 200 | Arreglo JSON con las 4 mascotas semilla | PASS |
| API-61 | Clínica | GET `/api/clinica/veterinarios` | Conteo final | 200 | 200 | Arreglo JSON con los 4 veterinarios semilla | PASS |
| API-62 | Clínica | GET `/api/clinica/citas` | Conteo final | 200 | 200 | Arreglo JSON con las 4 citas semilla | PASS |
| API-63 | Clínica | GET `/api/clinica/historias` | Conteo final | 200 | 200 | Arreglo JSON con las 3 historias semilla | PASS |
| API-64 | Inventario | GET `/api/inventario/medicamentos` | Conteo final | 200 | 200 | Arreglo JSON con los 6 medicamentos semilla | PASS |

**Nota 1 (corrección del 2026-12-14).** En la ejecución original, API-21 devolvió 400 por un motivo distinto
al que se quería probar: el nombre del JSON tenía una tilde (`QA Inválido`) y la petición llegó mal codificada,
así que la API respondió "JSON no válido" en lugar de validar el correo. El script ahora envía `QA Invalido`
y la respuesta observada es la validación del correo, que es el caso que se quería comprobar.

### Aserciones adicionales

Además de los 64 códigos HTTP, el script comprobó con resultado PASS: conteos iniciales (4 mascotas, 4 veterinarios, 4 citas, 3 historias y 6 medicamentos); descuento de stock de 5 a 3; ausencia de historias tras errores 404/409 y tras el fallback 503; mensaje del fallback; y los cinco conteos finales. Total de la ejecución: **79 PASS, 0 FAIL**.

## Pruebas de frontend (11 de diciembre)

| Pantalla | Flujo probado | Resultado observado | Estado |
|---|---|---|---|
| `/` | Inicio, resumen y próximas citas | Mostró 4 mascotas, 4 veterinarios, 2 de 4 citas programadas, 3 historias y próximas citas de Max y Luna | PASS |
| `/mascotas` | Listar, crear, editar y eliminar | Se mostró el listado inicial de 4; se creó `PruebaQA2026`, se editó a `QA Temporal Editado` y se eliminó. La vista volvió a 4 mascotas y mostró mensajes de éxito | PARCIAL: CRUD verificado; no se envió desde la UI un caso de error 400/409 |
| `/veterinarios` y `/veterinarios/nuevo` | Listado y formulario | Se mostraron 4 profesionales y el formulario con nombre, especialidad, teléfono y correo | PARCIAL: no se enviaron altas, ediciones ni eliminaciones desde esta pantalla |
| `/citas` | Listado y filtro por veterinario | Se mostraron 4 citas; al filtrar por Paula Martínez quedó 1 cita (Luna) | PARCIAL: no se enviaron altas, ediciones ni eliminaciones desde esta pantalla |
| `/historias` | Listado, filtro por mascota y medicamentos | Se mostraron 3 historias con nombres reales (`Carprofeno 75 mg × 1`, `Oclacitinib 5.4 mg × 1`, `Fenbendazol 500 mg × 1`); el filtro Rocky dejó 1 resultado | PASS |
| `/historias/nueva` | Select de mascota y medicamento | El formulario cargó 4 mascotas y 6 medicamentos con stock visible: 80, 120, 100, 30, 60 y 40 unidades | PARCIAL: formulario verificado; el alta y la alerta de stock insuficiente se validaron vía API, no enviando el formulario web |
| `/medicamentos` y `/medicamentos/nueva` | Listado y formulario | Se mostraron los 6 medicamentos semilla y los campos del formulario de alta | PARCIAL: no se enviaron altas, eliminaciones ni validaciones negativas desde esta pantalla |
| `/login` | Estado de autenticación | La pantalla indica “En construcción” y que usará usuarios de `ms-usuarios` | PENDIENTE del merge/implementación de `ms-usuarios` |

## Estado de usuarios antes de la integración (11 de diciembre)

`GET /api/usuarios/ping` respondió 200, pero los flujos funcionales del módulo siguen pendientes:

- `GET /api/usuarios` y revisión de que las respuestas no expongan contraseñas.
- Login correcto para los roles `ADMIN`, `RECEPCIONISTA` y `VETERINARIO`.
- Login con contraseña incorrecta y respuesta 401.
- Sesión, identificación de nombre/rol y cierre de sesión desde `/login`.

Estos casos estaban pendientes en la ejecución original del 11 de diciembre, antes de integrar
`ms-usuarios` y el login. La verificación posterior a la integración se registra a continuación.

## Verificación complementaria posterior a la integración (14 de diciembre de 2026)

La pila se reconstruyó desde cero. Los siete contenedores quedaron `healthy` y los cinco servicios de
aplicación aparecieron `UP` en Eureka. Las pruebas de API registraron 79 comprobaciones PASS y 0 FAIL.

| Pantalla o módulo | Flujo verificado | Resultado |
|---|---|---|
| Mascotas | CRUD de un registro temporal; intento de eliminar a Max, que tiene citas | El registro temporal se limpió; el intento protegido mostró HTTP 409 y conservó a Max. |
| Veterinarios | Crear, editar y eliminar un registro temporal; enviar correo duplicado | CRUD completado y registro temporal limpiado; el formulario mostró el conflicto de correo duplicado. |
| Citas | Enviar el motivo vacío; crear, editar estado y eliminar una cita temporal | El navegador bloqueó el campo obligatorio; el CRUD temporal terminó y la lista volvió a cuatro citas. |
| Historias clínicas | Enviar medicamento con cantidad superior al stock; registrar una historia sin medicamento | El formulario mostró el error de stock insuficiente y no persistió ese intento. La historia de prueba se eliminó por API y se conservaron las tres historias semilla. |
| Medicamentos | Enviar stock negativo; crear y eliminar un medicamento temporal | La validación del navegador bloqueó el stock negativo; el registro temporal se limpió y se conservaron los seis medicamentos semilla. |
| Usuarios y sesión | Consultar usuarios, iniciar/cerrar sesión y comprobar roles | `GET /api/usuarios` devolvió 200 sin contraseña; los tres roles iniciaron sesión con 200, la contraseña incorrecta devolvió 401 y la interfaz mostró el usuario autenticado. Maven ejecutó 17 pruebas: 0 fallidas, 0 errores y 1 omitida. |

Las pantallas de historias y medicamentos no ofrecen acciones de edición; se verificaron las operaciones
disponibles en su alcance actual: registrar historias y registrar/eliminar medicamentos.

## Limpieza y estado final

El script elimina sus registros temporales y no borra los volúmenes. También vuelve a iniciar `ms-inventario` después del caso de Circuit Breaker. La verificación final en PostgreSQL confirmó:

| Base de datos | Tabla | Filas finales |
|---|---|---:|
| `db_clinica` | `mascota` | 4 |
| `db_clinica` | `veterinario` | 4 |
| `db_clinica` | `cita` | 4 |
| `db_clinica` | `historia_clinica` | 3 |
| `db_inventario` | `medicamento` | 6 |

## Repetir las pruebas

Desde la raíz del repositorio, con Docker Compose activo:

```sh
sh docs/probar-api.sh
```

El script crea datos temporales, ejecuta las solicitudes a través del Gateway, detiene y reinicia `ms-inventario` para probar el fallback y limpia los registros que creó. No elimina volúmenes.

Puede ejecutarse justo después de `docker compose up`: antes de las pruebas espera (hasta unos 90 segundos)
a que el gateway encuentre los tres servicios en Eureka y a que `ms-clinica` pueda comunicarse con
`ms-inventario`. Sin esa espera, durante el primer minuto las peticiones responden 503 aunque los contenedores
ya estén `healthy`. Para usar otra URL del gateway: `BASE_URL=http://localhost:8090 sh docs/probar-api.sh`.

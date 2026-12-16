#!/bin/sh

# Ejecuta pruebas HTTP contra la API publicada por el gateway.
BASE_URL=${BASE_URL:-http://localhost:8090}
API="$BASE_URL/api"
PASS_COUNT=0
FAIL_COUNT=0
LAST_STATUS=
LAST_BODY=
INVENTARIO_DETENIDO=0
MASCOTA_ID=
VETERINARIO_ID=
CITA_ID=
HISTORIA_SIN_MEDICAMENTO_ID=
HISTORIA_CON_MEDICAMENTO_ID=
MEDICAMENTO_ID=

SCRIPT_DIR=$(CDPATH= cd "$(dirname "$0")" && pwd)
REPO_ROOT=$(CDPATH= cd "$SCRIPT_DIR/.." && pwd)
cd "$REPO_ROOT" || exit 1

request() {
    etiqueta=$1
    metodo=$2
    ruta=$3
    esperado=$4
    cuerpo=${5-}

    if [ -n "$cuerpo" ]; then
        resultado=$(curl -sS --connect-timeout 5 --max-time 30 \
            -w '\n%{http_code}' \
            -X "$metodo" -H "Content-Type: application/json" \
            --data "$cuerpo" "$API$ruta" 2>&1 || printf '\n000')
    else
        resultado=$(curl -sS --connect-timeout 5 --max-time 30 \
            -w '\n%{http_code}' \
            -X "$metodo" "$API$ruta" 2>&1 || printf '\n000')
    fi

    LAST_STATUS=$(printf '%s\n' "$resultado" | tail -n 1)
    LAST_BODY=$(printf '%s\n' "$resultado" | sed '$d')
    cuerpo_visible=$(printf '%s' "$LAST_BODY" | tr '\r\n' '  ')

    if [ "$LAST_STATUS" = "$esperado" ]; then
        PASS_COUNT=$((PASS_COUNT + 1))
        estado=PASS
    else
        FAIL_COUNT=$((FAIL_COUNT + 1))
        estado=FAIL
    fi

    printf '[%s] %s | %s %s | esperado=%s obtenido=%s | cuerpo=%s\n' \
        "$estado" "$etiqueta" "$metodo" "$ruta" "$esperado" "$LAST_STATUS" \
        "${cuerpo_visible:-<vacío>}"
}

assert_equal() {
    etiqueta=$1
    obtenido=$2
    esperado=$3

    if [ "$obtenido" = "$esperado" ]; then
        PASS_COUNT=$((PASS_COUNT + 1))
        printf '[PASS] %s | esperado=%s obtenido=%s\n' "$etiqueta" "$esperado" "$obtenido"
    else
        FAIL_COUNT=$((FAIL_COUNT + 1))
        printf '[FAIL] %s | esperado=%s obtenido=%s\n' "$etiqueta" "$esperado" "$obtenido"
    fi
}

json_count() {
    printf '%s' "$1" |
        awk '{ gsub(/\},\{/, "},\n{"); print }' |
        grep -c '"id":' || true
}

json_id() {
    printf '%s' "$1" |
        sed -n 's/.*"id":[[:space:]]*\([0-9][0-9]*\).*/\1/p' |
        sed -n '1p'
}

json_id_by_value() {
    json=$1
    campo=$2
    valor=$3
    printf '%s' "$json" |
        awk '{ gsub(/\},\{/, "},\n{"); print }' |
        grep -F "\"$campo\":\"$valor\"" |
        sed -n 's/.*"id":[[:space:]]*\([0-9][0-9]*\).*/\1/p' |
        sed -n '1p'
}

json_number() {
    printf '%s' "$1" |
        sed -n "s/.*\"$2\":[[:space:]]*\\([0-9][0-9]*\\).*/\\1/p" |
        sed -n '1p'
}

cleanup() {
    if [ "$INVENTARIO_DETENIDO" -eq 1 ]; then
        docker compose start ms-inventario >/dev/null 2>&1 || true
    fi
    if [ -n "$HISTORIA_CON_MEDICAMENTO_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/clinica/historias/$HISTORIA_CON_MEDICAMENTO_ID" || true
    fi
    if [ -n "$HISTORIA_SIN_MEDICAMENTO_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/clinica/historias/$HISTORIA_SIN_MEDICAMENTO_ID" || true
    fi
    if [ -n "$CITA_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/clinica/citas/$CITA_ID" || true
    fi
    if [ -n "$MASCOTA_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/clinica/mascotas/$MASCOTA_ID" || true
    fi
    if [ -n "$VETERINARIO_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/clinica/veterinarios/$VETERINARIO_ID" || true
    fi
    if [ -n "$MEDICAMENTO_ID" ]; then
        curl -sS -o /dev/null -X DELETE "$API/inventario/medicamentos/$MEDICAMENTO_ID" || true
    fi
}

trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

RUN_ID="$(date +%Y%m%d%H%M%S)-$$"
FECHA_HOY=$(date +%Y-%m-%d)
MASCOTA_JSON="{\"nombre\":\"QA Mascota $RUN_ID\",\"especie\":\"Perro\",\"raza\":\"Mestizo\",\"fechaNacimiento\":\"2020-01-15\",\"nombrePropietario\":\"Pruebas $RUN_ID\",\"telefonoPropietario\":\"3001234567\"}"
VETERINARIO_JSON="{\"nombre\":\"QA Veterinario $RUN_ID\",\"especialidad\":\"Medicina general\",\"telefono\":\"3001234568\",\"correo\":\"qa-$RUN_ID@vetclinica.com\"}"
MEDICAMENTO_JSON="{\"nombre\":\"QA Medicamento $RUN_ID\",\"descripcion\":\"Registro temporal de pruebas\",\"presentacion\":\"Frasco x 10 mL\",\"stock\":5,\"precio\":1000.00,\"fechaVencimiento\":\"2028-12-31\"}"

# Tras "docker compose up" el gateway puede responder 503 durante cerca de un minuto,
# mientras descubre los servicios en Eureka. Se espera a que los tres pings respondan 200.
printf '%s\n' '=== Espera del registro de servicios en Eureka ==='
intento=0
listos=0
while [ "$intento" -lt 45 ] && [ "$listos" -lt 3 ]; do
    listos=0
    for servicio in usuarios clinica inventario; do
        estado=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 5 "$API/$servicio/ping" 2>/dev/null)
        if [ "$estado" = 200 ]; then
            listos=$((listos + 1))
        fi
    done
    intento=$((intento + 1))
    if [ "$listos" -lt 3 ]; then
        sleep 2
    fi
done
printf 'Servicios disponibles en el gateway: %s de 3 tras %s intento(s)\n' "$listos" "$intento"

printf '%s\n' '=== Disponibilidad y datos semilla ==='
request PING_USUARIOS GET /usuarios/ping 200
request PING_CLINICA GET /clinica/ping 200
request PING_INVENTARIO GET /inventario/ping 200
request RESUMEN_CLINICA GET /clinica/resumen 200

request LISTAR_MASCOTAS GET /clinica/mascotas 200
MASCOTAS_INICIALES=$LAST_BODY
assert_equal MASCOTAS_INICIALES "$(json_count "$MASCOTAS_INICIALES")" 4
MASCOTA_SEMILLA_ID=$(json_id_by_value "$MASCOTAS_INICIALES" nombre Max)
request OBTENER_MASCOTA GET "/clinica/mascotas/$MASCOTA_SEMILLA_ID" 200
request MASCOTA_INEXISTENTE GET /clinica/mascotas/999999999 404

request LISTAR_VETERINARIOS GET /clinica/veterinarios 200
VETERINARIOS_INICIALES=$LAST_BODY
assert_equal VETERINARIOS_INICIALES "$(json_count "$VETERINARIOS_INICIALES")" 4
VETERINARIO_SEMILLA_ID=$(json_id_by_value "$VETERINARIOS_INICIALES" correo laura.gomez@vetclinica.com)
request OBTENER_VETERINARIO GET "/clinica/veterinarios/$VETERINARIO_SEMILLA_ID" 200
request VETERINARIO_INEXISTENTE GET /clinica/veterinarios/999999999 404

request LISTAR_CITAS GET /clinica/citas 200
CITAS_INICIALES=$LAST_BODY
assert_equal CITAS_INICIALES "$(json_count "$CITAS_INICIALES")" 4
request LISTAR_HISTORIAS GET /clinica/historias 200
HISTORIAS_INICIALES=$LAST_BODY
assert_equal HISTORIAS_INICIALES "$(json_count "$HISTORIAS_INICIALES")" 3
request HISTORIAS_POR_MASCOTA GET "/clinica/historias/mascota/$MASCOTA_SEMILLA_ID" 200

request LISTAR_MEDICAMENTOS GET /inventario/medicamentos 200
MEDICAMENTOS_INICIALES=$LAST_BODY
assert_equal MEDICAMENTOS_INICIALES "$(json_count "$MEDICAMENTOS_INICIALES")" 6
MEDICAMENTO_SEMILLA_ID=$(json_id_by_value "$MEDICAMENTOS_INICIALES" nombre "Carprofeno 75 mg")
request OBTENER_MEDICAMENTO GET "/inventario/medicamentos/$MEDICAMENTO_SEMILLA_ID" 200
request MEDICAMENTO_INEXISTENTE GET /inventario/medicamentos/999999999 404

if [ -z "$MASCOTA_SEMILLA_ID" ] || [ -z "$VETERINARIO_SEMILLA_ID" ] || [ -z "$MEDICAMENTO_SEMILLA_ID" ]; then
    printf '%s\n' '[FAIL] No se pudieron resolver los IDs de los datos semilla; se detiene el conjunto de pruebas.'
    exit 1
fi

# Justo despues de levantar el sistema, ms-clinica puede tardar cerca de un minuto en
# descubrir a ms-inventario en Eureka y mientras tanto responde 503. Se espera a que la
# ruta clinica -> inventario funcione con un medicamento inexistente: la respuesta 404
# indica que el inventario ya responde y no guarda ninguna historia.
printf '%s\n' '=== Espera de la comunicación clínica -> inventario ==='
ESPERA_JSON="{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA espera $RUN_ID\",\"tratamiento\":\"Prueba\",\"medicamentoId\":999999999,\"cantidad\":1,\"mascotaId\":$MASCOTA_SEMILLA_ID}"
intento=0
estado_espera=000
while [ "$intento" -lt 45 ] && [ "$estado_espera" != 404 ]; do
    estado_espera=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 10 -X POST \
        -H "Content-Type: application/json" --data "$ESPERA_JSON" "$API/clinica/historias" 2>/dev/null || printf '000')
    intento=$((intento + 1))
    if [ "$estado_espera" != 404 ]; then
        sleep 2
    fi
done
printf 'Comunicación lista tras %s intento(s); último estado=%s\n' "$intento" "$estado_espera"

printf '%s\n' '=== CRUD de mascotas y veterinarios ==='
request CREAR_MASCOTA POST /clinica/mascotas 201 "$MASCOTA_JSON"
MASCOTA_ID=$(json_id "$LAST_BODY")
request MASCOTA_INVALIDA POST /clinica/mascotas 400 '{"nombre":"","especie":"Perro","raza":"Mestizo","fechaNacimiento":"2020-01-15","nombrePropietario":"QA","telefonoPropietario":"3001234567"}'
MASCOTA_ACTUALIZADA_JSON="{\"nombre\":\"QA Mascota editada $RUN_ID\",\"especie\":\"Perro\",\"raza\":\"Criollo\",\"fechaNacimiento\":\"2020-01-15\",\"nombrePropietario\":\"Pruebas $RUN_ID\",\"telefonoPropietario\":\"3001234567\"}"
request ACTUALIZAR_MASCOTA PUT "/clinica/mascotas/$MASCOTA_ID" 200 "$MASCOTA_ACTUALIZADA_JSON"

request CREAR_VETERINARIO POST /clinica/veterinarios 201 "$VETERINARIO_JSON"
VETERINARIO_ID=$(json_id "$LAST_BODY")
request VETERINARIO_CORREO_INVALIDO POST /clinica/veterinarios 400 "{\"nombre\":\"QA Invalido $RUN_ID\",\"especialidad\":\"General\",\"telefono\":\"3001234569\",\"correo\":\"correo-invalido\"}"
request VETERINARIO_CORREO_DUPLICADO POST /clinica/veterinarios 409 "{\"nombre\":\"QA Duplicado $RUN_ID\",\"especialidad\":\"General\",\"telefono\":\"3001234570\",\"correo\":\"laura.gomez@vetclinica.com\"}"
VETERINARIO_ACTUALIZADO_JSON="{\"nombre\":\"QA Veterinario editado $RUN_ID\",\"especialidad\":\"Cirugia\",\"telefono\":\"3001234568\",\"correo\":\"qa-$RUN_ID@vetclinica.com\"}"
request ACTUALIZAR_VETERINARIO PUT "/clinica/veterinarios/$VETERINARIO_ID" 200 "$VETERINARIO_ACTUALIZADO_JSON"

printf '%s\n' '=== CRUD de citas y conflictos de integridad ==='
CITA_JSON="{\"fechaHora\":\"2099-12-31T12:00:00\",\"motivo\":\"QA cita $RUN_ID\",\"estado\":\"PROGRAMADA\",\"mascotaId\":$MASCOTA_ID,\"veterinarioId\":$VETERINARIO_ID}"
request CREAR_CITA POST /clinica/citas 201 "$CITA_JSON"
CITA_ID=$(json_id "$LAST_BODY")
request CITAS_POR_VETERINARIO GET "/clinica/citas/veterinario/$VETERINARIO_ID" 200
request CITA_INVALIDA POST /clinica/citas 400 "{\"fechaHora\":\"2099-12-31T12:00:00\",\"motivo\":\"\",\"mascotaId\":$MASCOTA_ID,\"veterinarioId\":$VETERINARIO_ID}"
request CITA_MASCOTA_INEXISTENTE POST /clinica/citas 404 "{\"fechaHora\":\"2099-12-31T12:00:00\",\"motivo\":\"QA mascota inexistente\",\"mascotaId\":999999999,\"veterinarioId\":$VETERINARIO_ID}"
request CITA_VETERINARIO_INEXISTENTE POST /clinica/citas 404 "{\"fechaHora\":\"2099-12-31T12:00:00\",\"motivo\":\"QA veterinario inexistente\",\"mascotaId\":$MASCOTA_ID,\"veterinarioId\":999999999}"
CITA_ACTUALIZADA_JSON="{\"fechaHora\":\"2099-12-31T12:00:00\",\"motivo\":\"QA cita actualizada $RUN_ID\",\"estado\":\"CANCELADA\",\"mascotaId\":$MASCOTA_ID,\"veterinarioId\":$VETERINARIO_ID}"
request ACTUALIZAR_CITA PUT "/clinica/citas/$CITA_ID" 200 "$CITA_ACTUALIZADA_JSON"
request MASCOTA_CON_CITA_DELETE DELETE "/clinica/mascotas/$MASCOTA_ID" 409
request VETERINARIO_CON_CITA_DELETE DELETE "/clinica/veterinarios/$VETERINARIO_ID" 409

printf '%s\n' '=== CRUD de medicamentos y descuento de stock ==='
request CREAR_MEDICAMENTO POST /inventario/medicamentos 201 "$MEDICAMENTO_JSON"
MEDICAMENTO_ID=$(json_id "$LAST_BODY")
request MEDICAMENTO_STOCK_NEGATIVO POST /inventario/medicamentos 400 "{\"nombre\":\"QA stock negativo $RUN_ID\",\"descripcion\":\"Prueba\",\"presentacion\":\"Caja\",\"stock\":-1,\"precio\":100.00,\"fechaVencimiento\":\"2028-12-31\"}"
request MEDICAMENTO_PRECIO_NEGATIVO POST /inventario/medicamentos 400 "{\"nombre\":\"QA precio negativo $RUN_ID\",\"descripcion\":\"Prueba\",\"presentacion\":\"Caja\",\"stock\":1,\"precio\":-1.00,\"fechaVencimiento\":\"2028-12-31\"}"
MEDICAMENTO_ACTUALIZADO_JSON="{\"nombre\":\"QA Medicamento editado $RUN_ID\",\"descripcion\":\"Actualizado por la bateria\",\"presentacion\":\"Frasco x 10 mL\",\"stock\":5,\"precio\":1200.00,\"fechaVencimiento\":\"2028-12-31\"}"
request ACTUALIZAR_MEDICAMENTO PUT "/inventario/medicamentos/$MEDICAMENTO_ID" 200 "$MEDICAMENTO_ACTUALIZADO_JSON"
request DESCONTAR_STOCK PUT "/inventario/medicamentos/$MEDICAMENTO_ID/descontar" 200 '{"cantidad":2}'
request OBTENER_STOCK_ACTUAL GET "/inventario/medicamentos/$MEDICAMENTO_ID" 200
assert_equal STOCK_TRAS_DESCUENTO "$(json_number "$LAST_BODY" stock)" 3
request STOCK_INSUFICIENTE PUT "/inventario/medicamentos/$MEDICAMENTO_ID/descontar" 409 '{"cantidad":4}'

printf '%s\n' '=== Historias clínicas, OpenFeign y consistencia ==='
HISTORIA_SIN_MEDICAMENTO_JSON="{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA sin medicamento $RUN_ID\",\"tratamiento\":\"Seguimiento de prueba\",\"mascotaId\":$MASCOTA_ID}"
request CREAR_HISTORIA_SIN_MEDICAMENTO POST /clinica/historias 201 "$HISTORIA_SIN_MEDICAMENTO_JSON"
HISTORIA_SIN_MEDICAMENTO_ID=$(json_id "$LAST_BODY")
request CREAR_HISTORIA_CON_MEDICAMENTO POST /clinica/historias 201 "{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA con medicamento $RUN_ID\",\"tratamiento\":\"Descuento de prueba\",\"medicamentoId\":$MEDICAMENTO_ID,\"cantidad\":1,\"mascotaId\":$MASCOTA_ID}"
HISTORIA_CON_MEDICAMENTO_ID=$(json_id "$LAST_BODY")
request HISTORIAS_POR_MASCOTA_TEMPORAL GET "/clinica/historias/mascota/$MASCOTA_ID" 200
request HISTORIA_MEDICAMENTO_SIN_CANTIDAD POST /clinica/historias 400 "{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA sin cantidad $RUN_ID\",\"tratamiento\":\"Prueba\",\"medicamentoId\":$MEDICAMENTO_ID,\"mascotaId\":$MASCOTA_ID}"

request LISTA_ANTES_ERRORES GET /clinica/historias 200
HISTORIAS_ANTES_ERROR=$(json_count "$LAST_BODY")
request HISTORIA_MEDICAMENTO_INEXISTENTE POST /clinica/historias 404 "{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA medicamento inexistente $RUN_ID\",\"tratamiento\":\"Prueba\",\"medicamentoId\":999999999,\"cantidad\":1,\"mascotaId\":$MASCOTA_ID}"
request LISTA_TRAS_MEDICAMENTO_INEXISTENTE GET /clinica/historias 200
assert_equal HISTORIA_NO_GUARDADA_404 "$(json_count "$LAST_BODY")" "$HISTORIAS_ANTES_ERROR"
request HISTORIA_STOCK_INSUFICIENTE POST /clinica/historias 409 "{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA stock insuficiente $RUN_ID\",\"tratamiento\":\"Prueba\",\"medicamentoId\":$MEDICAMENTO_ID,\"cantidad\":999,\"mascotaId\":$MASCOTA_ID}"
request LISTA_TRAS_STOCK_INSUFICIENTE GET /clinica/historias 200
assert_equal HISTORIA_NO_GUARDADA_409 "$(json_count "$LAST_BODY")" "$HISTORIAS_ANTES_ERROR"

HISTORIA_ACTUALIZADA_JSON="{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA historia editada $RUN_ID\",\"tratamiento\":\"Actualizacion de prueba\",\"mascotaId\":$MASCOTA_ID}"
request ACTUALIZAR_HISTORIA PUT "/clinica/historias/$HISTORIA_SIN_MEDICAMENTO_ID" 200 "$HISTORIA_ACTUALIZADA_JSON"
request ELIMINAR_HISTORIA_CON_MEDICAMENTO DELETE "/clinica/historias/$HISTORIA_CON_MEDICAMENTO_ID" 204
HISTORIA_CON_MEDICAMENTO_ID=

printf '%s\n' '=== Circuit breaker de inventario ==='
request LISTA_ANTES_FALLBACK GET /clinica/historias 200
HISTORIAS_ANTES_FALLBACK=$(json_count "$LAST_BODY")
docker compose stop ms-inventario
if [ "$?" -eq 0 ]; then
    INVENTARIO_DETENIDO=1
    request CIRCUIT_BREAKER_FALLBACK POST /clinica/historias 503 "{\"fecha\":\"$FECHA_HOY\",\"diagnostico\":\"QA fallback $RUN_ID\",\"tratamiento\":\"Prueba de indisponibilidad\",\"medicamentoId\":$MEDICAMENTO_SEMILLA_ID,\"cantidad\":1,\"mascotaId\":$MASCOTA_ID}"
    if printf '%s' "$LAST_BODY" | grep -F 'no está disponible' >/dev/null; then
        PASS_COUNT=$((PASS_COUNT + 1))
        printf '%s\n' '[PASS] CIRCUIT_BREAKER_MENSAJE | mensaje de fallback observado'
    else
        FAIL_COUNT=$((FAIL_COUNT + 1))
        printf '[FAIL] CIRCUIT_BREAKER_MENSAJE | cuerpo=%s\n' "$LAST_BODY"
    fi
    request HISTORIAS_TRAS_FALLBACK GET /clinica/historias 200
    assert_equal HISTORIA_NO_GUARDADA_503 "$(json_count "$LAST_BODY")" "$HISTORIAS_ANTES_FALLBACK"
    docker compose start ms-inventario
    if [ "$?" -eq 0 ]; then
        INVENTARIO_DETENIDO=0
        intento=0
        estado_ping=000
        while [ "$intento" -lt 30 ] && [ "$estado_ping" != 200 ]; do
            estado_ping=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 5 "$API/inventario/ping" 2>/dev/null || printf '000')
            intento=$((intento + 1))
            if [ "$estado_ping" != 200 ]; then
                sleep 2
            fi
        done
        request RECUPERACION_INVENTARIO GET /inventario/ping 200
    else
        INVENTARIO_DETENIDO=1
        FAIL_COUNT=$((FAIL_COUNT + 1))
        printf '%s\n' '[FAIL] RECUPERACION_INVENTARIO | docker compose start falló'
    fi
else
    FAIL_COUNT=$((FAIL_COUNT + 1))
    printf '%s\n' '[FAIL] CIRCUIT_BREAKER | no se pudo detener ms-inventario'
fi

printf '%s\n' '=== Limpieza de registros temporales ==='
request ELIMINAR_CITA DELETE "/clinica/citas/$CITA_ID" 204
CITA_ID=
request MASCOTA_CON_HISTORIA_DELETE DELETE "/clinica/mascotas/$MASCOTA_ID" 409
request ELIMINAR_HISTORIA DELETE "/clinica/historias/$HISTORIA_SIN_MEDICAMENTO_ID" 204
HISTORIA_SIN_MEDICAMENTO_ID=
request ELIMINAR_MASCOTA DELETE "/clinica/mascotas/$MASCOTA_ID" 204
MASCOTA_ID=
request ELIMINAR_VETERINARIO DELETE "/clinica/veterinarios/$VETERINARIO_ID" 204
VETERINARIO_ID=
request ELIMINAR_MEDICAMENTO DELETE "/inventario/medicamentos/$MEDICAMENTO_ID" 204
MEDICAMENTO_ID=

printf '%s\n' '=== Conteos finales vía API ==='
request CONTEO_FINAL_MASCOTAS GET /clinica/mascotas 200
assert_equal MASCOTAS_FINALES "$(json_count "$LAST_BODY")" 4
request CONTEO_FINAL_VETERINARIOS GET /clinica/veterinarios 200
assert_equal VETERINARIOS_FINALES "$(json_count "$LAST_BODY")" 4
request CONTEO_FINAL_CITAS GET /clinica/citas 200
assert_equal CITAS_FINALES "$(json_count "$LAST_BODY")" 4
request CONTEO_FINAL_HISTORIAS GET /clinica/historias 200
assert_equal HISTORIAS_FINALES "$(json_count "$LAST_BODY")" 3
request CONTEO_FINAL_MEDICAMENTOS GET /inventario/medicamentos 200
assert_equal MEDICAMENTOS_FINALES "$(json_count "$LAST_BODY")" 6

printf 'Resumen: PASS=%s FAIL=%s\n' "$PASS_COUNT" "$FAIL_COUNT"
if [ "$FAIL_COUNT" -gt 0 ]; then
    exit 1
fi

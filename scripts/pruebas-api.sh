#!/usr/bin/env bash
# Pruebas de regresión de la API de Smartfix Samaná (PIP-001, GA11-AA3-EV01).
#
# Uso:
#   ./scripts/pruebas-api.sh                                   # backend local (http://localhost:8080)
#   ./scripts/pruebas-api.sh https://www.smartfixsamana.com/api   # producción, solo lectura
#   ./scripts/pruebas-api.sh http://localhost:8080 --escritura     # agrega pruebas de validación (solo local)
#
# Pide usuario y contraseña sin mostrarlos. También acepta las variables
# SMARTFIX_USER y SMARTFIX_PASS. El token nunca se imprime.
# Sale con código 0 si todo pasa y 1 si alguna prueba falla.

set -u

BASE="${1:-http://localhost:8080}"
BASE="${BASE%/}"
ESCRITURA=false
[ "${2:-}" = "--escritura" ] && ESCRITURA=true

if $ESCRITURA && [[ "$BASE" == *smartfixsamana.com* ]]; then
  echo "Las pruebas de escritura no se ejecutan contra producción. Usa el backend local."
  exit 2
fi

USUARIO="${SMARTFIX_USER:-}"
CLAVE="${SMARTFIX_PASS:-}"
[ -z "$USUARIO" ] && read -rp "Usuario: " USUARIO
[ -z "$CLAVE" ] && { read -rsp "Contraseña: " CLAVE; echo; }

PASA=0
FALLA=0

# verificar <descripción> <código esperado> <código obtenido>
verificar() {
  if [ "$3" = "$2" ]; then
    printf '  PASS  %-58s %s\n' "$1" "$3"
    PASA=$((PASA + 1))
  else
    printf '  FAIL  %-58s esperado %s, obtenido %s\n' "$1" "$2" "$3"
    FALLA=$((FALLA + 1))
  fi
}

# codigo <método> <ruta> [cuerpo JSON] -> imprime solo el código HTTP (usa el token)
codigo() {
  local args=(-s -o /dev/null -w '%{http_code}' -X "$1" -H "Authorization: Bearer $TOKEN")
  [ $# -ge 3 ] && args+=(-H 'Content-Type: application/json' -d "$3")
  curl "${args[@]}" "$BASE$2"
}

echo "Servidor: $BASE"
echo

# 1. Obtener el token
RESPUESTA=$(curl -s -X POST "$BASE/auth/login" -H 'Content-Type: application/json' \
  -d "$(python3 -c 'import json,sys; print(json.dumps({"username":sys.argv[1],"password":sys.argv[2]}))' "$USUARIO" "$CLAVE")")
TOKEN=$(printf '%s' "$RESPUESTA" | python3 -c 'import json,sys
try: print(json.load(sys.stdin).get("token",""))
except Exception: print("")')
unset CLAVE
if [ -z "$TOKEN" ]; then
  echo "No se pudo iniciar sesión. Revisa el usuario, la contraseña y que el backend esté arriba."
  exit 1
fi
echo "Sesión iniciada (token obtenido, no se muestra)."
echo

echo "Pruebas de solo lectura"
verificar "Login con credenciales inválidas" 401 \
  "$(curl -s -o /dev/null -w '%{http_code}' -X POST "$BASE/auth/login" -H 'Content-Type: application/json' \
     -d '{"username":"usuario-inexistente-pruebas","password":"no-valida"}')"
verificar "DEF-001  GET /customers/1 sin token" 401 \
  "$(curl -s -o /dev/null -w '%{http_code}' "$BASE/customers/1")"
CABECERA=$(curl -s -D - -o /dev/null "$BASE/customers/1" | grep -ci '^www-authenticate: bearer')
verificar "DEF-010  cabecera WWW-Authenticate en el 401" 1 "$CABECERA"
verificar "DEF-002  GET /customers/999999 con token" 404 "$(codigo GET /customers/999999)"
verificar "DEF-009  GET /repairs/999999 con token" 404 "$(codigo GET /repairs/999999)"
verificar "DEF-009  GET /phones/999999 con token" 404 "$(codigo GET /phones/999999)"
verificar "Listado de clientes con token" 200 "$(codigo GET /customers)"

if $ESCRITURA; then
  echo
  echo "Pruebas de validación (envían datos inválidos que deben rechazarse)"
  verificar "DEF-007  POST /api/parts-catalog con precios negativos" 400 \
    "$(codigo POST /api/parts-catalog '{"name":"Prueba","quantity":1,"minStock":1,"purchasePrice":-5000,"salePrice":-9000}')"
  verificar "DEF-008  POST /repairs con mano de obra negativa" 400 \
    "$(codigo POST /repairs '{"fault":"Prueba","state":"Pendiente","laborCost":-50000}')"
  verificar "DEF-008  PATCH /repairs/999999/labor-cost negativo" 400 \
    "$(codigo PATCH /repairs/999999/labor-cost '{"laborCost":-1}')"
  verificar "DEF-011  PUT /phones/999999 con marca y modelo vacíos" 400 \
    "$(codigo PUT /phones/999999 '{"brand":"","model":""}')"
  verificar "DEF-012  POST /api/external-repairs con precio negativo" 400 \
    "$(codigo POST /api/external-repairs '{"clientName":"Prueba","phoneBrand":"Samsung","solution":"Prueba","repairPrice":-20000,"status":"REPARADO","date":"2026-12-04"}')"
  verificar "DEF-012  POST /api/repairs/999999/parts precio negativo" 400 \
    "$(codigo POST /api/repairs/999999/parts '{"partCatalogId":1,"quantity":1,"priceCharged":-1000}')"
fi

echo
echo "Resultado: $PASA pasaron, $FALLA fallaron"
[ "$FALLA" -eq 0 ]

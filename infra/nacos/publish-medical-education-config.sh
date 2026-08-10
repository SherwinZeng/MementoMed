#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

NACOS_BASE_URL="${NACOS_BASE_URL:-http://127.0.0.1:8848}"
NACOS_USERNAME="${NACOS_USERNAME:-nacos}"
NACOS_PASSWORD="${NACOS_PASSWORD:-memento_nacos_123}"
NACOS_NAMESPACE="${NACOS_NAMESPACE:-public}"
NACOS_GROUP="${NACOS_GROUP:-DEFAULT_GROUP}"
NACOS_DATA_ID="${NACOS_DATA_ID:-memento-medical-education.yml}"
NACOS_CONFIG_FILE="${NACOS_CONFIG_FILE:-${SCRIPT_DIR}/configs/${NACOS_DATA_ID}}"

if [[ ! -f "${NACOS_CONFIG_FILE}" ]]; then
  echo "Nacos config file not found: ${NACOS_CONFIG_FILE}" >&2
  exit 1
fi

curl -fsS -X POST "${NACOS_BASE_URL}/nacos/v3/auth/user/admin" \
  --data-urlencode "password=${NACOS_PASSWORD}" >/dev/null || true

LOGIN_RESPONSE="$(curl -fsS -X POST "${NACOS_BASE_URL}/nacos/v3/auth/user/login" \
  --data-urlencode "username=${NACOS_USERNAME}" \
  --data-urlencode "password=${NACOS_PASSWORD}")"

ACCESS_TOKEN="$(python3 -c 'import json, sys; print(json.load(sys.stdin)["accessToken"])' <<< "${LOGIN_RESPONSE}")"

curl -fsS -X POST "${NACOS_BASE_URL}/nacos/v3/admin/cs/config" \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data-urlencode "namespaceId=${NACOS_NAMESPACE}" \
  --data-urlencode "groupName=${NACOS_GROUP}" \
  --data-urlencode "dataId=${NACOS_DATA_ID}" \
  --data-urlencode "type=yaml" \
  --data-urlencode "desc=Memento Med medical education service runtime configuration" \
  --data-urlencode "content@${NACOS_CONFIG_FILE}"

echo
echo "Published ${NACOS_GROUP}:${NACOS_DATA_ID} to ${NACOS_BASE_URL}."

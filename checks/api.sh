#!/usr/bin/env bash
set -euo pipefail
base="${API_BASE:-http://127.0.0.1:8080}/api"
auth=(-u "${DEMO_USER}:${DEMO_CLEAR_PASSWORD}")
payload='{"requestId":"33333333-3333-3333-3333-333333333333","sender":1,"recipient":2,"credits":120}'
transfer() {
  curl -fsS "${auth[@]}" -H 'Content-Type: application/json' -d "$payload" "$base/transfers"
}
if [[ "${1:-}" != "reopen" ]]; then
  test "$(curl -s -o /dev/null -w '%{http_code}' "$base/wallets")" = 401
  transfer >/dev/null
  transfer >/dev/null
  bad='{"requestId":"44444444-4444-4444-4444-444444444444","sender":1,"recipient":2,"credits":9000000}'
  test "$(curl -s "${auth[@]}" -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' -d "$bad" "$base/transfers")" = 409
fi
curl -fsS "${auth[@]}" "$base/wallets" | python3 -c 'import json,sys; data={w["id"]:w["balance"] for w in json.load(sys.stdin)}; assert data == {1:149880,2:40120,3:20000}, data'
curl -fsS "${auth[@]}" "$base/transfers" | python3 -c 'import json,sys; data=json.load(sys.stdin); assert len(data)==1 and data[0]["credits"] == 120, data'
echo "PaySphere API checks passed (${1:-initial})"

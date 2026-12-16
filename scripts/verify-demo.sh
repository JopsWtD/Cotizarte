#!/usr/bin/env bash
# Uses an isolated MySQL container and starts the API only on a free local port.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 scripts/check_schema.py
docker info >/dev/null
export DB_USERNAME=cotizarte DB_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET="$(openssl rand -hex 48)" JWT_EXPIRATION_MINUTES=120
export CORS_ALLOWED_ORIGINS=http://localhost:5173
export MYSQL_PASSWORD="$DB_PASSWORD"
container=$(docker run --rm -d -p 127.0.0.1::3306 -e MYSQL_RANDOM_ROOT_PASSWORD=yes \
    -e MYSQL_DATABASE=CotizArte -e MYSQL_USER="$DB_USERNAME" -e MYSQL_PASSWORD mysql:8.4)
cleanup() {
    if [[ -n ${api_pid:-} ]]; then kill "$api_pid" 2>/dev/null || true; fi
    docker stop "$container" >/dev/null
}
trap cleanup EXIT
port=$(docker port "$container" 3306/tcp | awk -F: 'NR==1 {print $NF}')
export DB_URL="jdbc:mysql://127.0.0.1:$port/CotizArte?allowPublicKeyRetrieval=true&useSSL=false"
mysql_demo() {
    docker exec -i "$container" sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -h127.0.0.1 -u"$MYSQL_USER" CotizArte'
}
for i in {1..90}; do
    if mysql_demo <<< 'SELECT 1' 2>/dev/null; then break; fi
    sleep 2
done
mysql_demo < database/cotizarte_bigint.sql
mvn -f backend/pom.xml clean package
jars=(backend/target/*.jar)
[[ ${#jars[@]} == 1 ]]
log=$(mktemp)
echo "Spring Boot log: $log"
java -jar "${jars[0]}" --server.address=127.0.0.1 --server.port=0 >"$log" 2>&1 &
api_pid=$!
for i in {1..90}; do
    if ! kill -0 "$api_pid" 2>/dev/null; then tail -40 "$log"; exit 1; fi
    api_port=$(sed -nE 's/.*Tomcat started on port ([0-9]+).*/\1/p' "$log" | tail -1)
    if [[ -n $api_port ]] && grep -q 'Started BackendApplication' "$log"; then
        COTIZARTE_TEST_PORT="$api_port" python3 scripts/demo_flow.py
        exit 0
    fi
    sleep 1
done
tail -40 "$log"
exit 1

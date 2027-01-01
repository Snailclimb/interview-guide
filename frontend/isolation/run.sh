#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."

pnpm --dir frontend exec tsc --noEmit --strict --target es2022 --moduleResolution bundler \
  --module esnext --skipLibCheck "$PWD"/frontend/isolation/*.ts
./gradlew :app:bootJar --no-daemon
work=$(mktemp -d)
project="interview-isolation-$(openssl rand -hex 6)"
compose=(docker compose --env-file /dev/null -p "$project" -f frontend/isolation/compose.yml)
export ISOLATION_DB_PASSWORD=$(openssl rand -hex 16)
export ISOLATION_ACCESS_KEY=$(openssl rand -hex 10)
export ISOLATION_SECRET_KEY=$(openssl rand -hex 16)
export ISOLATION_RPC_SECRET=$(openssl rand -hex 16)

cleanup() {
  "${compose[@]}" down --volumes
  rm -rf "$work"
}
trap cleanup EXIT
trap 'exit 1' INT TERM
"${compose[@]}" up -d --wait --wait-timeout 120
port() {
  local address
  address=$("${compose[@]}" port "$1" "$2")
  [[ "$address" =~ ^127\.0\.0\.1:([0-9]+)$ ]] || return 1
  echo "${BASH_REMATCH[1]}"
}

# 不经过会读取开发者 .env 的 bootRun，也不继承宿主机数据库、模型及存储配置。
postgres_port=$(port postgres 5432)
redis_port=$(port redis 6379)
storage_port=$(port rustfs 9000)
jar=$(find "$PWD/app/build/libs" -name '*.jar' ! -name '*-plain.jar')
test -f "$jar"
env -i PATH="$PATH" HOME="$HOME" CI="${CI:-}" \
  ISOLATION_WORK="$work" ISOLATION_JAR="$jar" \
  POSTGRES_HOST=127.0.0.1 REDIS_HOST=127.0.0.1 \
  POSTGRES_PORT="$postgres_port" POSTGRES_DB=isolation POSTGRES_PASSWORD="$ISOLATION_DB_PASSWORD" \
  REDIS_PORT="$redis_port" APP_STORAGE_ENDPOINT="http://127.0.0.1:$storage_port" \
  APP_STORAGE_ACCESS_KEY="$ISOLATION_ACCESS_KEY" APP_STORAGE_SECRET_KEY="$ISOLATION_SECRET_KEY" \
  APP_AUTH_ENABLED=true APP_AUTH_REGISTRATION_ENABLED=true APP_AUTH_PASSWORD="$(openssl rand -hex 16)" \
  APP_AI_CONFIG_ENCRYPTION_KEY="$(openssl rand -hex 16)" \
  pnpm --dir frontend exec playwright test --config isolation/playwright.config.ts --workers=1 "$@"

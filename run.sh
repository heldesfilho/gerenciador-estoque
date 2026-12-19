#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [ -f .env ]; then
  set -a; . ./.env; set +a
fi

JAR=$(ls lib/mysql-connector-j-*.jar 2>/dev/null | head -n 1 || true)
if [ -z "$JAR" ]; then
  echo "Driver MySQL não encontrado em lib/. Veja o README (seção 'Instalação')." >&2
  exit 1
fi

mkdir -p out
javac -encoding UTF-8 -d out -cp "$JAR" $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out:$JAR" Main

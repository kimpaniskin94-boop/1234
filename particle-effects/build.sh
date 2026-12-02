#!/usr/bin/env sh
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$SCRIPT_DIR"

if ! command -v java >/dev/null 2>&1; then
  echo "Ошибка: для сборки нужна Java 21 (JDK)." >&2
  exit 1
fi
if ! command -v mvn >/dev/null 2>&1; then
  echo "Ошибка: для сборки нужен Maven 3.9 или новее." >&2
  exit 1
fi

java -version 2>&1 | head -n 1
mvn -B clean package
JAR="$SCRIPT_DIR/target/ParticleEffects-1.0.0.jar"
if [ ! -f "$JAR" ]; then
  echo "Ошибка: Maven завершился, но JAR не найден: $JAR" >&2
  exit 1
fi

echo "Сборка готова: $JAR"
if [ "${1:-}" ]; then
  SERVER_DIR=$1
  PLUGINS_DIR="$SERVER_DIR/plugins"
  mkdir -p "$PLUGINS_DIR"
  cp "$JAR" "$PLUGINS_DIR/ParticleEffects-1.0.0.jar"
  echo "Плагин установлен в: $PLUGINS_DIR/ParticleEffects-1.0.0.jar"
  echo "Перезапустите сервер. LuckPerms должен быть установлен; EssentialsX нужен для vanish-интеграции."
fi

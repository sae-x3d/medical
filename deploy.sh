#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRAMEWORK_DIR="$SCRIPT_DIR/../@FrameWork"
FRAMEWORK_JAR="$FRAMEWORK_DIR/FrameWork.jar"
CATALINA_HOME="${CATALINA_HOME:-$HOME/tomcat/apache-tomcat-10.0.16}"
WEBAPPS_DIR="$CATALINA_HOME/webapps"
WAR_FILE="$SCRIPT_DIR/target/Medical.war"

echo "=== 1. Installation du framework local ==="
mvn -q install:install-file \
    -Dfile="$FRAMEWORK_JAR" \
    -DpomFile="$FRAMEWORK_DIR/pom.xml"

echo "=== 2. Build de l'application Medical ==="
mvn -q -DskipTests clean package -f "$SCRIPT_DIR/pom.xml"

echo "WAR produit : $WAR_FILE"

if [ -x "$CATALINA_HOME/bin/catalina.sh" ]; then
    echo "=== 3. Deploiement dans Tomcat ==="
    if "$CATALINA_HOME/bin/catalina.sh" status 2>/dev/null | grep -q "is running"; then
        "$CATALINA_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
        sleep 2
    fi

    rm -rf "$WEBAPPS_DIR/Medical" "$WEBAPPS_DIR/Medical.war"
    cp "$WAR_FILE" "$WEBAPPS_DIR/Medical.war"

    "$CATALINA_HOME/bin/catalina.sh" start >/dev/null 2>&1
    echo "Application : http://localhost:8080/Medical/"
else
    echo "Tomcat introuvable ($CATALINA_HOME). WAR pret a deployer manuellement."
fi

#!/bin/bash
# Compila en una carpeta temporal y compara la salida de pruebas/casos.txt con pruebas/esperado.txt
cd "$(dirname "$0")"
CP="lib/java_cup-runtime.jar:lib/forms_rt.jar"
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
javac -nowarn -cp "$CP" -d "$TMP" src/lenguaje/*.java 2>&1 | grep -v '^Note:'
[ "${PIPESTATUS[0]}" -eq 0 ] || exit 1
java -cp "$TMP:$CP" lenguaje.Main pruebas/casos.txt 2>&1 | diff pruebas/esperado.txt - && echo "OK: todas las pruebas pasan"

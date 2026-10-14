#!/bin/bash
# Compila y compara la salida de pruebas/casos.txt con pruebas/esperado.txt
cd "$(dirname "$0")"
CP=/usr/share/java/java_cup-runtime.jar
javac -nowarn -cp "$CP:lib/forms_rt.jar" -d out/probar src/lenguaje/*.java || exit 1
java -cp "out/probar:$CP" lenguaje.Main pruebas/casos.txt 2>&1 | diff pruebas/esperado.txt - && echo "OK: todas las pruebas pasan"

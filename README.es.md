# Simulador Alexa — Analizador léxico y sintáctico

[English](README.md)

Lenguaje de órdenes tipo Alexa hecho con JFlex (léxico) y CUP (sintáctico).

```
spec/           Lexer.flex y Parser.cup (fuente de la gramática; editar aquí)
src/lenguaje/   Lexer.java, Parser.java y sym.java generados + Main (terminal) y VentanaForm (GUI)
pruebas/        casos.txt y su salida esperada
lib/            java_cup-runtime.jar (lo usa el parser) y forms_rt.jar (lo usa el GUI Designer)
generar.sh      regenera Lexer.java, Parser.java y sym.java desde spec/
out/            lo compila IntelliJ al ejecutar; no se sube a git y se puede borrar
```

Para compilar y ejecutar basta con las librerías de `lib/`. Solo para regenerar desde `spec/` hacen falta `jflex` y `cup` (en Fedora: `sudo dnf install jflex java_cup`).

La GUI calcula sola la escala en Linux según la resolución de la pantalla (1080p → 1, 1440p/1800p → 1.5, 4K → 2). Para forzar otra: VM option `-Dsun.java2d.uiScale=1`.

**Estado:** proyecto de laboratorio de Lenguajes Formales y Autómatas.

## Compilar y probar

Desde la raíz (Linux; requiere un JDK):

```bash
mkdir -p out && javac -d out -cp "lib/*" src/lenguaje/*.java
java -cp "out:lib/*" lenguaje.Main pruebas/casos.txt 2>&1 | diff - pruebas/esperado.txt
```

## Uso

- **Interfaz gráfica:** ejecutar `VentanaForm` desde IntelliJ. El diseño se edita en `VentanaForm.form`.
- **Terminal:**
  ```
  java -cp "out:lib/*" lenguaje.Main               # interactivo, Ctrl+D para salir
  java -cp "out:lib/*" lenguaje.Main archivo.txt   # analiza un archivo
  echo "Alexa, enciende." | java -cp "out:lib/*" lenguaje.Main
  ```
- **Tras cambiar `spec/`:** `./generar.sh` y repetir la compilación y la prueba. Si la salida cambió a propósito, actualizar `pruebas/esperado.txt`.

## Ejemplo

```
Alexa, enciende.
Alexa, luces del cuarto al 40%.
Alexa, clima en Trujillo.
Alexa, volumen al 70.
Alexa, apagado.
```

## Licencia

[MIT](LICENSE). Las librerías de `lib/` conservan sus propias licencias.

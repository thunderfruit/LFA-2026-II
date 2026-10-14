# Simulador Alexa — Analizador léxico y sintáctico

Lenguaje de órdenes tipo Alexa hecho con JFlex (léxico) y CUP (sintáctico).

```
spec/           Lexer.flex y Parser.cup (fuente de la gramática; editar aquí)
src/lenguaje/   Lexer.java, Parser.java y sym.java generados + Main (terminal) y VentanaForm (GUI)
pruebas/        casos.txt y su salida esperada
lib/            forms_rt.jar, requerido por el GUI Designer de IntelliJ
generar.sh      regenera Lexer.java, Parser.java y sym.java desde spec/
probar.sh       compila y compara la salida de pruebas/casos.txt con pruebas/esperado.txt
```

Requiere `jflex` y `cup` instalados (en Fedora: `sudo dnf install jflex java_cup`).

## Uso

- **Interfaz gráfica:** ejecutar `VentanaForm` desde IntelliJ. El diseño se edita en `VentanaForm.form`.
- **Terminal:**
  ```
  java lenguaje.Main                          # interactivo, Ctrl+D para salir
  java lenguaje.Main archivo.txt              # analiza un archivo
  echo "Alexa, enciende." | java lenguaje.Main
  ```
- **Tras cambiar `spec/`:** `./generar.sh && ./probar.sh`. Si la salida cambió a propósito, actualizar `pruebas/esperado.txt`.

## Ejemplo

```
Alexa, enciende.
Alexa, luces del cuarto al 40%.
Alexa, clima en Trujillo.
Alexa, volumen al 70.
Alexa, apagado.
```

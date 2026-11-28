# Alexa Simulator: lexical and syntax analyzer

[Español](README.es.md)

A language of Alexa-like voice commands, typed as text, built with JFlex (lexer) and CUP (parser). The commands and messages are in Spanish.

**Status:** laboratory project for Formal Languages and Automata.

## Structure

```
spec/           Lexer.flex and Parser.cup (grammar source; edit here)
src/lenguaje/   generated Lexer.java, Parser.java and sym.java + Main (terminal) and VentanaForm (GUI)
pruebas/        casos.txt (test input) and its expected output
lib/            java_cup-runtime.jar (used by the parser) and forms_rt.jar (used by the GUI Designer)
generar.sh      regenerates Lexer.java, Parser.java and sym.java from spec/
```

## Build and test

From the repository root (Linux, with a JDK):

```bash
mkdir -p out && javac -d out -cp "lib/*" src/lenguaje/*.java
java -cp "out:lib/*" lenguaje.Main pruebas/casos.txt 2>&1 | diff - pruebas/esperado.txt
```

The libraries in `lib/` are enough to build. `jflex` and `cup` are only needed to regenerate from `spec/`.

## Usage

- **Graphical interface:** run `VentanaForm` from IntelliJ. On Linux it picks its scale from the screen resolution; force another with `-Dsun.java2d.uiScale=1`.
- **Terminal:**

```bash
java -cp "out:lib/*" lenguaje.Main               # interactive, Ctrl+D to quit
java -cp "out:lib/*" lenguaje.Main file.txt      # analyze a file
echo "Alexa, enciende." | java -cp "out:lib/*" lenguaje.Main
```

After changing `spec/`, run `./generar.sh` and repeat the build and test.

## Example input

```
Alexa, enciende.
Alexa, luces del cuarto al 40%.
Alexa, clima en Trujillo.
Alexa, volumen al 70.
Alexa, apagado.
```

## License

[MIT](LICENSE). Libraries in `lib/` keep their own licenses.

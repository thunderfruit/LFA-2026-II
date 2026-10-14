package lenguaje;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

// Uso:
//   java lenguaje.Main archivo.txt          analiza un archivo
//   echo "Alexa, enciende." | java lenguaje.Main   analiza lo que llega por tuberia
//   java lenguaje.Main                      modo interactivo: escribe ordenes, Ctrl+D para salir
public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0 && System.console() != null) {
            System.out.println("Simulador Alexa. Escribe ordenes terminadas en punto (ej: Alexa, enciende.)");
            System.out.println("Ctrl+D para salir.");
        }
        // El lexer lee el flujo a medida que llega, asi el estado (encendido, volumen) se conserva entre ordenes
        try (Reader entrada = args.length > 0 ? new FileReader(args[0], StandardCharsets.UTF_8) : new InputStreamReader(System.in)) {
            new Parser(new Lexer(entrada)).parse();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}

package lenguaje;

import java.io.StringReader;

public class Main {
    public static void main(String[] args) throws Exception {
        String entrada = """
                Alexa, enciende.
                Alexa, enciende las luces de la sala.
                Alexa, luces del cuarto al 40%.
                Alexa, clima en Trujillo.
                Alexa, horario.
                Alexa, volumen al 70.
                Alexa, sube el volumen.
                Alexa, baja volumen.
                Alexa, apaga las luces de la sala.
                Alexa, volumen sala.
                Alexa, apagado.
                Alexa, clima.
                """;
        System.out.println("Entrada:\n" + entrada);

        Parser parser = new Parser(new Lexer(new StringReader(entrada)));
        parser.parse();
    }
}

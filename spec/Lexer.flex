package lenguaje;

import java_cup.runtime.Symbol;

%%

%class Lexer
%public
%cup
%line
%column
%unicode
%caseless

%{
    // Destino de los errores lexicos; la interfaz grafica lo reemplaza para mostrarlos en la tabla
    public java.util.function.Consumer<String> alError = System.err::println;

    private Symbol symbol(int type) {
        return new Symbol(type, yyline + 1, yycolumn + 1);
    }

    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline + 1, yycolumn + 1, value);
    }
%}

NUMERO    = [0-9]+
PALABRA   = [a-zA-ZáéíóúÁÉÍÓÚüÜñÑ]+
ESPACIO   = [ \t\r\n\f]+
ARTICULO  = "el" | "la" | "las" | "los"

%%

"alexa"                                              { return symbol(sym.ALEXA); }
"enciende" | "encender" | "encendido" | "prende"     { return symbol(sym.ENCENDER); }
"apaga" | "apagar" | "apagado"                       { return symbol(sym.APAGAR); }
"luz" | "luces"                                      { return symbol(sym.LUCES); }
"clima" | "tiempo"                                   { return symbol(sym.CLIMA); }
"horario" | "hora"                                   { return symbol(sym.HORARIO); }
"volumen"                                            { return symbol(sym.VOLUMEN); }
"sube" | "subir"                                     { return symbol(sym.SUBIR); }
"baja" | "bajar"                                     { return symbol(sym.BAJAR); }
"en"                                                 { return symbol(sym.EN); }
"de" | "del"                                         { return symbol(sym.DE); }
"a" | "al"                                           { return symbol(sym.A); }
"%"                                                  { return symbol(sym.PORCIENTO); }
"."                                                  { return symbol(sym.PUNTO); }
// Se limita a 1000 para no desbordar int; todo valor mayor a 100 se rechaza igual
{NUMERO}                                             { return symbol(sym.NUM, new java.math.BigInteger(yytext()).min(java.math.BigInteger.valueOf(1000)).intValue()); }
{ARTICULO}                                           { /* ignorar articulos */ }
{PALABRA}                                            { return symbol(sym.ID, yytext().toLowerCase()); }
","                                                  { /* ignorar */ }
{ESPACIO}                                            { /* ignorar */ }
// Informa y descarta el caracter, asi el analisis continua con el resto del texto
[^]        { alError.accept("Error lexico: caracter ilegal '" + yytext()
                 + "' en linea " + (yyline + 1) + ", columna " + (yycolumn + 1)); }

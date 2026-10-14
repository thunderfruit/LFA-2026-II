#!/bin/bash
# Regenera Parser.java, sym.java y Lexer.java en src/lenguaje a partir de spec/Parser.cup y spec/Lexer.flex
cd "$(dirname "$0")"
DESTINO=src/lenguaje
cup -destdir "$DESTINO" -parser Parser -symbols sym spec/Parser.cup \
  && jflex --nobak -d "$DESTINO" spec/Lexer.flex

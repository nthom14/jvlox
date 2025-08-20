package com.ci.lox;

public class Token {
    final TokenType m_type;
    final String m_lexeme;
    final Object m_literal;
    final int m_line;
    
    public Token(TokenType type, String lexeme, Object literal, int line) {
        this.m_type = type;
        this.m_lexeme = lexeme;
        this.m_literal = literal;
        this.m_line = line;
    }
    public String toString() {
        return m_type + " " + m_lexeme + " " + m_literal;
    }
}

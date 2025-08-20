package com.ci.lox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ci.lox.TokenType.*; 

public class Scanner {
    // keyword-map
    private static final Map<String, TokenType> keywords;
    static {
        keywords = new HashMap<>();
        keywords.put("and",    AND);
        keywords.put("class",  CLASS);
        keywords.put("else",   ELSE);
        keywords.put("false",  FALSE);
        keywords.put("for",    FOR);
        keywords.put("fun",    FUN);
        keywords.put("if",     IF);
        keywords.put("nil",    NIL);
        keywords.put("or",     OR);
        keywords.put("print",  PRINT);
        keywords.put("return", RETURN);
        keywords.put("super",  SUPER);
        keywords.put("this",   THIS);
        keywords.put("true",   TRUE);
        keywords.put("var",    VAR);
        keywords.put("while",  WHILE);
    }
    private final String m_source;
    private int m_start = 0;
    private int m_current = 0;
    private int m_line = 1;
    
    private final List<Token> tokens = new ArrayList<Token>();
    public Scanner(String source) {
        m_source = source;
    }
    public List<Token> scanTokens() {
        while(!isAtEnd()) {
            // We are at the beginning of the next lexeme
            m_start = m_current;
            scanToken();
        }
        return tokens;
    }
    private boolean isAtEnd() {
        // we have reached the end of the source string
        // no more characters to parse to construct a lexeme.
        return m_current >= m_source.length();
    }
    private void scanToken() {
        char ch = advance();
        switch(ch) {
        case '(':
            addToken(LEFT_PAREN);
            break;
        case ')':
            addToken(RIGHT_PAREN);
            break;
        case '{':
            addToken(LEFT_BRACE);
            break;
        case '}':
            addToken(RIGHT_BRACE);
            break;
        case ',':
            addToken(COMMA);
            break;
        case '.':
            addToken(DOT);
            break;
        case '-':
            addToken(MINUS);
            break;
        case '+':
            addToken(PLUS);
            break;
        case ';':
            addToken(SEMICOLON);
            break;
        case '*':
            addToken(STAR);
            break;
        case '!':
            addToken(match('=') ? BANG_EQUAL : BANG, null);
            break;
        case '=':
            addToken(match('=') ? EQUAL_EQUAL : EQUAL);
            break;
        case '<':
            addToken(match('=') ? LESS_EQUAL : LESS);
            break;
        case '>':
            addToken(match('=') ? GREATER_EQUAL : GREATER);
            break;
        case '/':
            if (match('/')) {
                // code comment - consume characters up to the end of the line or the end of the stream
                // if the comment is the last line of the code
                while(peek() != '\n' && !isAtEnd()) {
                    advance();
                }
            } else {
                addToken(SLASH);
            }
            break;
        case ' ':
        case '\r':
        case '\t':
            // Ignore whitespace.
            break;
        case '\n':
            m_line++;
        break;
        case '"':
            // "<charactes_to_parse>" : parse a string value
            string();
            break;
        default:
            if(isDigit(ch)) {
                // we have to parse a number which starts with a digit and may contain a fractional part.
                number();
            } else if(isAlpha(ch)) {
                identifier();
            } else {
                Lox.error(m_line, "Unexpected character.");
            }
        }
    }
    private char advance() {
        // method to get the next character to examine for parsing a lexeme.
        // the index within the source string is advanced by one position and 
        // the character at the previous one is returned.
        // this is useful for parsing lexemes with look ahead technique.
        // also useful when in addToken to take the substring lexeme from the source string
        m_current++;
        return m_source.charAt(m_current-1);
    }
    private boolean match(char expected_char) {
        // Method to look ahead one character and test if it matches the expected one.
        if (isAtEnd()) {
            return false;
        }
        if (m_source.charAt(m_current) != expected_char) {
            return false;
        }
        m_current++;
        return true;
    }
    private char peek() {
        // first character look ahead
        if(isAtEnd()) {
            return '\0';
        }
        return m_source.charAt(m_current);
    }
    private char peekNext() {
        // second character look ahead
        if(m_current+1 >= m_source.length()) {
            return '\0';
        }
        return m_source.charAt(m_current+1);
    }
    private boolean isDigit(char ch) {
        return ch >= '0' && ch <='9';
    }
    private boolean isAlpha(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_';
    }
    private boolean isAlphaNumeric(char ch) {
        return (isAlpha(ch) || isDigit(ch));
    }
    private void addToken(TokenType type) {
        addToken(type, null);
    }
    private void addToken(TokenType type, Object literal) {
        String text = m_source.substring(m_start, m_current);
        // type 
        // the text parsed from source string
        // if the lexeme represents something meaningful like a number
        // the 'Object' object will reflect the value.
        // For lexemes that don't have a value e.g. a '+' this is null.
        tokens.add(new Token(type, text, literal, m_line));
    }
    private void string() {
        // parsing a string value
        // consume characters until the ending '"' is found or the end of the source code is met.
        while(peek() != '"' && !isAtEnd()) {
            // if a new line character is found just increase the line number
            if(peek() == '\n') {
                m_line++;
            }
            advance();
        }
        if (isAtEnd()) {
            // The source code end has been met without first "hitting" the string's '"' closing character
            // this is an error.
            Lox.error(m_line, "Unterminated string.");
            return;
        }
        // the string's closing '"' character 
        advance();
        // construct the 'Object' for string value.
        String value = m_source.substring(m_start+1, m_current-1);
        addToken(STRING, value);
    }
    private void number() {
        // parsing a number
        // consume characters until the first non-digit is found
        while (isDigit(peek())) {
            advance();
        }
        if(peek() == '.' && isDigit(peekNext())) {
            // we have a fractional part as well
            // consume the '.' character first
            advance();
            // consume digits of the fractional part.
            while (isDigit(peek())) {
                advance();
            }
        }
        addToken(NUMBER, Double.parseDouble(m_source.substring(m_start, m_current)));
    }
    private void identifier() {
        while(isAlphaNumeric(peek())) {
            advance();
        }
        String text = m_source.substring(m_start, m_current);
        TokenType type = keywords.get(text);
        if (type == null) {
            type = IDENTIFIER;
        }
        addToken(type);
    }
}

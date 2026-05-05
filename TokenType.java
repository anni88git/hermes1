public enum TokenType {
    KEYWORD,    // task, regression, train, etc.
    NUMBER,     // 0-9 (and multi-digit)
    OPERATOR,   // +, *
    PAREN,      // (, )
    UNKNOWN     // Anything else
}
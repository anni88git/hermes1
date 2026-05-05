import java.util.*;
import java.util.regex.*;

public class Lexer {
    private static final Set<String> KEYWORDS = Set.of(
        "task", "regression", "classification", "model", "linear", 
        "logistic", "knn", "compare", "k", "add", "train", 
        "predict", "actual", "report", "help", "exit"
    );

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        if (input == null || input.isBlank()) return tokens;

        // Regex: Matches digits, words, or specific symbols (+, *, (, ))
        Pattern pattern = Pattern.compile("\\d+|[a-zA-Z]+|[\\+\\*\\(\\)]");
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            String part = matcher.group();

            if (KEYWORDS.contains(part.toLowerCase())) {
                tokens.add(new Token(TokenType.KEYWORD, part));
            } else if (Character.isDigit(part.charAt(0))) {
                tokens.add(new Token(TokenType.NUMBER, part));
            } else if (part.equals("+") || part.equals("*")) {
                tokens.add(new Token(TokenType.OPERATOR, part));
            } else if (part.equals("(") || part.equals(")")) {
                tokens.add(new Token(TokenType.PAREN, part));
            } else {
                tokens.add(new Token(TokenType.UNKNOWN, part));
            }
        }
        return tokens;
    }
}
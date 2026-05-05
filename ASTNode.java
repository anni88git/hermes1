public class ASTNode {
    String value;
    ASTNode left, right;
    boolean isOperator;

    public ASTNode(String value, boolean isOperator) {
        this.value = value;
        this.isOperator = isOperator;
    }
}
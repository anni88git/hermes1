import java.util.*;

public class IRGenerator {
    private int tempCount = 1;
    private List<TACInstruction> instructions = new ArrayList<>();

    public String generate(ASTNode node) {
        if (node == null) return "";
        if (!node.isOperator) return node.value;

        String left = generate(node.left);
        String right = generate(node.right);
        String temp = "t" + (tempCount++);
        
        instructions.add(new TACInstruction(temp, left, node.value, right));
        return temp;
    }

    public List<TACInstruction> getInstructions() { return instructions; }
}
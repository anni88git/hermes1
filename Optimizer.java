import java.util.*;

public class Optimizer {
    public static List<TACInstruction> optimize(List<TACInstruction> input) {
        List<TACInstruction> optimized = new ArrayList<>();
        Map<String, String> expressionMap = new HashMap<>(); // Key: "arg1 op arg2", Value: "t1"

        for (TACInstruction instr : input) {
            String expr = instr.arg1 + instr.op + instr.arg2;
            if (expressionMap.containsKey(expr)) {
                // CSE: Reuse the previous temp instead of calculating again
                expressionMap.put(instr.result, expressionMap.get(expr));
            } else {
                expressionMap.put(expr, instr.result);
                optimized.add(instr);
            }
        }
        return optimized;
    }
}
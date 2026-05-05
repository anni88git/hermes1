import java.io.PrintStream;
import java.util.*;

/**
 * Hermes ML Compiler
 * Integrated Pipeline: Lexer -> AST -> TAC (Module 4) -> DAG Optimization (Module 5)
 */
public class Hermes {
    // --- Machine Learning State ---
    private static List<Integer> xValues = new ArrayList<>();
    private static List<Integer> yValues = new ArrayList<>();
    private static double slopeLinear = 0.0;
    private static double interceptLinear = 0.0;
    private static boolean trainedLinear = false;
    private static boolean trainedLogistic = false;
    private static boolean trainedKNN = false;
    private static int problemType = -1;
    private static String classificationModel = "logistic";
    
    // --- Parser & IR Generator State ---
    private static String exprInput;
    private static int pos;
    private static int tempCount = 1;

    // --- Module 4 & 5 Data Structures ---
    static class ASTNode {
        String value;
        ASTNode left, right;
        boolean isOperator;
        ASTNode(String v, boolean op) { this.value = v; this.isOperator = op; }
    }

    static class TAC {
        String res, arg1, op, arg2;
        TAC(String r, String a1, String o, String a2) {
            this.res = r; this.arg1 = a1; this.op = o; this.arg2 = a2;
        }
        @Override
        public String toString() { return res + " = " + arg1 + " " + op + " " + arg2; }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Lexer lexer = new Lexer();
        
        System.out.println("Welcome to Hermes ML Compiler [Full Pipeline Mode]");
        System.out.println("Supports: ML Training/Prediction & Optimized Arithmetic Compilation");
        
        selectProblemType(scanner);

        while (true) {
            System.out.print("hermes> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Exiting Hermes...");
                scanner.close();
                return;
            }

            if (input.equalsIgnoreCase("back")) {
                selectProblemType(scanner);
                continue;
            }

            List<Token> tokens = lexer.tokenize(input);
            if (!tokens.isEmpty()) {
                String cmd = tokens.get(0).getValue().toLowerCase();
                // Check if it's a specific ML Command or an Arithmetic Expression
                if (cmd.equals("add") || cmd.equals("put") || cmd.equals("train") || 
                    cmd.equals("predict") || cmd.equals("compare")) {
                    
                    switch (cmd) {
                        case "put": case "add": handleMLAddCommand(tokens); break;
                        case "train": handleTrainCommand(tokens); break;
                        case "predict": handlePredictCommand(tokens, scanner); break;
                        case "compare": handleCompareCommand(); break;
                    }
                } else {
                    // Start the Full Compilation Pipeline for arithmetic
                    handleFullPipeline(input, tokens);
                }
            }
        }
    }

    /**
     * LAYER-BY-LAYER COMPILATION PIPELINE
     */
    private static void handleFullPipeline(String input, List<Token> tokens) {
        System.out.println("\n--- STARTING COMPILATION PIPELINE ---");

        // LAYER 1: Lexical Analysis
        System.out.println("\n[Layer 1] Lexer Tokens:");
        for (Token t : tokens) {
            System.out.println("  " + t);
        }

        exprInput = input.replaceAll("\\s+", "");
        pos = 0;
        tempCount = 1;

        try {
            // LAYER 2: Syntax Analysis (Build AST)
            ASTNode root = parseE();
            System.out.println("\n[Layer 2] Parser (Abstract Syntax Tree):");
            printAST(root, "");

            // LAYER 3: Intermediate Code Generation (Module 4)
            List<TAC> tacList = new ArrayList<>();
            generateTAC(root, tacList);
            System.out.println("\n[Layer 3] Module 4: Intermediate Code (TAC):");
            if (tacList.isEmpty()) {
                System.out.println("  (Literal value, no TAC required)");
            } else {
                for (TAC t : tacList) System.out.println("  " + t);
            }

            // LAYER 4: Code Optimization (Module 5)
            List<TAC> optimized = optimizeTAC(tacList);
            System.out.println("\n[Layer 4] Module 5: Optimized TAC (DAG-based):");
            if (optimized.isEmpty() && !tacList.isEmpty()) {
                System.out.println("  (Code fully optimized out or redundant)");
            } else if (tacList.isEmpty()) {
                System.out.println("  (No optimization needed)");
            } else {
                for (TAC t : optimized) System.out.println("  " + t);
            }

        } catch (Exception e) {
            System.out.println("Pipeline Error: " + e.getMessage());
        }
        System.out.println("\n--- PIPELINE COMPLETE ---\n");
    }

    // AST Visualizer Helper
    private static void printAST(ASTNode node, String indent) {
        if (node == null) return;
        System.out.println(indent + (node.isOperator ? "[Op: " : "[Val: ") + node.value + "]");
        if (node.isOperator) {
            printAST(node.left, indent + "  ");
            printAST(node.right, indent + "  ");
        }
    }

    // --- MODULE 4: TAC GENERATOR (Post-Order) ---
    private static String generateTAC(ASTNode node, List<TAC> list) {
        if (node == null) return "";
        if (!node.isOperator) return node.value;

        String left = generateTAC(node.left, list);
        String right = generateTAC(node.right, list);
        String temp = "t" + (tempCount++);
        list.add(new TAC(temp, left, node.value, right));
        return temp;
    }

    // --- MODULE 5: DAG OPTIMIZER (CSE) ---
    private static List<TAC> optimizeTAC(List<TAC> input) {
        List<TAC> optimized = new ArrayList<>();
        Map<String, String> exprToTemp = new HashMap<>(); 
        Map<String, String> replacements = new HashMap<>();

        for (TAC instr : input) {
            String a1 = replacements.getOrDefault(instr.arg1, instr.arg1);
            String a2 = replacements.getOrDefault(instr.arg2, instr.arg2);
            String signature = a1 + instr.op + a2;

            if (exprToTemp.containsKey(signature)) {
                replacements.put(instr.res, exprToTemp.get(signature));
            } else {
                exprToTemp.put(signature, instr.res);
                optimized.add(new TAC(instr.res, a1, instr.op, a2));
            }
        }
        return optimized;
    }

    // --- RECURSIVE DESCENT PARSER ---
    private static ASTNode parseE() {
        ASTNode node = parseT();
        while (pos < exprInput.length() && exprInput.charAt(pos) == '+') {
            pos++;
            ASTNode newNode = new ASTNode("+", true);
            newNode.left = node;
            newNode.right = parseT();
            node = newNode;
        }
        return node;
    }

    private static ASTNode parseT() {
        ASTNode node = parseF();
        while (pos < exprInput.length() && exprInput.charAt(pos) == '*') {
            pos++;
            ASTNode newNode = new ASTNode("*", true);
            newNode.left = node;
            newNode.right = parseF();
            node = newNode;
        }
        return node;
    }

    private static ASTNode parseF() {
        if (pos >= exprInput.length()) throw new RuntimeException("Unexpected end of expression");
        char c = exprInput.charAt(pos);
        if (c == '(') {
            pos++;
            ASTNode node = parseE();
            if (pos < exprInput.length() && exprInput.charAt(pos) == ')') {
                pos++;
                return node;
            } else {
                throw new RuntimeException("Missing closing parenthesis");
            }
        } else if (Character.isDigit(c)) {
            StringBuilder sb = new StringBuilder();
            while (pos < exprInput.length() && Character.isDigit(exprInput.charAt(pos))) {
                sb.append(exprInput.charAt(pos++));
            }
            return new ASTNode(sb.toString(), false);
        }
        throw new RuntimeException("Invalid character: " + c);
    }

    // --- MACHINE LEARNING METHODS ---
    private static void selectProblemType(Scanner s) {
        while (true) {
            System.out.print("Choose problem type: 0=classification, 1=regression: ");
            String choice = s.nextLine().trim();
            if (choice.equals("0")) {
                problemType = 0;
                while (true) {
                    System.out.print("Choose classification model: 0=logistic, 1=KNN: ");
                    String m = s.nextLine().trim();
                    if (m.equals("0")) { classificationModel = "logistic"; break; }
                    if (m.equals("1")) { classificationModel = "knn"; break; }
                    System.out.println("Invalid choice.");
                }
                break;
            } else if (choice.equals("1")) {
                problemType = 1;
                break;
            }
            System.out.println("Invalid choice. Enter 0 or 1.");
        }
    }

    private static void handleMLAddCommand(List<Token> tokens) {
        if (tokens.size() < 3) {
            System.out.println("Usage: add <x> <y>");
            return;
        }
        try {
            int x = Integer.parseInt(tokens.get(1).getValue());
            int y = Integer.parseInt(tokens.get(2).getValue());
            xValues.add(x);
            yValues.add(y);
            System.out.println("Values stored. x=" + xValues + ", y=" + yValues);
        } catch (NumberFormatException e) {
            System.out.println("Invalid numbers.");
        }
    }

    private static void handleTrainCommand(List<Token> tokens) {
        if (problemType == 1) {
            if (xValues.size() < 2) {
                System.out.println("Need at least 2 points for linear regression.");
                return;
            }
            trainLinear();
            trainedLinear = true;
            System.out.println("Linear model trained: y = " + slopeLinear + "x + " + interceptLinear);
        } else {
            if (classificationModel.equals("logistic")) trainedLogistic = true;
            else trainedKNN = true;
            System.out.println(classificationModel.toUpperCase() + " model trained (simulated).");
        }
    }

    private static void trainLinear() {
        int n = xValues.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            int x = xValues.get(i);
            int y = yValues.get(i);
            sumX += x; sumY += y;
            sumXY += (double)x * y;
            sumXX += (double)x * x;
        }
        slopeLinear = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
        interceptLinear = (sumY - slopeLinear * sumX) / n;
    }

    private static void handlePredictCommand(List<Token> tokens, Scanner s) {
        try {
            System.out.print("Enter x value: ");
            int x = Integer.parseInt(s.nextLine().trim());
            double pred;
            if (problemType == 1) {
                if (!trainedLinear) { System.out.println("Linear model not trained."); return; }
                pred = slopeLinear * x + interceptLinear;
                System.out.println("Prediction (linear) = " + pred);
            } else {
                if (classificationModel.equals("knn") && !trainedKNN) { System.out.println("KNN not trained."); return; }
                if (classificationModel.equals("logistic") && !trainedLogistic) { System.out.println("Logistic not trained."); return; }
                pred = x % 2;
                System.out.println("Prediction (" + classificationModel + ") = " + (int)pred);
            }
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private static void handleCompareCommand() {
        System.out.println("Comparison across models (Demo):");
        System.out.println("Linear: y = " + slopeLinear + "x + " + interceptLinear);
        System.out.println("Logistic/KNN: Basic binary classification logic active.");
    }
}
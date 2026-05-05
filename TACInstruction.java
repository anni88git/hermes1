public class TACInstruction {
    String result, arg1, op, arg2;

    public TACInstruction(String result, String arg1, String op, String arg2) {
        this.result = result;
        this.arg1 = arg1;
        this.op = op;
        this.arg2 = arg2;
    }

    @Override
    public String toString() {
        return result + " = " + arg1 + (op != null ? " " + op + " " + arg2 : "");
    }
}
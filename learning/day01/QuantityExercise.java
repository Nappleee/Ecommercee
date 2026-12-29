public class QuantityExercise {
    static String classifyQuantity(int requested, int available) {
        if(requested <= 0 || available < 0) {
            return "INVALID";
        } else if(requested > available) {
            return "INSUFFICIENT";
        }
        return "ACCEPTED";

    }

    public static void main(String[] args) {
        check(2, 5, "ACCEPTED");
        check(0, 5, "INVALID");
        check(-1, 5, "INVALID");
        check(1, -1, "INVALID");
        check(6, 5, "INSUFFICIENT");
        check(5, 5, "ACCEPTED");
        check(1, 0, "INSUFFICIENT");
        check(Integer.MAX_VALUE, Integer.MAX_VALUE, "ACCEPTED");
        check(Integer.MIN_VALUE, 1, "INVALID");
        System.out.println("All 9 cases passed.");
    }

    private static void check(int requested, int available, String expected) {
        String actual = classifyQuantity(requested, available);
        if (!expected.equals(actual)) {
            throw new AssertionError("requested=" + requested + ", available=" + available
                    + ": expected " + expected + ", got " + actual);
        }
        System.out.println("PASS (" + requested + ", " + available + ") -> " + actual);
    }
}

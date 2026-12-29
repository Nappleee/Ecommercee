public class CartLine {


    // TODO: Declare private fields; choose final for fields fixed after creation.
    private final Integer productId;
    private final long unitPriceVnd;
    private int quantity;

    public CartLine(Integer productId, long unitPriceVnd, int quantity) {
        // TODO: Validate all inputs before assigning fields.
        if(productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if(unitPriceVnd < 0) {
            throw new IllegalArgumentException("Invalid unitPriceVnd");
        }
        if(quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }
        this.productId = productId;
        this.unitPriceVnd = unitPriceVnd;
        this.quantity = quantity;
    }

    public Integer getProductId() {
        // TODO: Return the field.
        return productId;
    }

    public long getUnitPriceVnd() {
        // TODO: Return the field.
        return unitPriceVnd;
    }

    public int getQuantity() {
        // TODO: Return the field.
        return quantity;
    }

    public void changeQuantity(int newQuantity) {
        // TODO: Reject invalid input without changing the existing state.
        if(newQuantity <= 0) {
            throw new IllegalArgumentException("Invalid newQuantity");
        }
        this.quantity = newQuantity;
    }

    // AI-provided checks: these are not part of your implementation exercise.
    public static void main(String[] args) {
        CartLine line = new CartLine(1, 100000L, 2);
        check(Integer.valueOf(1).equals(line.getProductId()), "productId");
        check(line.getUnitPriceVnd() == 100000L, "unit price");
        check(line.getQuantity() == 2, "initial quantity");

        expectInvalid(() -> new CartLine(null, 100000L, 2), "null productId");
        expectInvalid(() -> new CartLine(0, 100000L, 2), "zero productId");
        expectInvalid(() -> new CartLine(-1, 100000L, 2), "negative productId");
        expectInvalid(() -> new CartLine(1, -1L, 2), "negative price");
        expectInvalid(() -> new CartLine(1, 100000L, 0), "zero quantity");
        expectInvalid(() -> new CartLine(1, 100000L, -1), "negative quantity");

        CartLine free = new CartLine(2, 0L, 1);
        free.changeQuantity(3);
        check(free.getQuantity() == 3 && free.getUnitPriceVnd() == 0L,
                "zero price and valid update");

        expectInvalid(() -> line.changeQuantity(0), "reject zero update");
        check(line.getQuantity() == 2, "zero update preserves state");
        expectInvalid(() -> line.changeQuantity(-1), "reject negative update");
        check(line.getQuantity() == 2, "negative update preserves state");

        CartLine other = new CartLine(3, 200000L, 1);
        line.changeQuantity(5);
        check(line.getQuantity() == 5 && other.getQuantity() == 1,
                "quantities belong to separate instances");
        check(Integer.valueOf(1).equals(line.getProductId())
                && line.getUnitPriceVnd() == 100000L, "identity and price unchanged");
        System.out.println("All checks passed.");
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }
        System.out.println("PASS: " + name);
    }

    private static void expectInvalid(Runnable action, String name) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + name);
            return;
        }
        throw new AssertionError("FAIL: " + name + " must throw IllegalArgumentException");
    }
}

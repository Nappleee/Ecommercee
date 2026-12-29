public class DiscountExercise {
    interface DiscountPolicy {
        long apply(long subtotalVnd);
    }

    static class FixedDiscountPolicy implements DiscountPolicy {
        // TODO: Declare the private final discount field.

        private final long discountVnd;

        FixedDiscountPolicy(long discountVnd) {
            // TODO: Validate and store the discount.
            this.discountVnd = discountVnd;
            if (discountVnd < 0) {
                throw new IllegalArgumentException("Discount cannot be negative");
            }
        }

        @Override
        public long apply(long subtotalVnd) {
            // TODO: Validate input and return the amount remaining after discount.
            if (subtotalVnd < 0) {
                throw new IllegalArgumentException("Subtotal cannot be negative");
            }
            return Math.max(0, subtotalVnd - discountVnd);
        }
    }

    // AI-provided caller/checks. Implement only the TODOs above.
    public static void main(String[] args) {
        DiscountPolicy policy = new FixedDiscountPolicy(20000L);
        check(policy, 100000L, 80000L);
        check(policy, 20000L, 0L);
        check(policy, 10000L, 0L);
        check(policy, 0L, 0L);
        check(policy, 100000L, 80000L);
        check(new FixedDiscountPolicy(0L), 100000L, 100000L);
        check(new FixedDiscountPolicy(1L), Long.MAX_VALUE, Long.MAX_VALUE - 1);
        check(new FixedDiscountPolicy(Long.MAX_VALUE), 1L, 0L);
        expectInvalid(() -> new FixedDiscountPolicy(-1L), "negative discount");
        expectInvalid(() -> policy.apply(-1L), "negative subtotal");
        expectInvalid(() -> new FixedDiscountPolicy(0L).apply(-1L), "negative subtotal with zero discount");
        System.out.println("All 11 checks passed.");
    }

    private static void check(DiscountPolicy policy, long subtotal, long expected) {
        long actual = policy.apply(subtotal);
        if (actual != expected) {
            throw new AssertionError("subtotal=" + subtotal + ": expected " + expected + ", got " + actual);
        }
        System.out.println("PASS subtotal=" + subtotal + " -> " + actual);
    }

    private static void expectInvalid(Runnable action, String name) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + name);
            return;
        }
        throw new AssertionError(name + " must throw IllegalArgumentException");
    }
}

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CartMergeExercise {
    // Exercise-only limit, not an existing production business rule.
    public static final int MAX_QUANTITY = 9_999;

    // AI-provided model. Nullable fields deliberately allow validation exercises.
    public record CartLine(Integer productId, Integer quantity) {

    }

    /**
     * Return new lines grouped by productId, in first-appearance order.
     * Reject null input/lines/fields, non-positive IDs, quantities outside
     * [1, MAX_QUANTITY], and per-product totals above MAX_QUANTITY.
     * Throw IllegalArgumentException for every invalid input; never mutate input.
     */
    public static List<CartLine> mergeQuantities(List<CartLine> lines) {
        // TODO: Implement this method only, using a loop and a typed Map.
        if(lines == null) {
            throw new IllegalArgumentException("Input list cannot be null");
        }
        Map<Integer, Integer> mergedMap = new LinkedHashMap<>();
        for (CartLine line : lines) {
            if(line == null) {
                throw new IllegalArgumentException("CartLine cannot be null");
            }
            Integer productId = line.productId();
            Integer quantity = line.quantity();
            if(productId == null || productId <= 0) {
                throw new IllegalArgumentException("Product ID must be positive and non-null");
            }
            if(quantity == null || quantity <= 0 || quantity > MAX_QUANTITY) {
                throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
            }
            mergedMap.put(productId, mergedMap.getOrDefault(productId, 0) + quantity);
            if(mergedMap.get(productId) > MAX_QUANTITY) {
                throw new IllegalArgumentException("Total quantity for product ID " + productId + " exceeds MAX_QUANTITY");
            }
        }
        // Choose a map implementation that preserves first-appearance order.
        // Validate before unboxing; check each updated total before storing it.
        // Build a new output list. Do not use Stream for this exercise.
        List<CartLine> mergedLines = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : mergedMap.entrySet()) {
            mergedLines.add(new CartLine(entry.getKey(), entry.getValue()));
        }
        return mergedLines;
    }

    // AI-provided checks. Do not change expected results to make a solution pass.
    private static int checks;

    public static void main(String[] args) {
        expectMerge("duplicates", List.of(line(10, 2), line(20, 1), line(10, 3)),
                List.of(line(10, 5), line(20, 1)));
        expectMerge("empty", List.of(), List.of());
        expectMerge("single", List.of(line(1, 1)), List.of(line(1, 1)));
        expectMerge("not sorted by ID", List.of(line(30, 2), line(10, 1), line(20, 4)),
                List.of(line(30, 2), line(10, 1), line(20, 4)));
        expectMerge("interleaved", List.of(line(20, 1), line(10, 2), line(20, 3), line(30, 1), line(10, 4)),
                List.of(line(20, 4), line(10, 6), line(30, 1)));
        expectMerge("same complete line twice", List.of(line(10, 2), line(10, 2)), List.of(line(10, 4)));
        expectMerge("maximum single", List.of(line(10, MAX_QUANTITY)), List.of(line(10, MAX_QUANTITY)));
        expectMerge("maximum total", List.of(line(10, MAX_QUANTITY - 1), line(10, 1)),
                List.of(line(10, MAX_QUANTITY)));
        expectMerge("limit is per product", List.of(line(10, MAX_QUANTITY), line(20, MAX_QUANTITY)),
                List.of(line(10, MAX_QUANTITY), line(20, MAX_QUANTITY)));
        expectMerge("boxed ID equality", List.of(line(1000, 2), line(1000, 3)), List.of(line(1000, 5)));
        expectMerge("large positive ID", List.of(line(Integer.MAX_VALUE, 1)),
                List.of(line(Integer.MAX_VALUE, 1)));

        expectInvalid("null list", () -> mergeQuantities(null));
        expectInvalid("null line", () -> mergeQuantities(Arrays.asList(line(10, 1), null)));
        expectInvalid("null ID", () -> mergeQuantities(List.of(line(null, 1))));
        expectInvalid("zero ID", () -> mergeQuantities(List.of(line(0, 1))));
        expectInvalid("negative ID", () -> mergeQuantities(List.of(line(-1, 1))));
        expectInvalid("null quantity", () -> mergeQuantities(List.of(line(10, null))));
        expectInvalid("zero quantity", () -> mergeQuantities(List.of(line(10, 0))));
        expectInvalid("negative quantity", () -> mergeQuantities(List.of(line(10, -1))));
        expectInvalid("line over limit", () -> mergeQuantities(List.of(line(10, MAX_QUANTITY + 1))));
        expectInvalid("very large quantity", () -> mergeQuantities(List.of(line(10, Integer.MAX_VALUE))));
        expectInvalid("merged total over limit", () -> mergeQuantities(List.of(line(10, MAX_QUANTITY), line(10, 1))));
        expectInvalid("late invalid line", () -> mergeQuantities(List.of(line(10, 1), line(20, 0))));

        List<CartLine> input = new ArrayList<>(List.of(line(20, 2), line(10, 1), line(20, 3)));
        List<CartLine> before = new ArrayList<>(input);
        List<CartLine> result = mergeQuantities(input);
        check(input.equals(before), "successful call preserves input");
        check(result != input, "output list is a new container");
        input.clear();
        check(result.equals(List.of(line(20, 5), line(10, 1))), "output independent of input container");

        List<CartLine> invalid = new ArrayList<>(List.of(line(10, MAX_QUANTITY), line(10, 1)));
        List<CartLine> invalidBefore = new ArrayList<>(invalid);
        expectInvalid("invalid mutable list", () -> mergeQuantities(invalid));
        check(invalid.equals(invalidBefore), "failed call preserves input");

        List<CartLine> reusable = List.of(line(20, 1), line(10, 2), line(20, 3));
        List<CartLine> first = mergeQuantities(reusable);
        List<CartLine> second = mergeQuantities(reusable);
        check(first.equals(second), "repeatable result");
        check(first != second, "no shared output list between calls");
        List<CartLine> empty = new ArrayList<>();
        List<CartLine> emptyResult = mergeQuantities(empty);
        check(emptyResult != null && emptyResult.isEmpty() && emptyResult != empty,
                "empty input returns a new empty list");

        System.out.println("All " + checks + " checks passed.");
    }

    private static CartLine line(Integer productId, Integer quantity) {
        return new CartLine(productId, quantity);
    }

    private static void expectMerge(String name, List<CartLine> input, List<CartLine> expected) {
        // List.equals checks both values and order; Map.equals would ignore order.
        check(expected.equals(mergeQuantities(input)), name);
    }

    private static void expectInvalid(String name, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            check(true, name);
            return;
        }
        throw new AssertionError(name + " must throw IllegalArgumentException");
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }
        checks++;
        System.out.println("PASS: " + name);
    }
}

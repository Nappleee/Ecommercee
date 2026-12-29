import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ProductKey {
    // TODO: Declare one private final int productId instance field.
    private final int productId;
    public ProductKey(Integer productId) {
        // TODO: Reject null/non-positive IDs, then store the ID.
        if(productId == null || productId <= 0) {
            throw new IllegalArgumentException("Product ID must be a positive integer");
        }
        this.productId = productId;
    }

    public int getProductId() {
        // TODO: Return the stored ID. Do not add a setter.
        return this.productId;
    }

    @Override
    public boolean equals(Object other) {
        // TODO: Implement value equality by productId, including null/type checks.
        if(this == other) return true;
        if(other instanceof ProductKey) {
            ProductKey otherKey = (ProductKey) other;
            return this.productId == otherKey.productId;
        }
        return false;
    }

    @Override
    public int hashCode() {
        // TODO: Compute a stable hash from the same ID used by equals.
        return productId;
    }

    // AI-provided checks below. Implement only the TODOs above.
    // HashMap/HashSet are callers for this exercise, not a second coding task.
    private static int checks;

    public static void main(String[] args) {
        ProductKey a = new ProductKey(1000);
        ProductKey b = new ProductKey(1000);
        ProductKey c = new ProductKey(1000);
        ProductKey different = new ProductKey(1001);

        check(a.getProductId() == 1000, "getter returns ID");
        check(a != b, "separate instances have different references");
        check(a.equals(a), "reflexive equality");
        check(a.equals(b) && b.equals(a), "equal IDs and symmetry");
        check(a.equals(b) && b.equals(c) && a.equals(c), "transitive equality");
        check(!a.equals(different), "different IDs are not equal");
        check(!a.equals(null), "not equal to null");
        check(!a.equals(Integer.valueOf(1000)), "not equal to an Integer");
        check(!a.equals("1000"), "not equal to a String");
        check(a.hashCode() == b.hashCode(), "equal keys have equal hashes");
        int hashBefore = a.hashCode();
        check(a.hashCode() == hashBefore && a.equals(b), "repeated calls are consistent");

        Map<ProductKey, String> names = new HashMap<>();
        names.put(a, "Keyboard");
        check("Keyboard".equals(names.get(b)), "lookup by an equal new instance");
        names.put(b, "Updated keyboard");
        check(names.size() == 1 && "Updated keyboard".equals(names.get(a)),
                "equal key replaces the value, not the key count");
        names.put(different, "Mouse");
        check(names.size() == 2 && "Mouse".equals(names.get(new ProductKey(1001))),
                "different IDs remain separate entries");
        check(names.get(new ProductKey(2000)) == null, "absent key returns null");
        check(a.getProductId() == 1000 && a.hashCode() == hashBefore,
                "collection operations do not change key state");

        Set<ProductKey> keys = new HashSet<>();
        keys.add(a);
        keys.add(b);
        keys.add(different);
        check(keys.size() == 2, "set deduplicates equal IDs");
        check(new ProductKey(1).getProductId() == 1, "smallest valid ID");
        check(new ProductKey(Integer.MAX_VALUE).getProductId() == Integer.MAX_VALUE,
                "largest valid ID");
        expectInvalid(() -> new ProductKey(null), "null ID");
        expectInvalid(() -> new ProductKey(0), "zero ID");
        expectInvalid(() -> new ProductKey(-1), "negative ID");
        expectInvalid(() -> new ProductKey(Integer.MIN_VALUE), "minimum integer ID");

        check(Modifier.isFinal(ProductKey.class.getModifiers()), "class cannot be extended");
        var instanceFields = java.util.Arrays.stream(ProductKey.class.getDeclaredFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()))
                .toList();
        check(instanceFields.size() == 1
                        && instanceFields.get(0).getName().equals("productId")
                        && instanceFields.get(0).getType() == int.class
                        && Modifier.isPrivate(instanceFields.get(0).getModifiers())
                        && Modifier.isFinal(instanceFields.get(0).getModifiers()),
                "one private final primitive ID field");
        System.out.println("All " + checks + " checks passed.");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
        checks++;
        System.out.println("PASS: " + label);
    }

    private static void expectInvalid(Runnable action, String label) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            check(true, label + " rejected");
            return;
        }
        throw new AssertionError(label + " must throw IllegalArgumentException");
    }
}

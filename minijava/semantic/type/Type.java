package semantic.type;

public interface Type {
    String getName();

    // exact type match ("int" == "int")
    default boolean isExactly(Type otherType) {
        return this.getName().equals(otherType.getName());
    }


    default boolean isPrimitive() {
        return false;
    }

    default boolean isClassType() {
        return false;
    }

    default boolean isArrayType() {
        return false;
    }
}

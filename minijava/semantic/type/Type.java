package semantic.type;

public interface Type {
    String getName();

    // exact type match ("int" == "int")
    default boolean isExactly(Type otherType) {
        return this.getName().equals(otherType.getName());
    }
}

package semantic.type;

public class IntType implements Type {
    // package private constructor
    IntType() {}

    @Override
    public String getName() {
        return "int";
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

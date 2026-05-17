package semantic.type;

public class BooleanType implements Type {
    // package private constructor
    BooleanType() {}

    @Override
    public String getName() {
        return "boolean";
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

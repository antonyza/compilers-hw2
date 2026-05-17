package semantic.type;

public class IntArrayType implements Type {
    // package private constructor
    IntArrayType() {}

    @Override
    public String getName() {
        return "int[]";
    }

    @Override
    public boolean isArrayType() {
        return true;
    }
}

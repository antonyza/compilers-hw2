package semantic.type;

public class IntArrayType implements Type {
    @Override
    public String getName() {
        return "int[]";
    }

    @Override
    public boolean isArrayType() {
        return true;
    }
}

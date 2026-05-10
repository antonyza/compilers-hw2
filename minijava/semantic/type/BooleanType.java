package semantic.type;

public class BooleanType implements Type {
    @Override
    public String getName() {
        return "boolean";
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

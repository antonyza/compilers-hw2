package semantic.type;

public class IntType implements Type {
    @Override
    public String getName() {
        return "int";
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

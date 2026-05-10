package semantic.type;

// USED FOR THE STATIC MAIN ONLY
public class VoidType implements Type{
    @Override
    public String getName() {
        return "void";
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

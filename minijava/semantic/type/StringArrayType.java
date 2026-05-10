package semantic.type;

// USED FOR THE STATIC MAIN ONLY
public class StringArrayType implements Type{
    @Override
    public String getName() {
        return "String[]";
    }

    @Override
    public boolean isArrayType() {
        return true;
    }

}

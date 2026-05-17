package semantic.type;

public class Types {
    // singletons for primitives/arrays
    public static IntType INT = new IntType();
    public static IntArrayType INT_ARRAY = new IntArrayType();
    public static BooleanType BOOLEAN = new BooleanType();

    // factory for class types
    public static ClassType CLASS_TYPE(String className) {
        return new ClassType(className);
    }




    // FOR THE PUBLIC STATIC VOID MAIN ONLY
    public static StringArrayType STRING_ARRAY = new StringArrayType();
    public static VoidType VOID = new VoidType();
}

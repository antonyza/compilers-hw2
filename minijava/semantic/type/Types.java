package semantic.type;

import java.util.HashMap;
import java.util.Map;

public class Types {
    // primitives/arrays (singletons)
    public static final IntType INT = new IntType();
    public static final IntArrayType INT_ARRAY = new IntArrayType();
    public static final BooleanType BOOLEAN = new BooleanType();


    // cache for class types (flyweight)
    // gets from cached types or creates and stores it if new
    private static final Map<String, ClassType> classTypesCache = new HashMap<>();
    public static ClassType getClassType(String className) {
        return classTypesCache.computeIfAbsent(className, ClassType::new);
    }



    // -------------------------------------
    // FOR THE PUBLIC STATIC VOID MAIN ONLY
    // singletons
    public static StringArrayType STRING_ARRAY = new StringArrayType();
    public static VoidType VOID = new VoidType();
}

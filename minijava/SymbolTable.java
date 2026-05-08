import type.Type;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    private final Map<String, ClassSymbol> classes = new HashMap<>();

    public void addClass(String className, String parentName) throws SemanticException {
        if (classes.containsKey(className)) {
            throw new SemanticException("Class " + className + " is already defined.");
        }
        if (parentName != null && !classes.containsKey(parentName)) {
            throw new SemanticException("Superclass " + parentName + " is not defined before this class.");
        }

        classes.put(className, new ClassSymbol(className, parentName));
    }

    public ClassSymbol getClass(String className) {
        return classes.get(className);
    }



    public static class ClassSymbol {
        public final String className;
        public final String parentName;

        public ClassSymbol(String className, String parentName) {
            this.className = className;
            this.parentName = parentName;
        }
    }



    public static class MethodSymbol {
        public final String methodName;
        public final Type returnType;

        public MethodSymbol(String methodName, Type returnType) {
            this.methodName = methodName;
            this.returnType = returnType;
        }

    }
}

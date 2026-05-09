package semantic;

import semantic.exception.SemanticException;
import semantic.type.Type;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    private final Map<String, ClassSymbol> classes = new HashMap<>();

    private SymbolTable() {} // created through builder

    public ClassSymbol getClass(String className) {
        return classes.get(className);
    }

    public boolean hasClass(String className) {
        return classes.containsKey(className);
    }

    public ClassSymbol.VariableSymbol lookupField(String className, String fieldName) {

    }



    // ----------------------
    // --     BUILDER      --
    // ----------------------

    public static class Builder {
        private final SymbolTable symbolTable = new SymbolTable();

        public void declareClass(String className, String parentName) throws SemanticException {
            if (symbolTable.classes.containsKey(className)) {
                throw new SemanticException("Class " + className + " is already defined.");
            }
            if (parentName != null && !symbolTable.classes.containsKey(parentName)) {
                throw new SemanticException("Superclass " + parentName + " has not been defined yet for child class " + className + ".");
            }
            symbolTable.classes.put(className, new ClassSymbol(className, parentName));
        }

        public SymbolTable build() {
            return symbolTable;
        }
    }




    // ----------------------
    // --     SYMBOLS      --
    // ----------------------

    public static abstract class Symbol {
        public final String name;

        protected Symbol(String name) {
            this.name = name;
        }
    }

    public static class ClassSymbol extends Symbol{
        public final ClassSymbol parent; // nullable

        private final Map<String, VariableSymbol> fields = new HashMap<>();
        private final Map<String, MethodSymbol> methods = new HashMap<>();

        public ClassSymbol(String className, ClassSymbol parent) {
            super(className);
            this.parent = parent;
        }
    }

    public static class MethodSymbol extends Symbol{
        public final ClassSymbol declaringClass;
        public final Type returnType;

        private final Map<String, VariableSymbol> parameters = new HashMap<>();
        private final Map<String, VariableSymbol> locals = new HashMap<>();

        public MethodSymbol(ClassSymbol declaringClass, String methodName, Type returnType) {
            super(methodName);
            this.declaringClass = declaringClass;
            this.returnType = returnType;
        }
    }

    public static class VariableSymbol extends Symbol{
        public final Symbol declaredScope;
        public final VariableKind kind;
        public final Type type;

        public VariableSymbol(String variableName, Symbol declaredScope, VariableKind kind, Type type) {
            super(variableName);
            this.declaredScope = declaredScope;
            this.kind = kind;
            this.type = type;
        }
    }

    // where was the variable declared
    public enum VariableKind {
        FIELD, // class
        PARAMETER, // method's parameters
        LOCAL // local to method body
    }
}

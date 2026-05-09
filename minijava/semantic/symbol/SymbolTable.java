package semantic.symbol;

import semantic.exception.SemanticException;
import semantic.type.Type;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;


// The symbol table is created using the builder such that after creation (after the symbol table visitor) it remains immutable.
// Using linked hash maps for stored classes/fields/methods etc since they retain the order that they were inserted (crucial for method overload checking)
public class SymbolTable {
    private final Map<String, ClassSymbol> classes = new LinkedHashMap<>();
    private SymbolTable() {}


    // ---------------------
    // --     PUBLIC      --
    // ---------------------

    // returns null if class doesnt exist in the symbol table
    public ClassSymbol getClass(String className) {
        return classes.get(className);
    }

    // throw exception on null
    public ClassSymbol getClassOrThrow(String className, Supplier<SemanticException> exceptionSupplier) throws SemanticException {
        ClassSymbol classSymbol = getClass(className);
        if (classSymbol == null) {
            throw exceptionSupplier.get();
        }
        return classSymbol;
    }

    public boolean hasClass(String className) {
        return classes.containsKey(className);
    }





    // ----------------------
    // --     BUILDER      --
    // ----------------------
    // The symbol table builder works like a symbol table stack by saving the class and method it is currently in.
    // All checks on what a symbol (class, method, variable) is allowed to have/be are performed inside here.
    // A symbol is considered "final" after the builder exits it, meaning its finished building it.
    // For example, method overloading checks are performed during the "exit" after every parameter is declared.

    public static class Builder {
        private final SymbolTable symbolTable = new SymbolTable();

        private ClassSymbol currentClass = null;
        private MethodSymbol currentMethod = null;


        // --------------------- CLASSES ---------------------

        public void enterClass(String className, String parentName) throws SemanticException {
            // general
            if (currentClass != null) {
                throw new SemanticException("Inner classes (" + className + ") are not allowed.");
            }
            if (currentMethod != null) {
                throw new SemanticException("Classes (" + className + ") inside of a method (" + currentMethod.name + ") are not allowed.");
            }


            // class logic
            if (symbolTable.hasClass(className)) {
                throw new SemanticException("Class '" + className + "' is defined more than once.");
            }
            if (parentName != null && !symbolTable.hasClass(parentName)) {
                throw new SemanticException("Superclass '" + parentName + "' has not been defined yet for child class '" + className + "'.");
            }


            // add
            ClassSymbol classSymbol = new ClassSymbol(className, symbolTable.getClass(parentName));
            symbolTable.declareClass(classSymbol);
            this.currentClass = classSymbol;
        }

        public void declareClassField(String fieldName, Type type) throws SemanticException {
            // general
            if (currentClass == null) {
                throw new SemanticException("Class fields (" + fieldName + ") outside of a class are not allowed.");
            }
            if (currentMethod != null) {
                throw new SemanticException("Class fields (" + fieldName + ") inside of a method (" + currentMethod.name + ") are not allowed.");
            }


            // field logic
            if (currentClass.hasLocalField(fieldName)) {
                throw new SemanticException("Field variable '" + fieldName + "' is defined more than once in class '" + currentClass.name + "'.");
            }


            // add
            VariableSymbol variableSymbol = new VariableSymbol(fieldName, currentClass, VariableSymbol.Kind.FIELD, type);
            currentClass.declareField(variableSymbol);
        }

        public void exitClass() {
            // general
            if (currentClass == null) {
                throw new RuntimeException("Error: Cannot exit class while not in one!");
            }
            if (currentMethod != null) {
                throw new RuntimeException("Error: Cannot exit class while still inside of a method!");
            }

            currentClass = null;
        }





        // --------------------- METHODS ---------------------

        public void enterMethod(String methodName, Type returnType) throws SemanticException {
            // general
            if (currentClass == null) {
                throw new SemanticException("Methods (" + methodName + ") outside of a class are not allowed.");
            }
            if (currentMethod != null) {
                throw new SemanticException("Inner methods ('" + methodName + "' inside of '" + currentMethod.name + "') are not allowed.");

            }

            // method logic during exit

            // add
            MethodSymbol methodSymbol = new MethodSymbol(currentClass, methodName, returnType);
            currentClass.declareMethod(methodSymbol);
            this.currentMethod = methodSymbol;
        }

        public void declareMethodParameter(String parameterName, Type type) throws SemanticException {
            declareMethodVariable(parameterName, type, VariableSymbol.Kind.PARAMETER);
        }

        public void declareMethodLocal(String localName, Type type) throws SemanticException {
            declareMethodVariable(localName, type, VariableSymbol.Kind.LOCAL);
        }

        private void declareMethodVariable(String variableName, Type type, VariableSymbol.Kind kind) throws SemanticException {
            // general
            if (currentClass == null) {
                throw new SemanticException("Cannot declare a method variable (" + variableName + ") outside of a class.");
            }
            if (currentMethod == null) {
                throw new SemanticException("Cannot declare a method variable (" + variableName + ") outside of a method.");
            }


            // variable logic
            if (currentMethod.hasVariable(variableName)) {
                throw new SemanticException("Variable '" + variableName + "' is defined more than once in method '" + currentMethod.name + "'.");
            }


            // add
            VariableSymbol variableSymbol = new VariableSymbol(variableName, currentMethod, kind, type);
            currentMethod.addVariable(variableSymbol);
        }


        public void exitMethod() throws SemanticException {
            // general
            if (currentClass == null) {
                throw new RuntimeException("Error: Cannot exit method while not in a class!");
            }
            if (currentMethod == null) {
                throw new RuntimeException("Error: Cannot exit method while not in one!");
            }


            // method logic
            // method must either have a unique name or overload existing methods with the same name



            currentMethod = null;
        }






        // --------------------- BUILD ---------------------

        public SymbolTable build() {
            if (currentClass != null || currentMethod != null) {
                throw new RuntimeException("Error: Cannot build symbol table while still inside of a class or method.");
            }
            return symbolTable;
        }
    }





    // ---------------------
    // -- BUILDER HELPERS --
    // ---------------------
    // package private

    void declareClass(ClassSymbol classSymbol) {
        classes.put(classSymbol.name, classSymbol);
    }
}

package semantic.symbol;

import semantic.exception.SemanticException;
import semantic.type.Type;

import java.util.*;
import java.util.function.Supplier;


// The symbol table is created using the builder such that after creation (after the symbol table visitor finishes) it remains immutable.
// The symbol table itself just stores the classes (class symbols) the Minijava program has.
// The other symbols (class fields, methods and method variables) can be accessed through the ClassSymbol -> MethodSymbol -> VariableSymbol hierarchy.
public final class SymbolTable {
    // Using linked hash maps for stored classes/fields/methods etc since they retain the order that they were inserted/declared (especially crucial for method overload checking)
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
    public ClassSymbol getClassOrThrow(String className, Supplier<? extends RuntimeException> exceptionSupplier) throws RuntimeException {
        return Optional.ofNullable(getClass(className)).orElseThrow(exceptionSupplier);
    }

    // read-only view of the map
    // returned in order of declaration (linked hash map)
    public Collection<ClassSymbol> getClasses() {
        return Collections.unmodifiableCollection(classes.values());
    }

    public boolean hasClass(String className) {
        return classes.containsKey(className);
    }


    // is type1 a subtype of type2?
    public boolean isSubType(Type type1, Type type2) throws RuntimeException {
        // same type names -> same type -> subtyping
        // this handles primitives and arrays
        if (type1.isExactly(type2)){
            return true;
        }

        // if both types are classes then we need to check the class hierarchy
        // type1 must be a child of type2 to subtype
        if (type1.isClassType() && type2.isClassType()) {
            ClassSymbol childClass = getClassOrThrow(type1.getName(), () -> new RuntimeException("Error: Subtype check for class '" + type1.getName() + "' which is not defined."));
            ClassSymbol parentClass = getClassOrThrow(type2.getName(), () -> new RuntimeException("Error: Subtype check for class '" + type2.getName() + "' which is not defined."));

            return childClass.isChildOf(parentClass);
        }

        // in any other case its not subtyping
        return false;
    }





    // ----------------------
    // --     BUILDER      --
    // ----------------------
    // The symbol table builder works like a symbol table stack by saving the class and method it is currently in.
    // All checks on what a symbol (class, method, variable) is allowed to have/be are performed inside here.
    // When declaring a variable in the visitor, it will be declared as a class field, method parameter or local method variable automatically depending on the current context (class/method).
    // A symbol is considered "final/built" after the builder exits it, meaning that the class or method is declared fully. Variable symbols are declared "instantly".
    // As such, method overloading/overriding checks are performed during the "exit" from the method, so that we know all the parameters that it has.

    public static class Builder {
        private final SymbolTable symbolTable = new SymbolTable();

        private ClassSymbol currentClass = null;
        private MethodSymbol currentMethod = null;
        private boolean parsingParameters = false;


        // --------------------- CLASSES ---------------------

        public void enterClass(String className, String parentName) throws SemanticException {
            // general
            if (currentClass != null) {
                throw new SemanticException("Inner classes (" + className + ") are not allowed.");
            }
            if (currentMethod != null) {
                throw new SemanticException("Classes (" + className + ") inside of a method (" + currentMethod.toString() + ") are not allowed.");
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

        public void exitClass() {
            // general
            if (currentClass == null) {
                throw new RuntimeException("Error: Cannot exit class while not in one.");
            }
            if (currentMethod != null) {
                throw new RuntimeException("Error: Cannot exit class while still inside of a method.");
            }

            currentClass = null;
        }





        // --------------------- METHODS ---------------------

        public void enterMethod(String methodName, Type returnType) throws SemanticException{
            enterMethod(methodName, returnType, false);
        }

        // for the static main method
        public void enterMethod(String methodName, Type returnType, boolean isStatic) throws SemanticException {
            // general
            if (currentClass == null) {
                throw new SemanticException("Methods (" + methodName + ") outside of a class are not allowed.");
            }
            if (currentMethod != null) {
                throw new SemanticException("Inner methods ('" + methodName + "' inside of '" + currentMethod.name + "') are not allowed.");
            }

            // method logic during exit

            // add
            MethodSymbol methodSymbol = new MethodSymbol(currentClass, methodName, returnType, isStatic);
            currentClass.declareMethod(methodSymbol);
            currentMethod = methodSymbol;
        }

        public void startParsingParameters() throws RuntimeException {
            if (currentClass == null || currentMethod == null) {
                throw new RuntimeException("Error: Cannot parse method parameters while not in a class or method!");
            }
            if (parsingParameters) {
                throw new RuntimeException("Error: Cannot re-start method parameter parsing while it has already started!");
            }

            parsingParameters = true;
        }

        public void stopParsingParameters() throws RuntimeException {
            if (currentClass == null || currentMethod == null) {
                throw new RuntimeException("Error: Cannot stop method parameter parsing while not in a class or method!");
            }
            if (!parsingParameters) {
                throw new RuntimeException("Error: Cannot stop method parameter parsing while its already stopped!");
            }

            parsingParameters = false;
        }

        public void exitMethod() throws RuntimeException {
            // general
            if (currentClass == null) {
                throw new RuntimeException("Error: Cannot exit method while not in a class!");
            }
            if (currentMethod == null) {
                throw new RuntimeException("Error: Cannot exit method while not in one!");
            }


            // method logic
            // method must either have a unique name or correctly overload/override existing methods with the same name
            // if its not a valid overload then it must be an override
            // if its still not then error
            for (MethodSymbol otherMethod : currentClass.getAllMethodsWithName(currentMethod.name)) {
                if (otherMethod == currentMethod) continue;

                if (!symbolTable.isValidOverload(currentMethod, otherMethod) && !currentMethod.overrides(otherMethod)) {
                    throw new SemanticException("Invalid overloading or overriding for method '" + currentMethod.toString() + "' in class '" + currentClass.name + "'. Conflicts with method '" + otherMethod.toString() + "' in class '" + otherMethod.declaringClass.name + "'.");
                }
            }

            // check successful -> method declaration done
            currentMethod = null;
        }






        // --------------------- VARIABLES ---------------------

        // context aware
        public void declareVariable(String variableName, Type type) throws SemanticException {
            if (currentClass != null && currentMethod != null) { // in method -> parameter or local variable
                if (parsingParameters) {
                    declareMethodParameter(variableName, type);
                } else {
                    declareMethodLocal(variableName, type);
                }
            } else if (currentClass != null) { // in class -> class field
                declareClassField(variableName, type);
            } else {
                throw new SemanticException("Cannot declare a variable outside of a class.");
            }
        }

        private void declareClassField(String fieldName, Type type) throws SemanticException {
            // field logic
            if (currentClass.hasLocalField(fieldName)) {
                throw new SemanticException("Class field variable '" + fieldName + "' is defined more than once in class '" + currentClass.name + "'.");
            }

            // add
            VariableSymbol variableSymbol = new VariableSymbol(fieldName, currentClass, VariableSymbol.Kind.FIELD, type);
            currentClass.declareField(variableSymbol);
        }


        private void declareMethodParameter(String parameterName, Type type) throws SemanticException {
            declareMethodVariable(parameterName, type, VariableSymbol.Kind.PARAMETER);
        }

        private void declareMethodLocal(String localName, Type type) throws SemanticException {
            declareMethodVariable(localName, type, VariableSymbol.Kind.LOCAL);
        }

        private void declareMethodVariable(String variableName, Type type, VariableSymbol.Kind kind) throws SemanticException {
            // variable logic
            if (currentMethod.hasMethodVariable(variableName)) {
                throw new SemanticException("Variable '" + variableName + "' is defined more than once in method '" + currentMethod.name + "' of class '" + currentClass.name + "'.");
            }

            // add
            VariableSymbol variableSymbol = new VariableSymbol(variableName, currentMethod, kind, type);
            currentMethod.addVariable(variableSymbol);
        }





        // --------------------- BUILD ---------------------

        public SymbolTable build() throws RuntimeException {
            if (currentClass != null || currentMethod != null) {
                throw new RuntimeException("Error: Cannot build symbol table while still inside of a class or method.");
            }

            // check that every class type used in field/parameter/local declarations has its class declared
            // checking last to ensure that every class is declared
            for (ClassSymbol classSymbol : symbolTable.classes.values()) {
                // class fields
                for (VariableSymbol field : classSymbol.getLocalFields()) {
                    checkVariableType(field);
                }

                // methods
                for (MethodSymbol methodSymbol : classSymbol.getLocalMethods()) {
                    // return type
                    if (!typeExists(methodSymbol.returnType)) {
                        throw new SemanticException("Method return type '" + methodSymbol.returnType.getName() + "' for method '" + methodSymbol.toString() + "' is not defined");
                    }

                    // parameters
                    for (VariableSymbol parameter : methodSymbol.getParameters()) {
                        checkVariableType(parameter);
                    }

                    // locals
                    for (VariableSymbol local : methodSymbol.getLocals()) {
                        checkVariableType(local);
                    }
                }
            }

            return symbolTable;
        }

        private void checkVariableType(VariableSymbol variableSymbol) throws SemanticException {
            if (!typeExists(variableSymbol.type)) {
                String typeName = variableSymbol.type.getName();
                String varName = variableSymbol.name;
                String scopeName = variableSymbol.declaredScope.toString();

                String errorMessage = switch (variableSymbol.kind) {
                    case FIELD -> String.format("Unknown type '%s' for field '%s' in class '%s'.", typeName, varName, scopeName);
                    case PARAMETER -> {
                        String className = ((MethodSymbol)variableSymbol.declaredScope).declaringClass.toString();
                        yield String.format("Unknown type '%s' for parameter '%s' in method '%s' of class '%s'.", typeName, varName, scopeName, className);
                    }
                    case LOCAL -> {
                        String className = ((MethodSymbol)variableSymbol.declaredScope).declaringClass.toString();
                        yield String.format("Unknown type '%s' for local variable '%s' in method '%s' of class '%s'.", typeName, varName, scopeName, className);
                    }
                };

                throw new SemanticException(errorMessage);
            }
        }

        private boolean typeExists(Type type) {
            if (!type.isClassType()) return true; // primitives and array types always exist, check only for classes

            return symbolTable.hasClass(type.getName());
        }
    }





    // ---------------------
    // -- BUILDER HELPERS --
    // ---------------------
    // package private

    void declareClass(ClassSymbol classSymbol) {
        classes.put(classSymbol.name, classSymbol);
    }

    boolean isValidOverload(MethodSymbol method1, MethodSymbol method2) throws IllegalArgumentException {
        if (!Objects.equals(method1.name, method2.name)) { // must have same names to check overloading
            throw new IllegalArgumentException("Error: Comparing overloads for methods with different names.");
        }

        // different parameter size -> overload
        if (method1.getParameters().size() != method2.getParameters().size()) {
            return true;
        }

        // same size -> check parameters one by one to see if they are unrelated types
        Iterator<VariableSymbol> iter1 = method1.getParameters().iterator();
        Iterator<VariableSymbol> iter2 = method2.getParameters().iterator();
        while (iter1.hasNext() && iter2.hasNext()) {
            Type type1 = iter1.next().type;
            Type type2 = iter2.next().type;

            // if the types arent subtypes between each other then its a valid overload
            if (!isSubType(type1, type2) && !isSubType(type2, type1)) {
                return true;
            }
        }

        // didnt find at least one unrelated parameter pair -> not valid
        return false;
    }
}

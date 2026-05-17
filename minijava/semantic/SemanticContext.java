package semantic;

import semantic.exception.SemanticException;
import semantic.symbol.ClassSymbol;
import semantic.symbol.MethodSymbol;
import semantic.symbol.SymbolTable;
import semantic.symbol.VariableSymbol;
import semantic.type.Type;

import java.util.List;
import java.util.stream.Collectors;

// helper class to traverse the symbol table effectively
public class SemanticContext {

    private final SymbolTable symbolTable;
    private ClassSymbol currentClass;
    private MethodSymbol currentMethod;

    public SemanticContext(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }


    public SymbolTable getSymbolTable() {
        return symbolTable;
    }


    // the following enter/exit methods change the semantic context
    // used when entering/exiting a class/method declaration for the typechecking visitor so it has the correct context
    public void enterClass(String className) throws RuntimeException {
        if (currentClass != null) {
            throw new RuntimeException("Error: Cannot enter a new class when already in one.");
        }
        if (currentMethod != null) {
            throw new RuntimeException("Error: Cannot enter a new class when inside a method.");
        }

        currentClass = symbolTable.getClassOrThrow(className, () -> new RuntimeException("Error: Class '" + className + "' is not defined."));
    }

    public void exitClass() {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot exit class while not in one.");
        }
        if (currentMethod != null) {
            throw new RuntimeException("Error: Cannot exit class while still inside of a method.");
        }

        currentClass = null;
    }

    public void enterMethod(String methodName, List<Type> parameterTypes) throws RuntimeException {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot enter a method outside of a class.");
        }
        if (currentMethod != null) {
            throw new RuntimeException("Error: Cannot enter a new method when already in one.");
        }

        currentMethod = currentClass.getMethod(methodName, parameterTypes);
        if (currentMethod == null) {
            throw new RuntimeException("Error: Method '" + methodName + "' is not defined in class '" + currentClass.toString() + "'.");
        }
    }

    public void exitMethod() throws RuntimeException {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot exit method while not in a class.");
        }
        if (currentMethod == null) {
            throw new RuntimeException("Error: Cannot exit method while not in one.");
        }

        currentMethod = null;
    }

    public ClassSymbol getCurrentClass() {
        return currentClass;
    }

    public MethodSymbol getCurrentMethod() {
        return currentMethod;
    }







    // lookup based on the current semantic context
    public VariableSymbol lookupVariable(String variableName) {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot lookup a variable while not in a class.");
        }

        VariableSymbol variableSymbol = null;

        // if in method -> check method variables first
        if (currentMethod != null) {
            variableSymbol = currentMethod.getMethodVariable(variableName);
        }

        // if not found or not in a method -> check class fields recursively into parents as well
        if (variableSymbol == null) {
            variableSymbol = currentClass.getField(variableName);
        }

        // if still null then error
        if (variableSymbol == null) {
            throw new SemanticException("Variable '" + variableName + "' is used but not defined. " + encounterErrorMessage());
        }
        return variableSymbol;
    }

    // for method calls (e.g. this.foo() or obj.foo())
    // for this (current) class the keyword-string this is passed
    public MethodSymbol resolveMethodCall(String className, String methodName, List<Type> argumentTypes) {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot lookup a method while not in a class.");
        }

        if (className.equals("this")) className = currentClass.name;

        // get class symbol
        ClassSymbol classSymbol = symbolTable.getClass(className);
        if (classSymbol == null) {
            String args = argumentTypes.stream().map(Type::getName).collect(Collectors.joining(", "));
            throw new SemanticException("Class '" + className + "' is not defined for the method call '" + methodName + "(" + args + ")'. " + encounterErrorMessage());
        }

        // find the compatible method from the class
        MethodSymbol methodSymbol = classSymbol.resolveMethod(methodName, argumentTypes, symbolTable);

        // method not found
        if (methodSymbol == null) {
            throw new SemanticException("Method '" + methodName + "' with the given argument types cannot be resolved in class '" + className + "'. " + encounterErrorMessage());
        }

        return methodSymbol;
    }



    // right hand side type must be a subtype of the left hand side type
    // to allow (if its class types):
    // A = B (if B extends A)
    // A = A
    // but also:
    // int = int
    // and not:
    // int = boolean
    public boolean canAssign(Type leftType, Type rightType) {
        return symbolTable.isSubType(rightType, leftType);
    }


    // helper function for error messages
    public String encounterErrorMessage() {
        if (currentClass == null) {
            return "Encountered outside of a class.";
        }
        if (currentMethod == null) {
            return "Encountered in class '" + currentClass.toString() + "'.";
        }
        return "Encountered in method '" + currentMethod.toString() + "' of class '" + currentClass.toString() + "'.";
    }
}

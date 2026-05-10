package semantic;

import semantic.symbol.ClassSymbol;
import semantic.symbol.MethodSymbol;
import semantic.symbol.SymbolTable;
import semantic.type.Type;

import java.util.List;

// helper class to traverse the symbol table effectively
public class SemanticContext {

    private final SymbolTable symbolTable;
    private ClassSymbol currentClass;
    private MethodSymbol currentMethod;

    public SemanticContext(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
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







    // the following lookup based on the current semantic context
    public Type getVariableType(String variableName) {
        if (currentClass == null) {
            throw new RuntimeException("Error: Cannot lookup a variable while not in a class.");
        }

        return null;
    }
}

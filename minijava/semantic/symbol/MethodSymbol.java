package semantic.symbol;

import semantic.type.Type;

import java.util.HashMap;
import java.util.Map;

public class MethodSymbol extends Symbol{
    public final ClassSymbol declaringClass;
    public final Type returnType;

    private final Map<String, VariableSymbol> parameters = new HashMap<>();
    private final Map<String, VariableSymbol> locals = new HashMap<>();

    public MethodSymbol(ClassSymbol declaringClass, String methodName, Type returnType) {
        super(methodName);
        this.declaringClass = declaringClass;
        this.returnType = returnType;
    }

    // checks if a given variable name is in either the parameter or local variables
    // java does not allow the same names on parameters and locals
    public boolean hasVariable(String name) {
        return parameters.containsKey(name) || locals.containsKey(name);
    }


    // ---------------------
    // -- BUILDER HELPERS --
    // ---------------------
    // package private

    void addVariable(VariableSymbol variableSymbol) {
        if (variableSymbol.kind == VariableSymbol.Kind.PARAMETER) {
            addParameter(variableSymbol);
        } else if (variableSymbol.kind == VariableSymbol.Kind.LOCAL) {
            addLocal(variableSymbol);
        }
    }

    void addParameter(VariableSymbol variableSymbol) {
        parameters.put(variableSymbol.name, variableSymbol);
    }

    void addLocal(VariableSymbol variableSymbol) {
        locals.put(variableSymbol.name, variableSymbol);
    }
}

package semantic.symbol;

import semantic.type.Type;

import java.util.*;

public class MethodSymbol extends Symbol{
    public final ClassSymbol declaringClass;
    public final Type returnType;

    private final Map<String, VariableSymbol> parameters = new LinkedHashMap<>();
    private final Map<String, VariableSymbol> locals = new LinkedHashMap<>();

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

    // read only view of parameters in the order they were declared
    public Collection<VariableSymbol> getParameters() {
        return Collections.unmodifiableCollection(parameters.values());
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

    private void addParameter(VariableSymbol variableSymbol) {
        parameters.put(variableSymbol.name, variableSymbol);
    }

    private void addLocal(VariableSymbol variableSymbol) {
        locals.put(variableSymbol.name, variableSymbol);
    }
}

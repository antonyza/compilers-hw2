package semantic.symbol;

import semantic.type.Type;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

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


    // checks if this method overloads another method
    public boolean overloads(MethodSymbol otherMethod) {
        if (!Objects.equals(this.name, otherMethod.name)) { // must have same method name
            return false;
        }

        if (parameters.size() != otherMethod.parameters.size()) { // different parameter size -> always overload
            return true;
        }

        // check parameters one by one to see if they are completely different types
        Iterator<VariableSymbol> thisIter = this.parameters.values().iterator();
        Iterator<VariableSymbol> otherIter = otherMethod.parameters.values().iterator();
        while (thisIter.hasNext() && otherIter.hasNext()) {
            VariableSymbol thisParam = thisIter.next();
            VariableSymbol otherParam = otherIter.next();


        }

        return false;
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

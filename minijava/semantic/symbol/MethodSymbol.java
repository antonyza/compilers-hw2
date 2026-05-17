package semantic.symbol;

import semantic.type.Type;

import java.util.*;
import java.util.stream.Collectors;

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



    // --------------- methods ---------------

    public boolean overrides(MethodSymbol otherMethod) {
        // names must match
        if (!this.name.equals(otherMethod.name)){
            return false;
        }

        // return types must match exactly
        if (!this.returnType.isExactly(otherMethod.returnType)){
            return false;
        }

        // parameter count must match
        if (this.getParameters().size() != otherMethod.getParameters().size()) {
            return false;
        }

        // parameter types must match exactly one by one
        Iterator<VariableSymbol> thisIter = this.getParameters().iterator();
        Iterator<VariableSymbol> otherIter = otherMethod.getParameters().iterator();
        while (thisIter.hasNext() && otherIter.hasNext()) {
            Type thisType = thisIter.next().type;
            Type otherType = otherIter.next().type;

            if (!thisType.isExactly(otherType)) {
                return false;
            }
        }

        // methods match so finally this method's class must be inheriting from the other method's class (is a child)
        return this.declaringClass.isChildOf(otherMethod.declaringClass);
    }




    // --------------- variables ---------------


    // checks if a given variable name is in either the method's parameter or local variables
    // java does not allow the same names on parameters and locals
    public boolean hasMethodVariable(String name) {
        return parameters.containsKey(name) || locals.containsKey(name);
    }
    public VariableSymbol getMethodVariable(String variableName) {
        if (parameters.containsKey(variableName)) {
            return parameters.get(variableName);
        }
        if (locals.containsKey(variableName)) {
            return locals.get(variableName);
        }
        return null;
    }



    // read only view of parameters in the order they were declared
    public Collection<VariableSymbol> getParameters() {
        return Collections.unmodifiableCollection(parameters.values());
    }

    public Collection<VariableSymbol> getLocals() {
        return Collections.unmodifiableCollection(locals.values());
    }



    @Override
    public String toString() {
        String params = parameters.values().stream().map(param -> param.type.getName()).collect(Collectors.joining(", "));
        return returnType.getName() + " " + name + "(" + params + ")";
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

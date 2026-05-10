package semantic.symbol;

import semantic.type.Type;

public class VariableSymbol extends Symbol{
    public final Symbol declaredScope; // class symbol or method symbol only
    public final Kind kind;
    public final Type type;

    // where was the variable declared
    public enum Kind {
        FIELD, // class
        PARAMETER, // method's parameters
        LOCAL // local to method body
    }

    public VariableSymbol(String variableName, Symbol declaredScope, Kind kind, Type type) {
        super(variableName);
        this.declaredScope = declaredScope;
        this.kind = kind;
        this.type = type;
    }

    @Override
    public String toString() {
        return type.getName() + " " + name;
    }
}

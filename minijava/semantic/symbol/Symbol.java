package semantic.symbol;

public abstract class Symbol {
    public final String name;

    protected Symbol(String name) {
        this.name = name;
    }

    public abstract String toString();
}
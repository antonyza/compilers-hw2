package semantic.type;

public class ClassType implements Type {
    private final String className;

    public ClassType(String className) {
        this.className = className;
    }

    @Override
    public String getName() {
        return className;
    }

    @Override
    public boolean isClassType() {
        return true;
    }
}

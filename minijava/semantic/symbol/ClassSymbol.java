package semantic.symbol;

import java.util.*;

public class ClassSymbol extends Symbol{
    public final ClassSymbol parent; // nullable (if not extending)

    // contains fields and methods of this class only, inherited fields and methods can be obtained via the parent chain
    private final Map<String, VariableSymbol> fields = new LinkedHashMap<>();
    private final Map<String, List<MethodSymbol>> methods = new LinkedHashMap<>(); // contains overloaded methods (one method name may point to multiple methods)

    public ClassSymbol(String className, ClassSymbol parent) {
        super(className);
        this.parent = parent;
    }




    // checks if this class is a child of another class in the entire class hierarchy
    public boolean isChildOf(ClassSymbol otherClass) {
        ClassSymbol currentClass = this.parent;
        while (currentClass != null) {
            if (currentClass.name.equals(otherClass.name)) {
                return true;
            }
            currentClass = currentClass.parent;
        }
        return false;
    }

    // checks fields only in this class (not parent classes)
    public boolean hasLocalField(String fieldName) {
        return fields.containsKey(fieldName);
    }

    // checks on inherited fields from parents as well
    public boolean hasField(String fieldName) {
        return hasLocalField(fieldName) || (parent != null && parent.hasField(fieldName));
    }

    // read-only view of all methods with a given name
    // searches inherited methods from the parents as well
    public List<MethodSymbol> getAllMethodsWithName(String methodName) {
        List<MethodSymbol> methodList = new ArrayList<>();
        if (methods.containsKey(methodName)) {
            methodList.addAll(methods.get(methodName));
        }

        if (parent != null) {
            methodList.addAll(parent.getAllMethodsWithName(methodName));
        }

        return Collections.unmodifiableList(methodList);
    }












    // ---------------------
    // -- BUILDER HELPERS --
    // ---------------------
    // package private

    void declareField(VariableSymbol variableSymbol) {
        fields.put(variableSymbol.name, variableSymbol);
    }

    void declareMethod(MethodSymbol methodSymbol) {
        // method name not declared yet -> empty list -> init the list
        methods.putIfAbsent(methodSymbol.name, new ArrayList<>());

        // add method
        methods.get(methodSymbol.name).add(methodSymbol);
    }
}

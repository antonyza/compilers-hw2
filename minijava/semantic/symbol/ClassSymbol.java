package semantic.symbol;

import semantic.type.Type;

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


    // --------------- classes ---------------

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






    // --------------- fields ---------------

    // checks fields only in this class (not parent classes)
    public boolean hasLocalField(String fieldName) {
        return fields.containsKey(fieldName);
    }
    public Collection<VariableSymbol> getLocalFields() {
        return Collections.unmodifiableCollection(fields.values());
    }
    public VariableSymbol getLocalField(String fieldName) {
        return fields.get(fieldName);
    }



    // checks on inherited fields from parents as well
    public boolean hasField(String fieldName) {
        return hasLocalField(fieldName) || (parent != null && parent.hasField(fieldName));
    }
    public VariableSymbol getField(String fieldName) {
        // check local fields first
        VariableSymbol variableSymbol = getLocalField(fieldName);
        if (variableSymbol != null) {
            return variableSymbol;
        }

        // check parent classes
        if (parent != null) {
            return parent.getField(fieldName);
        }

        // not found
        return null;
    }







    // --------------- methods ---------------

    // read only view of all local methods in this class (not parent classes)
    public Collection<MethodSymbol> getLocalMethods() {
        return methods.values().stream().flatMap(Collection::stream).toList();
    }


    // read-only view of all methods with a given name
    // searches inherited methods from the parents as well (all non-static/main parent methods)
    // order in the collection will be: order of declaration in this class -> order of declaration in parent class -> ... grandparent class etc...
    public Collection<MethodSymbol> getAllMethodsWithName(String methodName) {
        List<MethodSymbol> methodList = new ArrayList<>();
        if (methods.containsKey(methodName)) {
            methodList.addAll(methods.get(methodName));
        }

        if (parent != null) {
            for (MethodSymbol parentMethod : parent.getAllMethodsWithName(methodName)) {
                if (!parentMethod.isStatic) {
                    methodList.add(parentMethod);
                }
            }
        }

        return Collections.unmodifiableCollection(methodList);
    }


    // checks exact type match (class declarations only)
    public MethodSymbol getMethod(String methodName, List<Type> parameterTypes) {
        for (MethodSymbol methodSymbol : getAllMethodsWithName(methodName)) {
            if (methodSymbol.hasExactParameters(parameterTypes)){
                return methodSymbol;
            }
        }
        return null; // not found
    }


    // checks if argument - declared parameter types are compatible (subtypes) as well (method calls)
    public MethodSymbol resolveMethod(String methodName, List<Type> argumentTypes, SymbolTable symbolTable) {
        for (MethodSymbol methodSymbol : getAllMethodsWithName(methodName)) {
            if (methodSymbol.hasCompatibleParameters(argumentTypes, symbolTable)){
                return methodSymbol;
            }
        }
        return null; // not found
    }



    @Override
    public String toString() {
        String extendsString = "";
        if (parent != null) {
            extendsString = " extends " + parent.name;
        }
        return name + extendsString;
    }














    // ---------------------
    // -- BUILDER HELPERS --
    // ---------------------
    // package private

    void declareField(VariableSymbol variableSymbol) {
        fields.put(variableSymbol.name, variableSymbol);
    }

    void declareMethod(MethodSymbol methodSymbol) {
        // if method name is not declared yet -> init the list
        methods.putIfAbsent(methodSymbol.name, new ArrayList<>());

        // add to list now
        methods.get(methodSymbol.name).add(methodSymbol);
    }
}

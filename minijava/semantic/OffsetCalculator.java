package semantic;

import semantic.symbol.ClassSymbol;
import semantic.symbol.MethodSymbol;
import semantic.symbol.SymbolTable;
import semantic.symbol.VariableSymbol;
import semantic.type.Type;
import semantic.type.Types;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class OffsetCalculator {

    private final SymbolTable symbolTable;

    // storing for each class where its field/method offsets ended
    // needed such that child classes can continue their offsets from where their parent ended
    private final Map<ClassSymbol, Integer> classFieldOffsets = new HashMap<>();
    private final Map<ClassSymbol, Integer> classMethodOffsets = new HashMap<>();

    public OffsetCalculator(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }



    public void printOffsets() {
        boolean isFirstPrinted = false;
        for (ClassSymbol classSymbol : symbolTable.getClasses()) {
            if (isMainClass(classSymbol)) { // no offsets for the main class
                continue;
            }

            if (isFirstPrinted) { // newline between classes
                System.out.println();
            }

            printOffsetsForClass(classSymbol);
            isFirstPrinted = true;
        }
    }


    // the class containing the public static void main method is the only class with only one method which is also the only void method
    private boolean isMainClass(ClassSymbol classSymbol) {
        Collection<MethodSymbol> methods = classSymbol.getLocalMethods();
        if (methods.size() != 1) return false;

        MethodSymbol methodSymbol = methods.iterator().next();
        return methodSymbol.returnType.isExactly(Types.VOID) && methodSymbol.name.equals("main");
    }


    private void printOffsetsForClass(ClassSymbol classSymbol) {
        String className = classSymbol.name;

        String header = "----------- Class " + className + " -----------";
        System.out.println(header);

        // parent classes must always be written before the child class so the parent offsets will have already been calculated (symbolTable.getClasses() returns the classes in order of declaration)
        // so if this class has a parent then we continue the offsets from where the parent stopped, else starting from 0
        int currentFieldOffset = 0;
        int currentMethodOffset = 0;
        if (classSymbol.parent != null) {
            currentFieldOffset = classFieldOffsets.get(classSymbol.parent);
            currentMethodOffset = classMethodOffsets.get(classSymbol.parent);

        }


        // (local) field offsets
        System.out.println("--- Fields ---");
        for (VariableSymbol field : classSymbol.getLocalFields()) {
            System.out.println(className + "." + field.name + " : " + currentFieldOffset);
            currentFieldOffset += getTypeSize(field.type);
        }
        classFieldOffsets.put(classSymbol, currentFieldOffset); // saving for child classes if they exist


        // (local) method offsets
        System.out.println("--- Methods ---");
        for (MethodSymbol method : classSymbol.getLocalMethods()) {
            if (isOverride(method, classSymbol.parent)) { // no new method offset for overridden methods
                continue;
            }

            System.out.println(className + "." + method.toStringNoType() + " : " + currentMethodOffset);
            currentMethodOffset += 8;
        }
        classMethodOffsets.put(classSymbol, currentMethodOffset); // saving for child classes if they exist

        System.out.println("-".repeat(header.length()));
    }



    private int getTypeSize(Type type) {
        if (type.isExactly(Types.INT)) {
            return 4;
        } else if (type.isExactly(Types.BOOLEAN)) {
            return 1;
        } else {
            return 8;
        }
    }

    // check if a given method overrides a method from the parent class (if theres a parent)
    private boolean isOverride(MethodSymbol methodSymbol, ClassSymbol parent) {
        if (parent == null) return false;

        // searching all methods with the same name from the parent and above
        for (MethodSymbol parentMethod : parent.getAllMethodsWithName(methodSymbol.name)) {
            if (methodSymbol.overrides(parentMethod)) {
                return true;
            }
        }

        return false;
    }
}

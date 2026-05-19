package semantic;

import semantic.symbol.ClassSymbol;
import semantic.symbol.MethodSymbol;
import semantic.symbol.SymbolTable;
import semantic.type.Types;

public class OffsetCalculator {

    private final SymbolTable symbolTable;

    public OffsetCalculator(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public void printOffsets() {
        System.out.println("---- Offsets: ----");

        for (ClassSymbol classSymbol : symbolTable.getClasses()) {
            if (isMainClass(classSymbol)) { // no offsets for the main class
                continue;
            }

            printOffsetsForClass(classSymbol);
        }
    }


    // the class containing the public static void main method is the only class with one method which is also the only void method
    private boolean isMainClass(ClassSymbol classSymbol) {
        if (classSymbol.getLocalMethods().size() != 1) return false;

        MethodSymbol methodSymbol = classSymbol.getLocalMethods().iterator().next();
        return methodSymbol.returnType.isExactly(Types.VOID) && methodSymbol.name.equals("main");
    }


    private void printOffsetsForClass(ClassSymbol classSymbol) {

    }
}

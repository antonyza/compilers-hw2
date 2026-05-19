import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import myvisitor.SymbolTableVisitor;
import myvisitor.TypeCheckingVisitor;
import semantic.OffsetCalculator;
import semantic.SemanticContext;
import semantic.exception.SemanticException;
import semantic.symbol.SymbolTable;
import syntaxtree.*;

public class Main {
    public static void main(String[] args) throws Exception {
        if(args.length < 1){
            System.err.println("Usage: java Main [file1] [file2] ... [fileN]");
            System.exit(1);
        }



        for (String filePath : args) {
            System.out.println("----------------------------------------");
            System.out.println("Checking file: " + filePath);

            try (FileInputStream fis = new FileInputStream(filePath)) {

                // Parsing
                MiniJavaParser parser = new MiniJavaParser(fis);
                Goal root = parser.Goal();

                System.out.println("Program parsed successfully.");


                // Symbol Table
                SymbolTableVisitor symbolTableVisitor = new SymbolTableVisitor();
                SymbolTable.Builder builder = new SymbolTable.Builder();
                root.accept(symbolTableVisitor, builder);
                SymbolTable symbolTable = builder.build();

                System.out.println("Symbol table created successfully.");


                // Type Checking
                SemanticContext context = new SemanticContext(symbolTable);
                TypeCheckingVisitor typeChecker = new TypeCheckingVisitor();
                root.accept(typeChecker, context);

                System.out.println("Program type checked successfully.");


                // Offsets
                System.out.println("\n---- Offsets: ----");
                OffsetCalculator offsetCalculator = new OffsetCalculator(symbolTable);
                offsetCalculator.printOffsets();

            } catch(ParseException ex){
                System.err.println("Parse error: " + ex.getMessage());
            } catch(FileNotFoundException ex){
                System.err.println("Filesystem error: " + ex.getMessage());
            } catch (SemanticException e) {
                System.err.println("Semantic Error: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        System.out.println("----------------------------------------");
    }
}
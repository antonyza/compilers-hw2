import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import myvisitor.SymbolTableVisitor;
import semantic.exception.SemanticException;
import semantic.symbol.SymbolTable;
import syntaxtree.*;

public class Main {
    public static void main(String[] args) throws Exception {
        if(args.length != 1){
            System.err.println("Usage: java Main <inputFile>");
            System.exit(1);
        }



        FileInputStream fis = null;
        try{
            fis = new FileInputStream(args[0]);

            // parsing
            MiniJavaParser parser = new MiniJavaParser(fis);
            Goal root = parser.Goal();

            System.out.println("Program parsed successfully.");


            // symbol table visitor
            // passing the builder for the visitor to build the symbol table and finalize it after it returns
            SymbolTableVisitor symbolTableVisitor = new SymbolTableVisitor();

            SymbolTable.Builder builder = new SymbolTable.Builder();
            root.accept(symbolTableVisitor, builder);
            SymbolTable symbolTable = builder.build();

            System.out.println("Symbol table created successfully.");


            // type checking visitor
        }
        catch(ParseException ex){
            System.err.println("Parse error: " + ex.getMessage());
        }
        catch(FileNotFoundException ex){
            System.err.println("Filesystem error: " + ex.getMessage());
        }
        catch(SemanticException ex){
            System.err.println("Semantic error: " + ex.getMessage());
        }
        finally{
            try{
                if(fis != null) fis.close();
            }
            catch(IOException ex){
                System.err.println(ex.getMessage());
            }
        }
    }
}
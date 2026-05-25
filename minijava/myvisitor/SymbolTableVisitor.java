package myvisitor;

import semantic.symbol.SymbolTable;
import semantic.type.Types;
import syntaxtree.*;
import visitor.*;

// only checking nodes that contain declarations (classes, class fields, methods, method parameters and method local variables)
public class SymbolTableVisitor extends GJVoidDepthFirst<SymbolTable.Builder>{

    private final TypeVisitor typeVisitor = new TypeVisitor(); // converts syntaxtree types to semantic types

    /**
     * f0 -> "class"
     * f1 -> Identifier()
     * f2 -> "{"
     * f3 -> "public"
     * f4 -> "static"
     * f5 -> "void"
     * f6 -> "main"
     * f7 -> "("
     * f8 -> "String"
     * f9 -> "["
     * f10 -> "]"
     * f11 -> Identifier()
     * f12 -> ")"
     * f13 -> "{"
     * f14 -> ( VarDeclaration() )*
     * f15 -> ( Statement() )*
     * f16 -> "}"
     * f17 -> "}"
     */
    @Override
    public void visit(MainClass n, SymbolTable.Builder builder) throws Exception {
        String className = n.f1.f0.tokenImage;
        String mainArgsName = n.f11.f0.tokenImage;

        builder.enterClass(className, null);
        builder.enterMethod(n.f6.tokenImage, Types.VOID, true);

        // main method parameters
        builder.startParsingParameters();
        builder.declareVariable(mainArgsName, Types.STRING_ARRAY);
        builder.stopParsingParameters();

        // main method locals
        n.f14.accept(this, builder);

        builder.exitMethod();
        builder.exitClass();
    }


    /**
     * f0 -> "class"
     * f1 -> Identifier()
     * f2 -> "{"
     * f3 -> ( VarDeclaration() )*
     * f4 -> ( MethodDeclaration() )*
     * f5 -> "}"
     */
    @Override
    public void visit(ClassDeclaration n, SymbolTable.Builder builder) throws Exception {
        String className = n.f1.f0.tokenImage;
        builder.enterClass(className, null);

        n.f3.accept(this, builder);
        n.f4.accept(this, builder);

        builder.exitClass();
    }

    /**
     * f0 -> "class"
     * f1 -> Identifier()
     * f2 -> "extends"
     * f3 -> Identifier()
     * f4 -> "{"
     * f5 -> ( VarDeclaration() )*
     * f6 -> ( MethodDeclaration() )*
     * f7 -> "}"
     */
    @Override
    public void visit(ClassExtendsDeclaration n, SymbolTable.Builder builder) throws Exception {
        String className = n.f1.f0.tokenImage;
        String parentName = n.f3.f0.tokenImage;

        builder.enterClass(className, parentName);

        n.f5.accept(this, builder);
        n.f6.accept(this, builder);

        builder.exitClass();
    }

    /**
     * f0 -> Type()
     * f1 -> Identifier()
     * f2 -> ";"
     */
    @Override
    public void visit(VarDeclaration n, SymbolTable.Builder builder) throws Exception {
        String varName = n.f1.f0.tokenImage;
        semantic.type.Type varType = n.f0.accept(typeVisitor);

        builder.declareVariable(varName, varType);
    }

    /**
     * f0 -> "public"
     * f1 -> Type()
     * f2 -> Identifier()
     * f3 -> "("
     * f4 -> ( FormalParameterList() )?
     * f5 -> ")"
     * f6 -> "{"
     * f7 -> ( VarDeclaration() )*
     * f8 -> ( Statement() )*
     * f9 -> "return"
     * f10 -> Expression()
     * f11 -> ";"
     * f12 -> "}"
     */
    @Override
    public void visit(MethodDeclaration n, SymbolTable.Builder builder) throws Exception {
        String methodName = n.f2.f0.tokenImage;
        semantic.type.Type returnType = n.f1.accept(typeVisitor);

        builder.enterMethod(methodName, returnType);

        n.f4.accept(this, builder); // parameters
        n.f7.accept(this, builder); // locals

        builder.exitMethod();
    }

    /**
     * f0 -> FormalParameter()
     * f1 -> FormalParameterTail()
     */
    @Override
    public void visit(FormalParameterList n, SymbolTable.Builder builder) throws Exception {
        builder.startParsingParameters();

        n.f0.accept(this, builder);
        n.f1.accept(this, builder);

        builder.stopParsingParameters();
    }

    /**
     * f0 -> Type()
     * f1 -> Identifier()
     */
    @Override
    public void visit(FormalParameter n, SymbolTable.Builder builder) throws Exception {
        String parameterName = n.f1.f0.tokenImage;
        semantic.type.Type parameterType = n.f0.accept(typeVisitor);

        builder.declareVariable(parameterName, parameterType);
    }
}
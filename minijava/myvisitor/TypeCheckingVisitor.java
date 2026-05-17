package myvisitor;

import semantic.SemanticContext;
import semantic.exception.SemanticException;
import semantic.symbol.VariableSymbol;
import semantic.type.IntType;
import semantic.type.StringArrayType;
import semantic.type.Type;
import semantic.type.Types;
import syntaxtree.*;
import visitor.GJDepthFirst;

import java.util.LinkedList;
import java.util.List;

public class TypeCheckingVisitor extends GJDepthFirst<Type, SemanticContext> {

    private final TypeVisitor typeVisitor = new TypeVisitor();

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
    public Type visit(MainClass n, SemanticContext context) throws Exception {
        context.enterClass(n.f1.f0.tokenImage);
        context.enterMethod(n.f6.tokenImage, List.of(Types.STRING_ARRAY));

        n.f15.accept(this, context); // statement check

        context.exitMethod();
        context.exitClass();
        return null;
    }


    /**
     * f0 -> "class"
     * f1 -> Identifier()
     * f2 -> "{"
     * f3 -> ( VarDeclaration() )*
     * f4 -> ( MethodDeclaration() )*
     * f5 -> "}"
     */
    public Type visit(ClassDeclaration n, SemanticContext context) throws Exception {
        context.enterClass(n.f1.f0.tokenImage);

        n.f4.accept(this, context); // method statements checking

        context.exitClass();
        return null;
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
    public Type visit(ClassExtendsDeclaration n, SemanticContext context) throws Exception {
        context.enterClass(n.f1.f0.tokenImage);

        n.f6.accept(this, context); // method statements checking

        context.exitClass();
        return null;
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
    public Type visit(MethodDeclaration n, SemanticContext context) throws Exception {

        // get all parameter types if present
        List<Type> parameterTypes = new LinkedList<>();
        if (n.f4.present()) {
            parameterTypes = extractParameterTypes((FormalParameterList) n.f4.node);
        }

        // enter the method now
        context.enterMethod(n.f2.f0.tokenImage, parameterTypes);


        n.f8.accept(this, context); // method body statements
        n.f10.accept(this, context); // return expression

        context.exitMethod();
        return null;
    }
    private List<Type> extractParameterTypes(FormalParameterList parameterList) throws Exception {
        List<Type> parameterTypes = new LinkedList<>();

        // add first parameter
        Type parameterType = parameterList.f0.f0.accept(typeVisitor);
        parameterTypes.add(parameterType);

        // then the rest from the tail
        FormalParameterTail tail = parameterList.f1;
        if (tail.f0.present()) {
            for (int i = 0; i < tail.f0.size(); i++) {
                FormalParameterTerm term = (FormalParameterTerm) tail.f0.elementAt(i);
                parameterType = term.f1.f0.accept(typeVisitor);
                parameterTypes.add(parameterType);
            }
        }

        return parameterTypes;
    }



    /**
     * f0 -> Identifier()
     * f1 -> "="
     * f2 -> Expression()
     * f3 -> ";"
     */
    public Type visit(AssignmentStatement n, SemanticContext context) throws Exception {

        VariableSymbol identifier = context.lookupVariable(n.f0.f0.tokenImage); // exception if not found
        Type expressionType = n.f2.accept(this, context);

        // compatible types?
        if (!context.canAssign(identifier.type,  expressionType)) {
            throw new SemanticException("Cannot assign expression of type '" + expressionType.getName() + "' to identifier '" + identifier.toString() + "' of type '" + identifier.type.getName() + "'. " + context.encounterErrorMessage());
        }

        return null; // statements dont return anything
    }

    /**
     * f0 -> Identifier()
     * f1 -> "["
     * f2 -> Expression()
     * f3 -> "]"
     * f4 -> "="
     * f5 -> Expression()
     * f6 -> ";"
     */
    public Type visit(ArrayAssignmentStatement n, SemanticContext context) throws Exception {
        // is the identifier of array type?
        VariableSymbol identifier = context.lookupVariable(n.f0.f0.tokenImage); // exception if not found
        if (!identifier.type.isArrayType()){
            throw new SemanticException("Identifier '" + identifier.toString() + "' of type '" + identifier.type.getName() + "' cannot be used as an array. " + context.encounterErrorMessage());
        }

        // is expression type inside the brackets an integer?
        Type bracketsExpressionType = n.f2.accept(this, context);
        if (!bracketsExpressionType.isExactly(Types.INT)){
            throw new SemanticException("Index in array '" + identifier.toString() + "' is of type '" + bracketsExpressionType.getName() + "'; expected integer type. " + context.encounterErrorMessage());
        }

        // is assignment expression an int as well? (we only have int arrays)
        Type assignExpressionType = n.f5.accept(this, context);
        if (!assignExpressionType.isExactly(Types.INT)) {
            throw new SemanticException("Cannot assign type '" + assignExpressionType.getName() + "' to an element of array '" + identifier.name + "'. " + context.encounterErrorMessage());
        }

        return null;
    }

    /**
     * f0 -> "if"
     * f1 -> "("
     * f2 -> Expression()
     * f3 -> ")"
     * f4 -> Statement()
     * f5 -> "else"
     * f6 -> Statement()
     */
    public R visit(IfStatement n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        n.f4.accept(this, argu);
        n.f5.accept(this, argu);
        n.f6.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> "while"
     * f1 -> "("
     * f2 -> Expression()
     * f3 -> ")"
     * f4 -> Statement()
     */
    public R visit(WhileStatement n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        n.f4.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> "System.out.println"
     * f1 -> "("
     * f2 -> Expression()
     * f3 -> ")"
     * f4 -> ";"
     */
    public R visit(PrintStatement n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        n.f4.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> AndExpression()
     *       | CompareExpression()
     *       | PlusExpression()
     *       | MinusExpression()
     *       | TimesExpression()
     *       | ArrayLookup()
     *       | ArrayLength()
     *       | MessageSend()
     *       | Clause()
     */
    public R visit(Expression n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> Clause()
     * f1 -> "&&"
     * f2 -> Clause()
     */
    public R visit(AndExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "<"
     * f2 -> PrimaryExpression()
     */
    public R visit(CompareExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "+"
     * f2 -> PrimaryExpression()
     */
    public R visit(PlusExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "-"
     * f2 -> PrimaryExpression()
     */
    public R visit(MinusExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "*"
     * f2 -> PrimaryExpression()
     */
    public R visit(TimesExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "["
     * f2 -> PrimaryExpression()
     * f3 -> "]"
     */
    public R visit(ArrayLookup n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "."
     * f2 -> "length"
     */
    public R visit(ArrayLength n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "."
     * f2 -> Identifier()
     * f3 -> "("
     * f4 -> ( ExpressionList() )?
     * f5 -> ")"
     */
    public R visit(MessageSend n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        n.f4.accept(this, argu);
        n.f5.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> Expression()
     * f1 -> ExpressionTail()
     */
    public R visit(ExpressionList n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> ( ExpressionTerm() )*
     */
    public R visit(ExpressionTail n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> ","
     * f1 -> Expression()
     */
    public R visit(ExpressionTerm n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> NotExpression()
     *       | PrimaryExpression()
     */
    public R visit(Clause n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> IntegerLiteral()
     *       | TrueLiteral()
     *       | FalseLiteral()
     *       | Identifier()
     *       | ThisExpression()
     *       | ArrayAllocationExpression()
     *       | AllocationExpression()
     *       | BracketExpression()
     */
    public R visit(PrimaryExpression n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> <INTEGER_LITERAL>
     */
    public R visit(IntegerLiteral n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> "true"
     */
    public R visit(TrueLiteral n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> "false"
     */
    public R visit(FalseLiteral n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> <IDENTIFIER>
     */
    public R visit(Identifier n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> "this"
     */
    public R visit(ThisExpression n, A argu) throws Exception {
        return n.f0.accept(this, argu);
    }

    /**
     * f0 -> "new"
     * f1 -> "int"
     * f2 -> "["
     * f3 -> Expression()
     * f4 -> "]"
     */
    public R visit(ArrayAllocationExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        n.f4.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> "new"
     * f1 -> Identifier()
     * f2 -> "("
     * f3 -> ")"
     */
    public R visit(AllocationExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        n.f3.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> "!"
     * f1 -> Clause()
     */
    public R visit(NotExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        return _ret;
    }

    /**
     * f0 -> "("
     * f1 -> Expression()
     * f2 -> ")"
     */
    public R visit(BracketExpression n, A argu) throws Exception {
        R _ret=null;
        n.f0.accept(this, argu);
        n.f1.accept(this, argu);
        n.f2.accept(this, argu);
        return _ret;
    }
}

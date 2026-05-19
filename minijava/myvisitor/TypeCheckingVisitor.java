package myvisitor;

import semantic.SemanticContext;
import semantic.exception.SemanticException;
import semantic.symbol.ClassSymbol;
import semantic.type.Type;
import semantic.type.Types;
import syntaxtree.*;
import visitor.GJDepthFirst;

import java.util.ArrayList;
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
    @Override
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
    @Override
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
    @Override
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
    @Override
    public Type visit(MethodDeclaration n, SemanticContext context) throws Exception {

        Type declaredReturnType = n.f1.accept(typeVisitor);
        String methodName = n.f2.f0.tokenImage;

        // get all parameter types if present
        List<Type> parameterTypes = new LinkedList<>();
        if (n.f4.present()) {
            parameterTypes = extractParameterTypes((FormalParameterList) n.f4.node);
        }

        // enter the method now
        context.enterMethod(methodName, parameterTypes);



        // method body statements
        n.f8.accept(this, context);

        // return expression
        Type expressionReturnType = n.f10.accept(this, context);

        // compatible return type and expression? (return expression type must be a subtype of method's declared return type)
        if (!context.canAssign(declaredReturnType, expressionReturnType)) {
            throw new SemanticException("Method '" + context.getCurrentMethod().toString() + "' expects a return type of '" + declaredReturnType.getName() + "' but returned type '" + expressionReturnType.getName() + "'. " + context.encounterErrorMessage());
        }



        context.exitMethod();
        return null;
    }
    private List<Type> extractParameterTypes(FormalParameterList parameterList) throws Exception {
        List<Type> parameterTypes = new ArrayList<>();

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
    @Override
    public Type visit(AssignmentStatement n, SemanticContext context) throws Exception {

        Type identifierType = n.f0.accept(this, context);
        String identifierName = n.f0.f0.tokenImage;
        Type expressionType = n.f2.accept(this, context);

        // compatible types?
        if (!context.canAssign(identifierType,  expressionType)) {
            throw new SemanticException("Cannot assign expression of type '" + expressionType.getName() + "' to identifier '" + identifierName + "' of type '" + identifierType.getName() + "'. " + context.encounterErrorMessage());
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
    @Override
    public Type visit(ArrayAssignmentStatement n, SemanticContext context) throws Exception {
        // is the identifier of array type?
        Type identifierType = n.f0.accept(this, context);
        String identifierName = n.f0.f0.tokenImage;
        if (!identifierType.isArrayType()){
            throw new SemanticException("Identifier '" + identifierName + "' of type '" + identifierType.getName() + "' cannot be used as an array. " + context.encounterErrorMessage());
        }

        // is expression type inside the brackets an integer?
        Type bracketsExpressionType = n.f2.accept(this, context);
        if (!bracketsExpressionType.isExactly(Types.INT)){
            throw new SemanticException("Index in array '" + identifierName + "' is of type '" + bracketsExpressionType.getName() + "'; expected 'int''. " + context.encounterErrorMessage());
        }

        // is assignment expression an int as well? (we only have int arrays)
        Type assignExpressionType = n.f5.accept(this, context);
        if (!assignExpressionType.isExactly(Types.INT)) {
            throw new SemanticException("Cannot assign type '" + assignExpressionType.getName() + "' to elements of array '" + identifierName + "' of type '" + identifierType.getName() + "'. " + context.encounterErrorMessage());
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
    @Override
    public Type visit(IfStatement n, SemanticContext context) throws Exception {

        // is the condition expression of boolean type?
        Type conditionExpression = n.f2.accept(this, context);
        if (!conditionExpression.isExactly(Types.BOOLEAN)) {
            throw new SemanticException("Condition expression of if statement must be of type 'boolean'. " + context.encounterErrorMessage());
        }

        // visit then and else statements
        n.f4.accept(this, context);
        n.f6.accept(this, context);

        return null;
    }

    /**
     * f0 -> "while"
     * f1 -> "("
     * f2 -> Expression()
     * f3 -> ")"
     * f4 -> Statement()
     */
    @Override
    public Type visit(WhileStatement n, SemanticContext context) throws Exception {

        // is the condition expression of boolean type?
        Type conditionExpression = n.f2.accept(this, context);
        if (!conditionExpression.isExactly(Types.BOOLEAN)) {
            throw new SemanticException("Condition expression of while statement must be of type 'boolean'. " + context.encounterErrorMessage());
        }

        // visit statements
        n.f4.accept(this, context);

        return null;
    }

    /**
     * f0 -> "System.out.println"
     * f1 -> "("
     * f2 -> Expression()
     * f3 -> ")"
     * f4 -> ";"
     */
    @Override
    public Type visit(PrintStatement n, SemanticContext context) throws Exception {

        // is print expression of int type?
        Type printExpression = n.f2.accept(this, context);
        if (!printExpression.isExactly(Types.INT)) {
            throw new SemanticException("Print expression must be of type 'int'; got '" + printExpression.getName() + "'. " + context.encounterErrorMessage());
        }
        return null;
    }


    /**
     * f0 -> Clause()
     * f1 -> "&&"
     * f2 -> Clause()
     */
    @Override
    public Type visit(AndExpression n, SemanticContext context) throws Exception {
        // clause types must be booleans
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        if (!left.isExactly(Types.BOOLEAN)) {
            throw new SemanticException("The left operand of '&&' must be of type 'boolean'; got '" + left.getName() + "'. " + context.encounterErrorMessage());
        }

        if (!right.isExactly(Types.BOOLEAN)) {
            throw new SemanticException("The right operand of '&&' must be of type 'boolean'; got found '" + right.getName() + "'. " + context.encounterErrorMessage());
        }

        return Types.BOOLEAN;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "<"
     * f2 -> PrimaryExpression()
     */
    @Override
    public Type visit(CompareExpression n, SemanticContext context) throws Exception {
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        checkBinaryIntegerExpression(left, right, "<", context);
        return Types.BOOLEAN;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "+"
     * f2 -> PrimaryExpression()
     */
    @Override
    public Type visit(PlusExpression n, SemanticContext context) throws Exception {
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        checkBinaryIntegerExpression(left, right, "+", context);
        return Types.INT;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "-"
     * f2 -> PrimaryExpression()
     */
    @Override
    public Type visit(MinusExpression n, SemanticContext context) throws Exception {
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        checkBinaryIntegerExpression(left, right, "-", context);
        return Types.INT;
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "*"
     * f2 -> PrimaryExpression()
     */
    @Override
    public Type visit(TimesExpression n, SemanticContext context) throws Exception {
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        checkBinaryIntegerExpression(left, right, "*", context);
        return Types.INT;
    }
    private void checkBinaryIntegerExpression(Type left, Type right, String operator, SemanticContext context) throws SemanticException {
        // both expression types (left and right) must evaluate to an integer
        if (!left.isExactly(Types.INT)) {
            throw new SemanticException("The left operand of '" + operator + "' must be of type 'int'; got '" + left.getName() + "'. " + context.encounterErrorMessage());
        }

        if (!right.isExactly(Types.INT)) {
            throw new SemanticException("The right operand of '" + operator + "' must be of type 'int'; got '" + right.getName() + "'. " + context.encounterErrorMessage());
        }
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "["
     * f2 -> PrimaryExpression()
     * f3 -> "]"
     */
    @Override
    public Type visit(ArrayLookup n, SemanticContext context) throws Exception {
        // left type must be an array, right one must be an integer index
        Type left = n.f0.accept(this, context);
        Type right = n.f2.accept(this, context);

        if (!left.isExactly(Types.INT_ARRAY)) {
            throw new SemanticException("Array lookup can only be performed on an array type (int[]); got '" + left.getName() + "'. " + context.encounterErrorMessage());
        }

        if (!right.isExactly(Types.INT)) {
            throw new SemanticException("Array lookup index must be of type 'int'; got '" + right.getName() + "'. " + context.encounterErrorMessage());
        }

        return Types.INT; // lookup in an int array returns int
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "."
     * f2 -> "length"
     */
    @Override
    public Type visit(ArrayLength n, SemanticContext context) throws Exception {
        // expression type must be an array
        Type expression = n.f0.accept(this, context);

        if (!expression.isExactly(Types.INT_ARRAY)) {
            throw new SemanticException("Array length lookup must be performed in an array type 'int[]'; got '" + expression.getName() + "'. " + context.encounterErrorMessage());
        }

        return Types.INT; // the length of an array is an int
    }

    /**
     * f0 -> PrimaryExpression()
     * f1 -> "."
     * f2 -> Identifier()
     * f3 -> "("
     * f4 -> ( ExpressionList() )?
     * f5 -> ")"
     */
    @Override
    public Type visit(MessageSend n, SemanticContext context) throws Exception {
        // primary expression type must be a class
        Type expression = n.f0.accept(this, context);
        String methodName = n.f2.f0.tokenImage;
        if (!expression.isClassType()) {
            throw new SemanticException("Cannot call method '" + methodName + "' on a non-class type '" + expression.getName() + "'. " + context.encounterErrorMessage());
        }


        // get the method argument types from the expression list
        List<Type> argumentTypes = new LinkedList<>();
        if (n.f4.present()) {
            argumentTypes = extractArgumentTypes((ExpressionList) n.f4.node, context);
        }


        // find the compatible method (subtyping included) and return its return type
        // exception if not found
        return context.resolveMethodCall(expression.getName(), methodName, argumentTypes).returnType;
    }
    private List<Type> extractArgumentTypes(ExpressionList expressionList, SemanticContext context) throws Exception {
        List<Type> argumentTypes = new ArrayList<>();

        // add first
        Type arg = expressionList.f0.accept(this, context);
        argumentTypes.add(arg);

        // then the rest from the tail
        ExpressionTail tail = expressionList.f1;
        if (tail.f0.present()) {
            for (int i = 0; i < tail.f0.size(); i++) {
                ExpressionTerm term = (ExpressionTerm) tail.f0.elementAt(i);
                arg = term.f1.accept(this, context);
                argumentTypes.add(arg);
            }
        }

        return argumentTypes;
    }




    /**
     * f0 -> <INTEGER_LITERAL>
     */
    @Override
    public Type visit(IntegerLiteral n, SemanticContext context) throws Exception {
        return Types.INT;
    }

    /**
     * f0 -> "true"
     */
    @Override
    public Type visit(TrueLiteral n, SemanticContext context) throws Exception {
        return Types.BOOLEAN;
    }

    /**
     * f0 -> "false"
     */
    @Override
    public Type visit(FalseLiteral n, SemanticContext context) throws Exception {
        return Types.BOOLEAN;
    }

    /**
     * f0 -> <IDENTIFIER>
     */
    @Override
    public Type visit(Identifier n, SemanticContext context) throws Exception {
        // visiting this only when an identifier is used in expressions
        // for identifiers representing class or method names (allocations, declarations and message sends), the token image is used instead
        String identifierName = n.f0.tokenImage;

        return context.lookupVariable(identifierName).type;
    }

    /**
     * f0 -> "this"
     */
    @Override
    public Type visit(ThisExpression n, SemanticContext context) throws Exception {
        ClassSymbol currentClass = context.getCurrentClass();

        if (currentClass == null) {
            throw new SemanticException("'this' expression used outside of a class.");
        }

        return Types.getClassType(currentClass.name);
    }

    /**
     * f0 -> "new"
     * f1 -> "int"
     * f2 -> "["
     * f3 -> Expression()
     * f4 -> "]"
     */
    @Override
    public Type visit(ArrayAllocationExpression n, SemanticContext context) throws Exception {
        // expression must be an integer
        Type expressionType = n.f3.accept(this, context);

        if (!expressionType.isExactly(Types.INT)) {
            throw new SemanticException("Array allocation expression must be of type 'int'; got '" + expressionType.getName() + "'. " + context.encounterErrorMessage());
        }
        return Types.INT_ARRAY;
    }

    /**
     * f0 -> "new"
     * f1 -> Identifier()
     * f2 -> "("
     * f3 -> ")"
     */
    @Override
    public Type visit(AllocationExpression n, SemanticContext context) throws Exception {
        // class must exist
        String className = n.f1.f0.tokenImage;
        if (!context.getSymbolTable().hasClass(className)) {
            throw new SemanticException("Cannot allocate class '" + className + "' because it is not defined. " + context.encounterErrorMessage());
        }

        return Types.getClassType(className);
    }

    /**
     * f0 -> "!"
     * f1 -> Clause()
     */
    @Override
    public Type visit(NotExpression n, SemanticContext context) throws Exception {
        // clause must be boolean
        Type clauseType = n.f1.accept(this, context);

        if (!clauseType.isExactly(Types.BOOLEAN)) {
            throw new SemanticException("Not expression clause must be of type 'boolean'; got '" + clauseType.getName() + "'. " + context.encounterErrorMessage());
        }

        return Types.BOOLEAN;
    }

    /**
     * f0 -> "("
     * f1 -> Expression()
     * f2 -> ")"
     */
    @Override
    public Type visit(BracketExpression n, SemanticContext context) throws Exception {
        // the bracket expression type is the same as the inner expression type
        return n.f1.accept(this, context);
    }
}

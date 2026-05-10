package myvisitor;

import semantic.type.*;
import visitor.GJNoArguDepthFirst;

// converts syntaxtree types to semantic types
public class TypeVisitor extends GJNoArguDepthFirst<Type> {

    @Override
    public Type visit(syntaxtree.ArrayType n) throws Exception {
        return new IntArrayType();
    }

    @Override
    public Type visit(syntaxtree.BooleanType n) throws Exception {
        return new BooleanType();
    }

    @Override
    public Type visit(syntaxtree.IntegerType n) throws Exception {
        return new IntType();
    }

    @Override
    public Type visit(syntaxtree.Identifier n) throws Exception {
        return new ClassType( n.f0.toString());
    }
}

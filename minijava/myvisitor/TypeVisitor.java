package myvisitor;

import semantic.type.*;
import visitor.GJNoArguDepthFirst;

// converts syntaxtree types to semantic types
// for declarations
public class TypeVisitor extends GJNoArguDepthFirst<Type> {

    @Override
    public Type visit(syntaxtree.ArrayType n) throws Exception {
        return Types.INT_ARRAY;
    }

    @Override
    public Type visit(syntaxtree.BooleanType n) throws Exception {
        return Types.BOOLEAN;
    }

    @Override
    public Type visit(syntaxtree.IntegerType n) throws Exception {
        return Types.INT;
    }

    @Override
    public Type visit(syntaxtree.Identifier n) throws Exception {
        // identifier type in declarations means class type
        String className = n.f0.tokenImage;
        return Types.getClassType(className);
    }
}

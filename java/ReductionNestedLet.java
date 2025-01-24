import java.util.*;

// Imperative style
// Needed to be add in Main.java
//
// Pros :
//   love it
// Cons :
//    not obj-oriented </3

public class ReductionNestedLet implements ObjVisitor<Exp> {

    @Override
    public Exp visit(Unit e) {
        return e; // Unchanged
    }

    @Override
    public Exp visit(Bool e) {
        return e; // Unchanged
    }

    @Override
    public Exp visit(Int e) {
        return e; // Unchanged
    }

    @Override
    public Exp visit(Float e) {
        return e; // Unchanged
    }

    @Override
    public Exp visit(Not e) {
        return new Not(e.e.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Neg e) {
        return new Neg(e.e.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Add e) {
        return new Add(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Sub e) {
        return new Sub(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(FNeg e) {
        return new FNeg(e.e.accept(this)); // Recurse
    }

    @Override
    public Exp visit(FAdd e) {
        return new FAdd(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(FSub e) {
        return new FSub(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(FMul e) {
        return new FMul(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(FDiv e) {
        return new FDiv(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Var e) {
        return e; // Unchanged (changed in AlphaConversionVisitor)
    }

    @Override
    public Exp visit(Eq e) {
        return new Eq(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(LE e) {
        return new LE(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(If e) {
        return new If(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Array e) {
        return new Array(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Get e) {
        return new Get(e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    @Override
    public Exp visit(Put e) {
        return new Put(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this)); // Recurse
    }

    @Override
    public Exp visit(LetTuple e) {
        return new LetTuple(e.ids, e.ts, e.e1.accept(this), e.e2.accept(this)); // Recurse
    }

    public Exp visit(Tuple e) {
        // Recursively process all tuple elements
        List<Exp> newElements = new ArrayList<>();
        for (Exp element : e.es) {
            newElements.add(element.accept(this));
        }
        return new Tuple(newElements);
    }

    @Override
    public Exp visit(App e) {
        // Recursively process the function and its arguments
        List<Exp> newArgs = new ArrayList<>();
        for (Exp arg : e.es) {
            newArgs.add(arg.accept(this));
        }
        return new App(e.e.accept(this), newArgs);
    }

    public Exp visit(LetRec e) {
        String funcName = e.fd.id.id; // Unchanged
        return new LetRec(new FunDef(new Id(funcName), e.fd.type, e.fd.args, e.fd.e.accept(this)), e.e.accept(this));
    }

    // --------------------------------------------------------------------------------
    // Changed
    // --------------------------------------------------------------------------------

    // adrien's initial attempt
    // @Override
    // public Exp visit(Let e) {
    // //Take e1, e2
    // Exp newE1 = e.e1.accept(this);
    // Exp newE2 = e.e2.accept(this);

    // //if newE1 is a let, we need to remove it
    // if (newE1 instanceof Let) {
    // Let nestedLet = (Let) newE1;
    // //Creating a ne Let beeing newE1
    // //taking e2 as newE1 body
    // return new Let(nestedLet.id, nestedLet.t, nestedLet.e1, new Let(e.id, e.t,
    // nestedLet.e2, newE2));
    // }
    // //otherwise, return the transformed Let
    // return new Let(new Id(e.id.id), e.t, newE1, newE2);
    // }

    @Override
    public Exp visit(Let e) {
        Exp newE1 = e.e1.accept(this);
        Exp newE2 = e.e2.accept(this);

        // Flatten if newE1 is Let
        if (newE1 instanceof Let) {
            Let let1 = (Let) newE1;
            // let vX = eX in let vY = eY in body
            return new Let(
                    let1.id,
                    let1.t,
                    let1.e1,
                    new Let(let1.id, let1.t, let1.e2, newE2));
        }

        // Flatten if newE2 is Let
        if (newE2 instanceof Let) {
            Let let2 = (Let) newE2;
            return new Let(
                    let2.id,
                    let2.t,
                    newE1,
                    new Let(let2.id, let2.t, let2.e1, let2.e2));
        }

        // Otherwise, return as-is
        return new Let(e.id, e.t, newE1, newE2);
    }

    @Override
    public Exp visit(AppDir e) {
        return e;
    }

    @Override
    public Exp visit(AppCls e) {
        return e;
    }

    @Override
    public Exp visit(MakeCls e) {
        return e;
    }

}

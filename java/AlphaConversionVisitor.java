import java.util.*;

// This is a "imperative-style" way of computing the alpha_convertion of an AST. (close to AST.java)
// Needed to be add in Main.java
//
// Pros :
//   love it
// Cons :
//   not obj-oriented </3

class AlphaConversionVisitor implements ObjVisitor<Exp> {
    // Creating a map for strings so that we are able to keep the name updated
    private final Map<String, String> mapping = new HashMap<>();
    private int counter = 1; //Starting counter at 1 so that names can't be "x0"

    // Method to generate fresh names
    private String freshName(String oldName) {
        return oldName + "" + (counter++);
    }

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
    public Exp visit(Let e) {
        // Generate fresh name for the bound variable
        String newName = e.id.id + "";
        mapping.put(e.id.id, newName);

        // Recursively process sub-expressions
        Exp newE1 = e.e1.accept(this);
        Exp newE2 = e.e2.accept(this);

        // Remove mapping when exiting scope
        mapping.remove(e.id.id);

        return new Let(new Id(newName), e.t, newE1, newE2);
    }

    @Override
    public Exp visit(Var e) {
        // Replace variable name using the mapping
        String newName = mapping.get(e.id.id);
        return newName != null ? new Var(new Id(newName)) : e;
    }

    @Override
    public Exp visit(LetRec e) {
        // Generate fresh name for the function and its arguments
        String funcName = e.fd.id.id;
        //System.err.println("--- NEW LETREC FUNC NAME" + funcName);
        String newArgName;   

        for (int i = 0; i < e.fd.args.size(); i++) {
            Id arg = e.fd.args.get(i);
            System.err.println("----- NEW LET REC ARG NAME" + arg.id);
            if (mapping.containsKey(arg.id)) {
                System.err.println("----- NEW LET REC ARG NAME" + arg.id + " already exists");
                newArgName = freshName(arg.id);
            } else {
                newArgName = arg.id;
                System.err.println("----- NEW LET REC NAME" + newArgName);
            }
            mapping.put(arg.id, newArgName);
            e.fd.args.set(i, new Id(newArgName));
        }

        // Recursively process function body and the rest of the expression
        Exp newFuncBody = e.fd.e.accept(this);
        Exp newE = e.e.accept(this);

        // Remove mappings when exiting scope
        mapping.remove(e.fd.id.id);
        for (Id arg : e.fd.args) {
            mapping.remove(arg.id);
        }

        return new LetRec(new FunDef(new Id(funcName), e.fd.type, e.fd.args, newFuncBody), newE);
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

    @Override
    public Exp visit(Tuple e) {
        // Recursively process all tuple elements
        List<Exp> newElements = new ArrayList<>();
        for (Exp element : e.es) {
            newElements.add(element.accept(this));
        }
        return new Tuple(newElements);
    }

    @Override
    public Exp visit(LetTuple e) {
        // Generate fresh names for tuple variables
        for (int i = 0; i < e.ids.size(); i++) {
            String newName = freshName(e.ids.get(i).id);
            System.err.println("--- NEW LETTUPLE NAME" + newName);
            mapping.put(e.ids.get(i).id, newName);
            e.ids.set(i, new Id(newName));
        }

        // Recursively process sub-expressions
        Exp newE1 = e.e1.accept(this);
        Exp newE2 = e.e2.accept(this);

        // Remove mappings when exiting scope
        for (Id id : e.ids) {
            mapping.remove(id.id);
        }

        return new LetTuple(e.ids, e.ts, newE1, newE2);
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

    public Exp visit(MakeCls e) {
        return e;
    }

    @Override
    public Exp visit(AppCls e) {
        return e;
    }
   
    @Override
    public Exp visit(AppDir e) {
        return e;
    }
}



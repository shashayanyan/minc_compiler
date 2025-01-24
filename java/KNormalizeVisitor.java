import java.util.*;

public class KNormalizeVisitor implements ObjVisitor<Exp> {
    private PrintVisitor PrintVisitor;

    public KNormalizeVisitor() {
        this.PrintVisitor = new PrintVisitor(); // Initialize the print visitor
    }

    private int counter = 0;

    private String freshvar() {
        return "v" + counter++; // a counter to generate variable names
    }

    private boolean isAtomic(Exp e) {
        return e instanceof Unit || e instanceof Bool || e instanceof Int || e instanceof Float || e instanceof Var;
    }

    public Exp visit(Unit e) {
        return e;
    }

    @Override
    public Exp visit(Bool e) {
        return e;
    }

    @Override
    public Exp visit(Int e) {
        return e;
    }

    @Override
    public Exp visit(Float e) {
        return e;
    }

    @Override
    public Exp visit(Var e) {
        return e;
    }

    @Override
    public Exp visit(Add e) {
        Exp knfE1 = e.e1.accept(this);
        Exp knfE2 = e.e2.accept(this);

        Id var1 = new Id(freshvar());
        Id var2 = new Id(freshvar());

        // var1 + var2
        Exp sum = new Add(new Var(var1), new Var(var2));

        // let var2 = knfE2 in (var1 + var2)
        Exp let2 = new Let(var2, new TInt(), knfE2, sum);

        // let var1 = knfE1 in (let var2 = knfE2 in var1 + var2)
        Exp let1 = new Let(var1, new TInt(), knfE1, let2);

        return let1;
    }

    @Override
    public Exp visit(Sub e) {
        // same as Add
        Exp knfE1 = e.e1.accept(this); 
        Exp knfE2 = e.e2.accept(this); 

        Id var1 = new Id(freshvar());
        Id var2 = new Id(freshvar());

        // var1 + var2
        Exp sum = new Sub(new Var(var1), new Var(var2));

        // let var2 = knfE2 in (var1 + var2)
        Exp let2 = new Let(var2, new TInt(), knfE2, sum);

        // let var1 = knfE1 in (let var2 = knfE2 in var1 + var2)
        Exp let1 = new Let(var1, new TInt(), knfE1, let2);

        return let1;
    }

    @Override
    public Exp visit(Let e) {
        // Transform the right-hand side (e1)
        Exp transformedE1;
        if (isAtomic(e.e1)) {
            // If it's atomic, we can leave e1 as is (or just call accept if needed)
            transformedE1 = e.e1;
        } else {
            // If it's not atomic, recursively transform it
            transformedE1 = e.e1.accept(this);
        }

        // Transform the in-expression (e2)
        Exp transformedE2 = e.e2.accept(this);

        // Finally, build and return a new Let node.
        return new Let(e.id, e.t, transformedE1, transformedE2);
    }

    @Override
    public Exp visit(Not e) {
        Exp knfE = e.e.accept(this);

        Id var = new Id(freshvar());

        // not var
        Exp notExp = new Not(new Var(var));

        // let var = knfE in not var
        Exp letExp = new Let(var, new TBool(), knfE, notExp);

        return letExp;
    }

    @Override
    public Exp visit(Neg e) {
        Exp knfE = e.e.accept(this);

        Id var = new Id(freshvar());
        Exp negExp = new Neg(new Var(var));

        // let var = knfE in -var
        Exp letExp = new Let(var, new TInt(), knfE, negExp);

        return letExp;
    }

    @Override
    public Exp visit(Eq e) {
        Exp knfE1 = e.e1.accept(this);
        Exp knfE2 = e.e2.accept(this);

        Id var1 = new Id(freshvar());
        Id var2 = new Id(freshvar());

        // var1 == var2
        Exp eqExp = new Eq(new Var(var1), new Var(var2));

        // let var2 = knfE2 in (var1 == var2)
        Exp let2 = new Let(var2, new TInt(), knfE2, eqExp);

        // let var1 = knfE1 in (let var2 = knfE2 in var1 == var2)
        Exp let1 = new Let(var1, new TInt(), knfE1, let2);

        return let1;
    }

    @Override
    public Exp visit(LE e) {
        Exp knfE1 = e.e1.accept(this);
        Exp knfE2 = e.e2.accept(this);

        Id var1 = new Id(freshvar());
        Id var2 = new Id(freshvar());

        // var1 <= var2
        Exp leExp = new LE(new Var(var1), new Var(var2));

        // let var2 = knfE2 in (var1 <= var2)
        Exp let2 = new Let(var2, new TInt(), knfE2, leExp);

        // let var1 = knfE1 in (let var2 = knfE2 in var1 <= var2)
        Exp let1 = new Let(var1, new TInt(), knfE1, let2);

        return let1;
    }

    @Override
    public Exp visit(If e) {
        Exp knfCond = e.e1.accept(this);
        Exp knfThen = e.e2.accept(this);
        Exp knfElse = e.e3.accept(this);

        Id condVar = new Id(freshvar());
        Id thenVar = new Id(freshvar());
        Id elseVar = new Id(freshvar());

        // if condVar then thenVar else elseVar
        Exp ifExp = new If(new Var(condVar), new Var(thenVar), new Var(elseVar));

        // let elseVar = knfElse in if condVar then thenVar else elseVar
        Exp letElse = new Let(elseVar, new TInt(), knfElse, ifExp);

        // let thenVar = knfThen in (let elseVar = knfElse in if condVar then thenVar
        // else elseVar)
        Exp letThen = new Let(thenVar, new TInt(), knfThen, letElse);

        // let condVar = knfCond in (let thenVar = knfThen in (let elseVar = knfElse in
        // if condVar then thenVar else elseVar))
        Exp letCond = new Let(condVar, new TBool(), knfCond, letThen);

        return letCond;
    }

    @Override
    public Exp visit(LetRec e) {
        Exp knfBody = e.fd.e.accept(this);

        Exp knfE = e.e.accept(this);
        FunDef knfFd = new FunDef(e.fd.id, e.fd.type, e.fd.args, knfBody);

        return new LetRec(knfFd, knfE);
    }

    @Override
    public Exp visit(App e) {
        Exp knfFunc = e.e.accept(this);

        // normalising each argument
        List<Exp> knfArgs = new ArrayList<>();
        for (Exp arg : e.es) {
            knfArgs.add(arg.accept(this));
        }

        Id funcVar = new Id(freshvar());

        // generating a fresh variable for each argument
        List<Id> argIds = new ArrayList<>();
        for (int i = 0; i < knfArgs.size(); i++) {
            argIds.add(new Id(freshvar()));
        }

        // changing the arguments list to a list of expressions
        List<Exp> argVars = new ArrayList<>();
        for (Id aId : argIds) {
            argVars.add(new Var(aId));
        }
        Exp app = new App(new Var(funcVar), argVars);

        // nesting let expressions in reverse order i.e outermost let is the first
        // argument
        for (int i = knfArgs.size() - 1; i >= 0; i--) {
            Exp argValue = knfArgs.get(i);
            Id aId = argIds.get(i);
            app = new Let(aId, new TInt(), argValue, app);
        }

        app = new Let(funcVar, new TInt(), knfFunc, app);

        return app;
    }

    /*@Override
    Another version of visit(App e), where we use recursion, this need a Let ( ... ) but we didn't manage to do it
    public Exp visit(App e) {
        List<Exp> args = new ArrayList<>();
        for (Exp arg : e.es) {
            args.add(arg.accept(this));
        }
        return new App(e.e.accept(this), args);
    }
    
    */ 

    @Override
    public Exp visit(Tuple e) {
        List<Exp> knfElements = new ArrayList<>();
        List<Id> elementVars = new ArrayList<>();

        // normalise each element in the tuple
        for (Exp element : e.es) {
            knfElements.add(element.accept(this));
        }

        //fresh variables for each element
        for (int i = 0; i < knfElements.size(); i++) {
            elementVars.add(new Id(freshvar()));
        }

        List<Exp> varRefs = new ArrayList<>();
        for (Id var : elementVars) {
            varRefs.add(new Var(var));
        }
        Exp tupleExp = new Tuple(varRefs);

        //nested let expressions for each element(also in reverse order)
        for (int i = knfElements.size() - 1; i >= 0; i--) {
            tupleExp = new Let(elementVars.get(i), new TInt(), knfElements.get(i), tupleExp);
        }

        return tupleExp;
    }

    //not working
    @Override
    public Exp visit(LetTuple e) {
        //similar to Tuple
        Exp knfE1 = e.e1.accept(this);

        List<Id> freshVars = new ArrayList<>();
        for (Id id : e.ids) {
            freshVars.add(new Id(freshvar()));
        }

        Exp body = e.e2.accept(this);

        for (int i = e.ids.size() - 1; i >= 0; i--) {
            body = new Let(freshVars.get(i), e.ts.get(i), new Var(e.ids.get(i)), body);
        }

        return new LetTuple(freshVars, e.ts, knfE1, body);
    }

    @Override
    public Exp visit(Array e) {
        Exp knfSize = e.e1.accept(this);
        Exp knfInit = e.e2.accept(this);

        Id sizeVar = new Id(freshvar());
        Id initVar = new Id(freshvar());

        // Array.create(sizeVar, initVar)
        Exp arrayExp = new Array(new Var(sizeVar), new Var(initVar));

        // let initVar = knfInit in Array.create(sizeVar, initVar)
        Exp letInit = new Let(initVar, new TInt(), knfInit, arrayExp);

        // let sizeVar = knfSize in (let initVar = knfInit in Array.create(sizeVar, initVar))
        Exp letSize = new Let(sizeVar, new TInt(), knfSize, letInit);

        return letSize;
    }
    
    @Override
    public Exp visit(Get e) {
        Exp knfArray = e.e1.accept(this);
        Exp knfIndex = e.e2.accept(this);

        Id arrayVar = new Id(freshvar());
        Id indexVar = new Id(freshvar());

        // arrayVar[indexVar]
        Exp getExp = new Get(new Var(arrayVar), new Var(indexVar));

        // let indexVar = knfIndex in arrayVar[indexVar]
        Exp letIndex = new Let(indexVar, new TInt(), knfIndex, getExp);

        // let arrayVar = knfArray in (let indexVar = knfIndex in arrayVar[indexVar])
        Exp letArray = new Let(arrayVar, new TInt(), knfArray, letIndex);

        return letArray;
    }
    @Override
    public Exp visit(Put e) {
        Exp knfArray = e.e1.accept(this);
        Exp knfIndex = e.e2.accept(this);
        Exp knfValue = e.e3.accept(this);

        Id arrayVar = new Id(freshvar());
        Id indexVar = new Id(freshvar());
        Id valueVar = new Id(freshvar());

        // arrayVar[indexVar] <- valueVar
        Exp putExp = new Put(new Var(arrayVar), new Var(indexVar), new Var(valueVar));

        // let valueVar = knfValue in arrayVar[indexVar] <- valueVar
        Exp letValue = new Let(valueVar, new TInt(), knfValue, putExp);

        // let indexVar = knfIndex in (let valueVar = knfValue in arrayVar[indexVar] <- valueVar)
        Exp letIndex = new Let(indexVar, new TInt(), knfIndex, letValue);

        // let arrayVar = knfArray in (let indexVar = knfIndex in (let valueVar = knfValue in arrayVar[indexVar] <- valueVar))
        Exp letArray = new Let(arrayVar, new TInt(), knfArray, letIndex);

        return letArray;
    }

    @Override
    public Exp visit(FNeg e) {
        return e;
    }

    @Override
    public Exp visit(FAdd e) {
        return e;
    }

    @Override
    public Exp visit(FSub e) {
        return e;
    }

    @Override
    public Exp visit(FMul e) {
        return e;
    }

    @Override
    public Exp visit(FDiv e) {
        return e;
    }

    @Override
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
    // @Override
    // public Exp visit(FNeg e) {
    // // System.out.println("executed fNeg e");
    // e.e.accept(this);

    // String innerVar = freshvar();
    // String resultVar = freshvar();

    // System.out.println("141 let " + innerVar + " = ");
    // e.e.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("144 let " + resultVar + " = - .( ");
    // e.e.accept(PrintVisitor);
    // System.out.println(" in");

    // }

    // @Override
    // public Exp visit(FAdd e) {
    // // System.out.println("executed FAdd e");
    // // transform left and right Expessions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let Expession
    // System.out.println("163 let " + var1 + " = ");
    // e.e1.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("166 let " + var2 + " = ");
    // e.e2.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("169 let " + resultVar + " = " + var1 + " +. " + var2 + "
    // in"); // similar to FNeg
    // }

    // @Override
    // public Exp visit(FSub e) {
    // // System.out.println("executed FSUb e");
    // // transform left and right Expessions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let Expession
    // System.out.println("185 let " + var1 + " = ");
    // e.e1.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("188 let " + var2 + " = ");
    // e.e2.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("191 let " + resultVar + " = " + var1 + " -. " + var2 + "
    // in"); // similarly
    // }

    // @Override
    // public Exp visit(FMul e) {
    // // System.out.println("executed FMul e");
    // // transform left and right Expessions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let Expession
    // System.out.println("207 let " + var1 + " = ");
    // e.e1.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("210 let " + var2 + " = ");
    // e.e2.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("213 let " + resultVar + " = " + var1 + " *. " + var2 + "
    // in"); // similarly
    // }

    // @Override
    // public Exp visit(FDiv e) {
    // // System.out.println("executed FDiv e");
    // // transform left and right Expessions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let Expession
    // System.out.println("229 let " + var1 + " = ");
    // e.e1.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("232 let " + var2 + " = ");
    // e.e2.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("235 let " + resultVar + " = " + var1 + " /. " + var2 + "
    // in"); // similarly
    // }

}

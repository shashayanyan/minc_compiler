import java.util.*;

public class KNormalizeVisitor implements Visitor {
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

    @Override
    public void visit(Unit e) {
        e.accept(PrintVisitor);
    }

    @Override
    public void visit(Bool e) {
        e.accept(PrintVisitor);
    }

    @Override
    public void visit(Int e) {
        e.accept(PrintVisitor);
    }

    @Override
    public void visit(Float e) {
        e.accept(PrintVisitor);
    }

    @Override
    public void visit(Var e) {
        e.accept(PrintVisitor);
    }

    @Override
    public void visit(Add e) {
        // We'll create fresh vars for the left and right parts of the Add
        String var1 = freshvar();
        String var2 = freshvar();

        // First, print "let var1 = <K-normal form of e.e1> in"
        System.out.print("49 let " + var1 + " = ");
        e.e1.accept(this); // This generates the code for e.e1 (only once!)
        System.out.println(" in");

        // Next, print "let var2 = <K-normal form of e.e2> in"
        System.out.print("54 let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        // Finally, produce the actual `var1 + var2` expression
        System.out.print(var1 + " + " + var2);
    }

    @Override
    public void visit(Sub e) {
        String var1 = freshvar();
        String var2 = freshvar();

        // First, print "let var1 = <K-normal form of e.e1> in"
        System.out.print("69 let " + var1 + " = ");
        e.e1.accept(this); // This generates the code for e.e1 (only once!)
        System.out.println(" in");

        // Next, print "let var2 = <K-normal form of e.e2> in"
        System.out.print("74 let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        // Finally, produce the actual `var1 + var2` expression
        System.out.print(var1 + " - " + var2);
    }

    @Override
    public void visit(Let e) {
        // Check if the right-hand side expression is atomic
        if (isAtomic(e.e1)) {
            // Atomic expression
            System.out.print("92 let " + e.id + " = ");
            e.e1.accept(PrintVisitor);
            System.out.println(" in ");

        } else {
            // Complex expression
            System.out.println("96 let " + e.id + " = ");
            e.e1.accept(this);
            System.out.println(" in ");

        }
        e.e2.accept(this);
    }

    @Override
    public void visit(Not e) {
        // System.out.println("executed not e");
        // normalise inner expression
        e.e.accept(this);

        // generate fresh var
        String var = freshvar();

        // print transformatin
        System.out.println("112 let " + var + " = not ( ");
        e.e.accept(PrintVisitor);
        System.out.println(" in");
    }

    @Override
    public void visit(Neg e) {
        // System.out.println("executed neg e");
        e.e.accept(this);

        String innerVar = freshvar();
        String resultVar = freshvar();

        System.out.println("124let " + innerVar + " = ");
        e.e.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("128 let " + resultVar + " = - ( ");
        e.e.accept(PrintVisitor);
        System.out.println(" in");
    }

    // @Override
    // public void visit(FNeg e) {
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
    // public void visit(FAdd e) {
    // // System.out.println("executed FAdd e");
    // // transform left and right expressions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let expression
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
    // public void visit(FSub e) {
    // // System.out.println("executed FSUb e");
    // // transform left and right expressions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let expression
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
    // public void visit(FMul e) {
    // // System.out.println("executed FMul e");
    // // transform left and right expressions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let expression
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
    // public void visit(FDiv e) {
    // // System.out.println("executed FDiv e");
    // // transform left and right expressions
    // e.e1.accept(this);
    // e.e2.accept(this);

    // // generate variables
    // String var1 = freshvar();
    // String var2 = freshvar();
    // String resultVar = freshvar();

    // // let expression
    // System.out.println("229 let " + var1 + " = ");
    // e.e1.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("232 let " + var2 + " = ");
    // e.e2.accept(PrintVisitor);
    // System.out.println(" in");
    // System.out.println("235 let " + resultVar + " = " + var1 + " /. " + var2 + "
    // in"); // similarly
    // }

    @Override
    public void visit(Eq e) {
        // System.out.println("executed Eq e");
        // transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        // generate variables
        String var1 = freshvar();
        String var2 = freshvar();

        // let expression
        System.out.println("250 let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("253 let " + var2 + " = ");
        e.e2.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println(var1 + " = " + var2);

    }

    @Override
    public void visit(LE e) {
        // System.out.println("executed LE e");
        // transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        // generate variables
        String var1 = freshvar();
        String var2 = freshvar();

        // let expression
        System.out.println("272 let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("275 let " + var2 + " = ");
        e.e2.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println(var1 + " <= " + var2);
    }

    @Override
    public void visit(If e) {
        // System.out.println("executed If e");
        e.e1.accept(this); // e1 is boolean condition
        e.e2.accept(this); // e2 is expression after then
        e.e3.accept(this); // e3 is expression after else

        // generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String var3 = freshvar();

        // let expression
        System.out.println("294  let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("if " + var1 + " then " + var2 + " else " + var3);
    }

    @Override
    public void visit(LetRec e) {
        // System.out.println("executed LetRec e");
        // Normalize the function body
        e.fd.e.accept(this);

        // Generate fresh variable for the function
        String funcVar = freshvar();

        // Print the let rec expression
        System.out.println("let rec " + funcVar + " = fun " + e.fd.id + " -> ");
        e.fd.e.accept(this); // Process the function body

        // Normalize the expression after the function definition
        e.e.accept(this);
    }

    @Override
    public void visit(App e) {
        // 1) Print the function part
        if (e.e instanceof Var) {
            // Print the function name (e.g., print_int)
            Var funcVar = (Var) e.e;
            System.out.print(funcVar.id);
        } else {
            // If the function is some other expression, handle that or K-normalize
            e.e.accept(this);
        }

        // 2) Print the arguments
        System.out.print("(");
        for (int i = 0; i < e.es.size(); i++) {
            if (i > 0) {
                System.out.print(", ");
            }
            // If the argument is atomic, just print it; else K-normalize or do freshvar
            // logic
            e.es.get(i).accept(this);
        }
        System.out.println(")");
    }

    @Override
    public void visit(Tuple e) {
        // System.out.println("executed Tuple e");
        List<String> vars = new ArrayList<>();
        for (Exp exp : e.es) {
            exp.accept(this);
            vars.add(freshvar());
        }

        for (int i = 0; i < e.es.size(); i++) {
            System.out.println("349 let " + vars.get(i) + " = ");
            e.es.get(i).accept(PrintVisitor);
            System.out.println(" in");
        }

        System.out.println("(" + String.join(", ", vars) + ")");

    }

    @Override
    public void visit(LetTuple e) {
        // System.out.println("executed LetTuple e");
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();

        System.out.println("367 let  " + var1 + " = " + e.ts);
    }

    @Override
    public void visit(Array e) {
        // System.out.println("executed Array e");
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        System.out.println("380 let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("383 let " + var2 + " = ");
        e.e2.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("386 let " + resultVar + " = Array.create(" + var1 + ", " + var2 + ") in");
    }

    @Override
    public void visit(Get e) {
        // System.out.println("executed Get e");
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        System.out.println("399 let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("402 let " + var2 + " = ");
        e.e2.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("405 let " + resultVar + " = " + var1 + ".( " + var2 + " ) in");
    }

    @Override
    public void visit(Put e) {
        // System.out.println("executed Put e");
        e.e1.accept(this);
        e.e2.accept(this);
        e.e3.accept(this);

        // generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String var3 = freshvar();

        // let expression
        System.out.println("421 let " + var1 + " = ");
        e.e1.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println("424 let " + var2 + " = ");
        e.e2.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println(" 427 let " + var3 + " = ");
        e.e3.accept(PrintVisitor);
        System.out.println(" in");
        System.out.println(var1 + ".( " + var2 + " ) <- " + var3);
    }

}

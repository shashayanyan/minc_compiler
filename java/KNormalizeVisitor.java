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
        // generate fresh variables
        String var1 = freshvar();
        String var2 = freshvar();

        // print "let var1 = <K-normal form of e.e1> in"
        System.out.print("49 let " + var1 + " = ");
        e.e1.accept(this); // generates the code for e.e1
        System.out.println(" in");

        // print "let var2 = <K-normal form of e.e2> in"
        System.out.print("54 let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        // `var1 + var2` expression
        System.out.print(var1 + " + " + var2);
    }

    @Override
    public void visit(Sub e) {
        // same as Add
        String var1 = freshvar();
        String var2 = freshvar();

        System.out.print("69 let " + var1 + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("74 let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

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
            System.out.print("96 let " + e.id + " = ");
            e.e1.accept(this);
            System.out.println(" in ");

        }
        e.e2.accept(this);
    }

    @Override
    public void visit(Not e) {
        // generate fresh var
        String var = freshvar();

        // print transformation
        System.out.println("112 let " + var + " = ");
        e.e.accept(PrintVisitor);
        System.out.println(" in not " + var);
    }

    @Override
    public void visit(Neg e) {
        // generate fresh variable
        String var = freshvar();

        System.out.print("124let " + var + " = ");
        e.e.accept(PrintVisitor);
        System.out.print(" in -(" + var + ")");
    }

    @Override
    public void visit(Eq e) {
        // generate fresh variables
        String var1 = freshvar();
        String var2 = freshvar();

        // print transformation
        System.out.print("let " + var1 + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        System.out.print(var1 + " = " + var2);
    }

    @Override
    public void visit(LE e) {
        // generate fresh variables
        String var1 = freshvar();
        String var2 = freshvar();

        // print transformation
        System.out.print("let " + var1 + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("let " + var2 + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        System.out.print(var1 + " <= " + var2);
    }

    @Override
    public void visit(If e) {
        // Generate fresh variables for the condition and branches
        String condVar = freshvar();
        String thenVar = freshvar();
        String elseVar = freshvar();

        // Normalize the condition part
        System.out.println("let " + condVar + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("if " + condVar);
        System.out.println(" then ");
        System.out.println("let " + thenVar + " = ");
        e.e2.accept(this);
        System.out.println(" else ");
        System.out.println("let " + elseVar + " = ");
        e.e3.accept(this);
    }

    @Override
    public void visit(LetRec e) {
        // Print the let rec expression
        System.out.println("let rec " + e.fd.id + " =");
        e.fd.e.accept(this); // Process the function body
        System.out.println(" in");

        // Normalize the expression after the function definition
        e.e.accept(this);
    }

    @Override
    public void visit(App e) {
        String funcVar = freshvar();
        System.out.print("let " + funcVar + " = ");
        e.e.accept(this);
        System.out.println(" in");

        List<String> argVars = new ArrayList<>();
        for (Exp arg : e.es) {
            String argVar = freshvar();
            System.out.println("let " + argVar + " = ");
            arg.accept(this);
            System.out.println(" in");
            argVars.add(argVar);
        }

        System.out.println(funcVar + "(" + String.join(", ", argVars) + ")");
    }

    @Override
    public void visit(Tuple e) {
        // Generate fresh variables for each element in the tuple
        List<String> vars = new ArrayList<>();
        for (Exp exp : e.es) {
            String var = freshvar();
            System.out.print("let " + var + " = ");
            exp.accept(this);
            System.out.println(" in");
            vars.add(var);
        }

        System.out.println("(" + String.join(", ", vars) + ")");
    }

    @Override
    public void visit(LetTuple e) {
        // fresh variables for each element in the tuple
        List<String> vars = new ArrayList<>();
        for (int i = 0; i < e.ids.size(); i++) {
            vars.add(freshvar());
        }

        // Print the let expressions for each element in the tuple
        for (int i = 0; i < e.ids.size(); i++) {
            System.out.print("let " + vars.get(i) + " = ");
            e.e1.accept(this);
            System.out.println(" in");
        }

        // Print the body of the let-tuple expression
        e.e2.accept(this);
    }

    @Override
    public void visit(Array e) {
        //fresh variables for the array size and initial value
        String sizeVar = freshvar();
        String initVar = freshvar();

        System.out.print("let " + sizeVar + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("let " + initVar + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        System.out.println("Array.create(" + sizeVar + ", " + initVar + ")");
    }
    @Override
    public void visit(Get e) {
        //fresh variables for the array and index
        String arrayVar = freshvar();
        String indexVar = freshvar();

        
        System.out.print("let " + arrayVar + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("let " + indexVar + " = ");
        e.e2.accept(this);
        System.out.println(" in");
        System.out.println(arrayVar + "[" + indexVar + "]");
    }

    @Override
    public void visit(Put e) {
        //fresh variables for the array, index, and value
        String arrayVar = freshvar();
        String indexVar = freshvar();
        String valueVar = freshvar();

        System.out.print("let " + arrayVar + " = ");
        e.e1.accept(this);
        System.out.println(" in");

        System.out.print("let " + indexVar + " = ");
        e.e2.accept(this);
        System.out.println(" in");

        System.out.print("let " + valueVar + " = ");
        e.e3.accept(this);
        System.out.println(" in");
        System.out.println(arrayVar + "[" + indexVar + "] <- " + valueVar);
    }

    @Override
    public void visit(FNeg e) {
        return;
    }

    @Override
    public void visit(FAdd e) {
        return;
    }

    @Override
    public void visit(FSub e) {
        return;
    }

    @Override
    public void visit(FMul e) {
        return;
    }

    @Override
    public void visit(FDiv e) {
        return;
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

}

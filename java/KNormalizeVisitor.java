
public class KNormalizeVisitor implements Visitor {

    private int counter = 0;

    private String freshvar() {
        return "v" + counter; //a counter to generate variable names 
    }

    @Override
    public void visit(Unit e) {
        //no normalisation 
    }

    @Override
    public void visit(Bool e) {
        //no normalisation 
    }

    @Override
    public void visit(Int e) {
        //no normalisation 
    }

    @Override
    public void visit(Float e) {
        //no normalisation 
    }

    @Override
    public void visit(Var e) {
        //no normalisation 
    }

    @Override
    public void visit(Add e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " + " + var2 + " in");

    }

    @Override
    public void visit(Sub e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " - " + var2 + " in");
    }

    @Override
    public void visit(Let e) {
        //normalise right hand side (e1)
        e.e1.accept(this);

        String var = freshvar();

        System.out.println("let " + var + " = " + e.e1 + " in");
        e.e2.accept(this); //process e2 
    }

    @Override
    public void visit(Not e) {
        //normalise inner expression
        e.e.accept(this);

        //generate fresh var
        String var = freshvar();

        //print transformatin
        System.out.println("let " + var + " = not ( " + e.e + " ) in ");
    }

    @Override
    public void visit(Neg e) {
        e.e.accept(this);

        String innerVar = freshvar();
        String resultVar = freshvar();

        System.out.println("let " + innerVar + " = " + e.e + " ) in ");
        System.out.println("let " + resultVar + " = - ( " + e.e + " ) in ");
    }

    @Override
    public void visit(FNeg e) {
        e.e.accept(this);

        String innerVar = freshvar();
        String resultVar = freshvar();

        System.out.println("let " + innerVar + " = " + e.e + " ) in ");
        System.out.println("let " + resultVar + " = - .( " + e.e + " ) in "); //same as Neg but its float so added a "."

    }

    @Override
    public void visit(FAdd e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " +. " + var2 + " in"); //similar to FNeg
    }

    @Override
    public void visit(FSub e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " -. " + var2 + " in"); //similarly
    }

    @Override
    public void visit(FMul e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " *. " + var2 + " in"); //similarly
    }

    @Override
    public void visit(FDiv e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String resultVar = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println("let " + resultVar + " = " + var1 + " /. " + var2 + " in"); //similarly
    }

    @Override
    public void visit(Eq e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println(var1 + " = " + var2);

    }

    @Override
    public void visit(LE e) {
        //transform left and right expressions
        e.e1.accept(this);
        e.e2.accept(this);

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("let " + var2 + " = " + e.e2 + " in");
        System.out.println(var1 + " <= " + var2);
    }

    @Override
    public void visit(If e) {
        e.e1.accept(this); //e1 is boolean condition
        e.e2.accept(this); //e2 is expression after then
        e.e3.accept(this); //e3 is expression after else

        //generate variables
        String var1 = freshvar();
        String var2 = freshvar();
        String var3 = freshvar();

        //let expression
        System.out.println("let " + var1 + " = " + e.e1 + " in");
        System.out.println("if " + var1 + " then " + var2 + " else " + var3);
    }

    @Override
    public void visit(LetRec e) {
        e.accept(this); //accept the expression after the function definition to evaluate

        System.out.println("let rec " + e.fd.id + " = " + e.e);

    }

    @Override
    public void visit(App e) {
        e.e.accept(this);
        //idk about accepting es because it is a list even though there is a accept(ObjVisitor<E> v) couldn't
        //generate variables
        String var1 = freshvar();

        System.out.println(" let " + var1 + " = " + e.e + e.es); //i think something is missing here in e.es 
        //maybe its printInfix2
    }

    @Override
    public void visit(Tuple e) {
        e.accept(this);
        //i think there should be a loop to geneerate fresh variables depending on the size of the list 
        //since we have a list of expressions

        System.out.println("let " + e.es);  //same thing here it should be printInfix or 2 because we are printing a list, no?

    }

    @Override
    public void visit(LetTuple e) {
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();

        System.out.println("let  " + var1 + " = " + e.ts);
    }

    @Override
    public void visit(Array e) {
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();

        System.out.println("  "); //idk if its let or Array.create
    }

    @Override
    public void visit(Get e) {
        e.e1.accept(this);
        e.e2.accept(this);

        String var1 = freshvar();
        String var2 = freshvar();

        System.out.println("let " + var1 + " = " + e.e1 + " .( " + var2 + " = " + e.e2); //prety sure this is wrong check it later
    }

    @Override
    public void visit(Put e) {
        e.e1.accept(this);
        e.e2.accept(this);
        e.e3.accept(this);

        //whatever the finish to this is 
    }
}

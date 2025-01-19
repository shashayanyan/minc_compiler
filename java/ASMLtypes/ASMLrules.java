
class topLevel extends ASMLrule{

    public topLevel(fundefs initialdefs) {
        this.parent = null;
        this.childrens = new fundefs[1];
        childrens[0]=initialdefs;
        this.cont = null; // self-sufficient program
    }

    @Override
    public String translate() {
        return childrens[0].translate();
    }


}

class fundefs extends ASMLrule{
  
    public fundefs(ASMLrule parent, LET a, LABEL b, formal_args c, EQUAL d, asmt e, fundefs f) { // normal function definitions
        this.parent = parent;
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        this.cont = f;
    }

    public fundefs(ASMLrule parent, LET a, LABEL b, EQUAL c, FLOAT d, fundefs e) { // floats, not going to be used now
        this.parent = parent;
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        this.cont = e;
    }

    public fundefs(ASMLrule parent, LET a, UNDERSC b,EQUAL c, asmt d) { // the main function and the starting point of execution and the last fundef to be read
        this.parent = parent;
        this.childrens = new ASML[4];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        this.cont = d;
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class formal_args extends ASMLrule{
  
    public formal_args(ASMLrule parent, IDENT a, formal_args b) { // a list with a head-tail style
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
        this.cont = b;
    }

    public formal_args(ASMLrule parent, IDENT a) { // non-empty arg list element
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        this.cont = null;
    }

    public formal_args(ASMLrule parent, NIL a) { // end of the arg list || empty arg list
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        this.cont = null;
    }

    // function to recursively create the args list for a function
    // called with an empty list to use properly
    public List<IDENT> args_list(List<IDENT> args){
        int children_count = this.childrens.size();
        if (children_count == 1) {
            if (this.childrens[0] instanceof NIL){
                return args; // end of list 
            }
        }
        IDENT arg = (IDENT) this.childrens[0];
        args.add(arg);
        if (children_count == 1){
            return args;
        } else {
            formal_args tail = (formal_args) this.childrens[1];
            return tail.args_list(args);
        }

        return null;
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class asmt extends ASMLrule{ // a.k.a asml instructions 
  
    public asmt(ASMLrule parent, LPAREN a, asmt b, RPAREN c) { // ( asmt )
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        this.cont = null;

    }

    public asmt(ASMLrule parent, LET a, IDENT b, EQUAL c, exp d, IN e, asmt f) { // let id:b = exp:d in asmt:f
        this.parent = parent;
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=f;
        this.cont = f;
    }

    public asmt(ASMLrule parent, exp a) { // exp:a
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        this.cont = null;
    }


    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class exp extends ASMLrule{
  
    public exp(ASMLrule parent, NOP a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        this.cont = null;
    }

    public exp(fundefs parent, LPAREN a, exp b, RPAREN c) { // ( exp )
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        this.cont = null;
    }

    public exp(fundefs parent, INT a) { // immediate
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        this.cont = null;
    }

    public exp(fundefs parent, IDENT a) { // variable
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(fundefs parent, LABEL a) { // function label
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(fundefs parent, NEG a, IDENT b) {
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(fundefs parent, FNEG a, IDENT b) {
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(fundefs parent, FADD a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, FSUB a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, FMUL a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, FDIV a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, NEW a, ident_or_imm b) { // new,  for allocation in number of bytes
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(fundefs parent, ADD a, IDENT b, ident_or_imm c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, SUB a, IDENT b, ident_or_imm c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f) { // mem(id:c + idorimm:e), for memory access
        this.parent = parent;
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
    }

    public exp(fundefs parent, MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f, ASSIGN g, IDENT h) { // mem(id:c + idorimm:e) <- id:h, for memory assign
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=g;
        childrens[7]=h;
    }

    public exp(fundefs parent, IF a, IDENT b, EQUAL c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=e;
        childrens[7]=f;
        this.cont = f.cont;
    }

    public exp(fundefs parent, IF a, IDENT b, LE c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=e;
        childrens[7]=f;
        this.cont = f.cont;
    }

    public exp(fundefs parent, IF a, IDENT b, GE c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=e;
        childrens[7]=f;
        this.cont = f.cont
    }

    public exp(fundefs parent, IF a, IDENT b, FEQUAL c, IDENT d, THEN e, asmt f, ELSE g, asmt h) {
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=e;
        childrens[7]=f;
        this.cont = f.cont;
    }

    public exp(fundefs parent, IF a, IDENT b, FLE c, IDENT d, THEN e, asmt f, ELSE g, asmt h) {
        this.parent = parent;
        this.childrens = new ASML[8];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        childrens[6]=e;
        childrens[7]=f;
        this.cont = f.cont; // a concating of cont method for if-statement?
    }
    
    public exp(fundefs parent, CALL a, LABEL b, formal_args c) { // Call label:b with arguments
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }
    // TODO vérifier si c'est bien APPCLO
    public exp(fundefs parent, APPCLO a, IDENT b, formal_args c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}



class ident_or_imm extends ASMLrule{

    public ident_or_imm(ASMLrule parent, INT a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }
    
    @Override
    public String translate() {
        return childrens[0].translate();
    }
}



class topLevel extends ASMLrule{

    public topLevel(fundefs initialdefs) {
        this.parent = null;
        this.childrens = new fundefs[1];
        childrens[0]=initialdefs;
    }

    @Override
    public String translate() {
        return childrens[0].translate();
    }


}

class fundefs extends ASMLrule{
  
    public fundefs(ASMLrule parent, LET a, LABEL b, formal_args c, EQUAL d, asmt e, fundefs f) {
        this.parent = parent;
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
    }

    public fundefs(ASMLrule parent, LET a, LABEL b, EQUAL c, FLOAT d, fundefs e) {
        this.parent = parent;
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
    }

    public fundefs(ASMLrule parent, LET a, UNDERSC b,EQUAL c, asmt d) {
        this.parent = parent;
        this.childrens = new ASML[4];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class formal_args extends ASMLrule{
  
    public formal_args(ASMLrule parent, IDENT a, formal_args b) {
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public formal_args(ASMLrule parent, IDENT a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public formal_args(ASMLrule parent, NIL a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class asmt extends ASMLrule{
  
    public asmt(ASMLrule parent, LPAREN a, asmt b, RPAREN c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;

    }

    public asmt(ASMLrule parent, LET a, IDENT b, EQUAL c, exp d, IN e, asmt f) {
        this.parent = parent;
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
    }

    public asmt(ASMLrule parent, exp a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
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
    }

    public exp(fundefs parent, LPAREN a, exp b, RPAREN c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(fundefs parent, INT a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(fundefs parent, IDENT a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(fundefs parent, LABEL a) {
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

    public exp(fundefs parent, NEW a, ident_or_imm b) {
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

    public exp(fundefs parent, MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f) {
        this.parent = parent;
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
    }

    public exp(fundefs parent, MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f, ASSIGN g, IDENT h) {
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
    }
    
    public exp(fundefs parent, CALL a, LABEL b, formal_args c) {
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


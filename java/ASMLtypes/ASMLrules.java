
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

    //Please avoid using this one if possible and resort to IDENT formal_args -> NIL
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
        String ret="";
        
        //the children
        for (ASML children : childrens) {
            ret+=children.translate();
        }

        return ret;
    }


}

class asmt extends ASMLrule{

    String ret;
  
    public asmt(ASMLrule parent, LPAREN a, asmt b, RPAREN c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        //TODO verify if this works
        ret=b.translate();
    }

    public asmt(ASMLrule parent, LET a, IDENT b, EQUAL c, exp d, IN e, asmt f) {
        this.parent = parent;
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        //TODO verify if this works
        ret= d.translate()+", "+b.translate()+'\n'+f.translate();
    }

    public asmt(ASMLrule parent, exp a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        ret="!!!!!!!!!!!!!not this";
    }


    @Override //incomplete
    public String translate() {
        return ret;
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
        setAdress1(a.translate());
        setAdress2(null);
    }

    public exp(fundefs parent, IDENT a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        setAdress1(a.translate());
        setAdress2(null);
    }

    public exp(fundefs parent, LABEL a) {
        this.parent = parent;
        this.childrens = new ASML[1];
        childrens[0]=a;
        setAdress1(a.translate());
        setAdress2(null);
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
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
    }

    public exp(fundefs parent, FSUB a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
    }

    public exp(fundefs parent, FMUL a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
    }

    public exp(fundefs parent, FDIV a, IDENT b, IDENT c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
    }

    public exp(fundefs parent, NEW a, ident_or_imm b) {
        this.parent = parent;
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(null);
    }

    public exp(fundefs parent, ADD a, IDENT b, ident_or_imm c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
    }

    public exp(fundefs parent, SUB a, IDENT b, ident_or_imm c) {
        this.parent = parent;
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        setOperator(a.translate());
        setAdress1(b.translate());
        setAdress2(c.translate());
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
        return getOperator()+' '+getAdress1()+", "+getAdress2();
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


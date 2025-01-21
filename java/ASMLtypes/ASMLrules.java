
class topLevel extends ASMLrule{

    public topLevel(fundefs initialdefs) {
        this.childrens = new fundefs[1];
        childrens[0]=initialdefs;
        this.cont = null; // self-sufficient program
    }
}

class fundefs extends ASMLrule{
  
    public fundefs(LET a, LABEL b, formal_args c, EQUAL d, asmt e, fundefs f) {
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
        this.cont = f;
    }

    public fundefs(LET a, LABEL b, EQUAL c, FLOAT d, fundefs e) {
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        this.cont = e;
    }

    //the return value of the function is uniportant in this case
    public fundefs(LET a, UNDERSC b,EQUAL c, asmt d) {
        
        this.childrens = new ASML[4];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        this.cont = d;
    }

}


//DONE ?
class formal_args extends ASMLrule{
  
    public formal_args( IDENT a, formal_args b) {
        
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public formal_args(IDENT a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public formal_args(NIL a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }
}


class asmt extends ASMLrule{

  
    public asmt( LPAREN a, asmt b, RPAREN c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public asmt( LET a, IDENT b, EQUAL c, exp d, IN e, asmt f) {
        
        this.childrens = new ASML[5];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
    }

    public asmt( exp a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

}

class exp extends ASMLrule{
  
    public exp( NOP a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(LPAREN a, exp b, RPAREN c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(INT a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(IDENT a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(LABEL a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

    public exp(NEG a, IDENT b) {
        
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(FNEG a, IDENT b) {
        
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(FADD a, IDENT b, IDENT c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(FSUB a, IDENT b, IDENT c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(FMUL a, IDENT b, IDENT c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(FDIV a, IDENT b, IDENT c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(NEW a, ident_or_imm b) {
        
        this.childrens = new ASML[2];
        childrens[0]=a;
        childrens[1]=b;
    }

    public exp(ADD a, IDENT b, ident_or_imm c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(SUB a, IDENT b, ident_or_imm c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(MUL a, IDENT b, ident_or_imm c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(DIV a, IDENT b, ident_or_imm c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }

    public exp(MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f) {
        
        this.childrens = new ASML[6];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
        childrens[3]=d;
        childrens[4]=e;
        childrens[5]=f;
    }

    public exp(MEM a, LPAREN b, IDENT c, PLUS d, ident_or_imm e, RPAREN f, ASSIGN g, IDENT h) {
        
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

    public exp(IF a, IDENT b, EQUAL c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        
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

    public exp(IF a, IDENT b, LE c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        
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

    public exp(IF a, IDENT b, GE c, ident_or_imm d, THEN e, asmt f, ELSE g, asmt h) {
        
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

    public exp(IF a, IDENT b, FEQUAL c, IDENT d, THEN e, asmt f, ELSE g, asmt h) {
        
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

    public exp(IF a, IDENT b, FLE c, IDENT d, THEN e, asmt f, ELSE g, asmt h) {
        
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
    
    public exp(CALL a, LABEL b, formal_args c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }
    // TODO vérifier si c'est bien APPCLO
    public exp(APPCLO a, IDENT b, formal_args c) {
        
        this.childrens = new ASML[3];
        childrens[0]=a;
        childrens[1]=b;
        childrens[2]=c;
    }
}



class ident_or_imm extends ASMLrule{

    public ident_or_imm(INT a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }
    
    public ident_or_imm(IDENT a) {
        
        this.childrens = new ASML[1];
        childrens[0]=a;
    }

}


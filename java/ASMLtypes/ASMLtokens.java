class IDENT extends ASMLtoken{

    String name;

    public IDENT(ASMLrule parent){
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public IDENT(ASMLrule parent, String name) {
        this.parent=parent;
        this.name=name;
    }
    
    public String toSring() {
        return name;
    }

    @Override
    public String translate() {
        
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FLOAT extends ASMLtoken{

    float i;
    public FLOAT(ASMLrule parent, float value) {
        this.parent=parent;
        i=value;
    }
    
    public String toSring() {
        return i+"";
    }

    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class INT extends ASMLtoken{

    int i;
    public INT(ASMLrule parent, int value) {
        this.parent=parent;
        i=value;
    }
    
    public String toSring() {
        return i+"";
    }
    @Override
    public String translate() {
        return "#"+i;
    }
}

class LABEL extends ASMLtoken{

    String name;
    public LABEL(ASMLrule parent, String name) {
        this.parent=parent;
        this.name=name;
    }
    
    public String toSring() {
        return name;
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class NIL extends ASMLtoken{

    public NIL(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return null;
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LPAREN extends ASMLtoken{

    public LPAREN(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "(";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class RPAREN extends ASMLtoken{

    public RPAREN(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return ")";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class PLUS extends ASMLtoken{

    public PLUS(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "+";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class EQUAL extends ASMLtoken{

    public EQUAL(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FEQUAL extends ASMLtoken{

    public FEQUAL(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "=.";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LE extends ASMLtoken{

    public LE(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "<=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FLE extends ASMLtoken{

    public FLE(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "<=.";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class GE extends ASMLtoken{

    public GE(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return ">=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class IF extends ASMLtoken{

    public IF(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "if";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class THEN extends ASMLtoken{

    public THEN(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "then";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ELSE extends ASMLtoken{

    public ELSE(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "else";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LET extends ASMLtoken{

    public LET(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "let";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
class IN extends ASMLtoken{

    public IN(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "in";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class DOT extends ASMLtoken{

    public DOT(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return ".";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class NEG extends ASMLtoken{

    public NEG(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "neg";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FNEG extends ASMLtoken{

    public FNEG(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "fneg";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class MEM extends ASMLtoken{

    public MEM(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "mem";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FMUL extends ASMLtoken{

    public FMUL(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "fmul";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FDIV extends ASMLtoken{

    public FDIV(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "fdiv";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FSUB extends ASMLtoken{

    public FSUB(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "fsub";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FADD extends ASMLtoken{

    public FADD(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "fadd";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ASSIGN extends ASMLtoken{

    public ASSIGN(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "<-";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ADD extends ASMLtoken{

    public ADD(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "add";
    }
    @Override
    public String translate() {
        return "ADD";
    }
}

class SUB extends ASMLtoken{

    public SUB(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "sub";
    }
    @Override
    public String translate() {
        return "SUB";
    }
}

class CALL extends ASMLtoken{

    public CALL(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "call";
    }
    @Override
    public String translate() {
        return "BL";
    }
}

class NEW extends ASMLtoken{

    public NEW(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "new";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class NOP extends ASMLtoken{

    public NOP(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "new";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class APPCLO extends ASMLtoken{

    public APPCLO(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "apply_closure";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class UNDERSC extends ASMLtoken{

    public UNDERSC(ASMLrule parent) {
        this.parent=parent;
    }
    
    public String toSring() {
        return "_";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
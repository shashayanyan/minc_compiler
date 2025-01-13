class IDENT extends ASMLtoken{

    String name;

    public IDENT(ASMLrule parent){
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public IDENT(ASMLrule parent, String name) {
        this.parent=parent;
        this.name=name;
    }
    @Override
    public String translate() {
        return name;
    }
}

class FLOAT extends ASMLtoken{

    float i;
    public FLOAT(ASMLrule parent, float value) {
        this.parent=parent;
        i=value;
    }
    @Override
    public String translate() {
        return i+"";
    }
}

class INT extends ASMLtoken{

    int i;
    public INT(ASMLrule parent, int value) {
        this.parent=parent;
        i=value;
    }
    @Override
    public String translate() {
        return i+"";
    }
}

class LABEL extends ASMLtoken{

    String name;
    public LABEL(ASMLrule parent, String name) {
        this.parent=parent;
        this.name=name;
    }
    @Override
    public String translate() {
        return name;
    }
}

class NIL extends ASMLtoken{

    public NIL(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "NULL";
    }
}

class LPAREN extends ASMLtoken{

    public LPAREN(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "(";
    }
}

class RPAREN extends ASMLtoken{

    public RPAREN(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return ")";
    }
}

class PLUS extends ASMLtoken{

    public PLUS(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "+";
    }
}

class EQUAL extends ASMLtoken{

    public EQUAL(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "=";
    }
}

class FEQUAL extends ASMLtoken{

    public FEQUAL(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "=.";
    }
}

class LE extends ASMLtoken{

    public LE(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "<=";
    }
}

class FLE extends ASMLtoken{

    public FLE(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "<=.";
    }
}

class GE extends ASMLtoken{

    public GE(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return ">=";
    }
}

class IF extends ASMLtoken{

    public IF(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "if";
    }
}

class THEN extends ASMLtoken{

    public THEN(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "then";
    }
}

class ELSE extends ASMLtoken{

    public ELSE(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "else";
    }
}

class LET extends ASMLtoken{

    public LET(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "let";
    }
}
class IN extends ASMLtoken{

    public IN(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "in";
    }
}

class DOT extends ASMLtoken{

    public DOT(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return ".";
    }
}

class NEG extends ASMLtoken{

    public NEG(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "neg";
    }
}

class FNEG extends ASMLtoken{

    public FNEG(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "fneg";
    }
}

class MEM extends ASMLtoken{

    public MEM(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "mem";
    }
}

class FMUL extends ASMLtoken{

    public FMUL(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "fmul";
    }
}

class FDIV extends ASMLtoken{

    public FDIV(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "fdiv";
    }
}

class FSUB extends ASMLtoken{

    public FSUB(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "fsub";
    }
}

class FADD extends ASMLtoken{

    public FADD(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "fadd";
    }
}

class ASSIGN extends ASMLtoken{

    public ASSIGN(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "<-";
    }
}

class ADD extends ASMLtoken{

    public ADD(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "add";
    }
}

class SUB extends ASMLtoken{

    public SUB(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "sub";
    }
}

class CALL extends ASMLtoken{

    public CALL(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "call";
    }
}

class NEW extends ASMLtoken{

    public NEW(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "new";
    }
}

class NOP extends ASMLtoken{

    public NOP(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "new";
    }
}

class APPCLO extends ASMLtoken{

    public APPCLO(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "apply_closure";
    }
}

class UNDERSC extends ASMLtoken{

    public UNDERSC(ASMLrule parent) {
        this.parent=parent;
    }
    @Override
    public String translate() {
        return "_";
    }
}
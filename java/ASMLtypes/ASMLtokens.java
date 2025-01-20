class IDENT extends ASMLtoken{

    String name;

    public IDENT(String name) {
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
    public FLOAT(float value) {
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
    public INT(int value) {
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
    public LABEL(String name) {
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

 
    public String toSring() {
        return null;
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LPAREN extends ASMLtoken{

    public String toSring() {
        return "(";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class RPAREN extends ASMLtoken{
    
    public String toSring() {
        return ")";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class PLUS extends ASMLtoken{


    
    public String toSring() {
        return "+";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class EQUAL extends ASMLtoken{


    public String toSring() {
        return "=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FEQUAL extends ASMLtoken{

    public String toSring() {
        return "=.";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LE extends ASMLtoken{
    
    public String toSring() {
        return "<=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FLE extends ASMLtoken{


    
    public String toSring() {
        return "<=.";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class GE extends ASMLtoken{

    
    public String toSring() {
        return ">=";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class IF extends ASMLtoken{
  
    public String toSring() {
        return "if";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class THEN extends ASMLtoken{
   
    public String toSring() {
        return "then";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ELSE extends ASMLtoken{
 
    public String toSring() {
        return "else";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class LET extends ASMLtoken{
  
    public String toSring() {
        return "let";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
class IN extends ASMLtoken{
   
    public String toSring() {
        return "in";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class DOT extends ASMLtoken{
   
    public String toSring() {
        return ".";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class NEG extends ASMLtoken{
   
    public String toSring() {
        return "neg";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FNEG extends ASMLtoken{
   
    public String toSring() {
        return "fneg";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class MEM extends ASMLtoken{
   
    public String toSring() {
        return "mem";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FMUL extends ASMLtoken{

    public String toSring() {
        return "fmul";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FDIV extends ASMLtoken{
  
    public String toSring() {
        return "fdiv";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FSUB extends ASMLtoken{
  
    public String toSring() {
        return "fsub";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class FADD extends ASMLtoken{
 
    public String toSring() {
        return "fadd";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ASSIGN extends ASMLtoken{
   
    public String toSring() {
        return "<-";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class ADD extends ASMLtoken{
 
    public String toSring() {
        return "add";
    }
    @Override
    public String translate() {
        return "ADD";
    }
}

class SUB extends ASMLtoken{
 
    public String toSring() {
        return "sub";
    }
    @Override
    public String translate() {
        return "SUB";
    }
}


class MUL extends ASMLtoken{
 
    public String toSring() {
        return "mul";
    }
    @Override
    public String translate() {
        return "MUL";
    }
}

class DIV extends ASMLtoken{
 
    public String toSring() {
        return "div";
    }
    @Override
    public String translate() {
        return "SDIV";
    }
}

class CALL extends ASMLtoken{
   
    public String toSring() {
        return "call";
    }
    @Override
    public String translate() {
        return "BL";
    }
}

class NEW extends ASMLtoken{
 
    public String toSring() {
        return "new";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class NOP extends ASMLtoken{
 
    public String toSring() {
        return "new";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class APPCLO extends ASMLtoken{
  
    public String toSring() {
        return "apply_closure";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

class UNDERSC extends ASMLtoken{
  
    public String toSring() {
        return "_";
    }
    @Override
    public String translate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
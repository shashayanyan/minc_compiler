class IDENT extends ASMLtoken{

    String name;

    public IDENT(String name) {
        this.name=name;
    }
    
    public String toSring() {
        return name;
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


}

class INT extends ASMLtoken{

    int i;
    public INT(int value) {
        i=value;
    }
    
    public String toSring() {
        return i+"";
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

}

class NIL extends ASMLtoken{

 
    public String toSring() {
        return null;
    }

}

class LPAREN extends ASMLtoken{

    public String toSring() {
        return "(";
    }

}

class RPAREN extends ASMLtoken{
    
    public String toSring() {
        return ")";
    }

}

class PLUS extends ASMLtoken{ 
    public String toSring() {
        return "+";
    }

}

class EQUAL extends ASMLtoken{


    public String toSring() {
        return "=";
    }

}

class FEQUAL extends ASMLtoken{

    public String toSring() {
        return "=.";
    }

}

class LE extends ASMLtoken{
    
    public String toSring() {
        return "<=";
    }

}

class FLE extends ASMLtoken{


    
    public String toSring() {
        return "<=.";
    }

}

class GE extends ASMLtoken{

    
    public String toSring() {
        return ">=";
    }

}

class IF extends ASMLtoken{
  
    public String toSring() {
        return "if";
    }

}

class THEN extends ASMLtoken{
   
    public String toSring() {
        return "then";
    }

}

class ELSE extends ASMLtoken{
 
    public String toSring() {
        return "else";
    }

}

class LET extends ASMLtoken{
  
    public String toSring() {
        return "let";
    }

}
class IN extends ASMLtoken{
   
    public String toSring() {
        return "in";
    }

}

class DOT extends ASMLtoken{
   
    public String toSring() {
        return ".";
    }

}

class NEG extends ASMLtoken{
   
    public String toSring() {
        return "neg";
    }

}

class FNEG extends ASMLtoken{
   
    public String toSring() {
        return "fneg";
    }

}

class MEM extends ASMLtoken{
   
    public String toSring() {
        return "mem";
    }

}

class FMUL extends ASMLtoken{

    public String toSring() {
        return "fmul";
    }

}

class FDIV extends ASMLtoken{
  
    public String toSring() {
        return "fdiv";
    }

}

class FSUB extends ASMLtoken{
  
    public String toSring() {
        return "fsub";
    }

}

class FADD extends ASMLtoken{
 
    public String toSring() {
        return "fadd";
    }

}

class ASSIGN extends ASMLtoken{
   
    public String toSring() {
        return "<-";
    }

}

class ADD extends ASMLtoken{
 
    public String toSring() {
        return "add";
    }

}

class SUB extends ASMLtoken{
 
    public String toSring() {
        return "sub";
    }

}


class MUL extends ASMLtoken{
 
    public String toSring() {
        return "mul";
    }

}

class DIV extends ASMLtoken{
 
    public String toSring() {
        return "div";
    }

}

class CALL extends ASMLtoken{
   
    public String toSring() {
        return "call";
    }

}

class NEW extends ASMLtoken{
 
    public String toSring() {
        return "new";
    }

}

class NOP extends ASMLtoken{
 
    public String toSring() {
        return "new";
    }

}

class APPCLO extends ASMLtoken{
  
    public String toSring() {
        return "apply_closure";
    }

}

class UNDERSC extends ASMLtoken{
  
    public String toSring() {
        return "_";
    }

}
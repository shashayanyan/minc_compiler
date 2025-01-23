class IDENT extends ASMLtoken{

    String name;

    public IDENT(String name) {
        this.name=name;
    }
    
    @Override
    public String toString() {
        return name+" ";
    }

}

class FLOAT extends ASMLtoken{

    float i;
    public FLOAT(float value) {
        i=value;
    }
    
    @Override
    public String toString() {
        return i+" ";
    }


}

class INT extends ASMLtoken{

    int i;
    public INT(int value) {
        i=value;
    }
    
    @Override
    public String toString() {
        return i+" ";
    }

}

class LABEL extends ASMLtoken{

    String name;
    public LABEL(String name) {
        this.name=name;
    }
    
    @Override
    public String toString() {
        return name+" ";
    }

}

class NIL extends ASMLtoken{

    @Override
    public String toString() {
        return null;
    }

}

class LPAREN extends ASMLtoken{

    @Override
    public String toString() {
        return "( ";
    }

}

class RPAREN extends ASMLtoken{
    
    @Override
    public String toString() {
        return ") ";
    }

}

class PLUS extends ASMLtoken{

    @Override
    public String toString() {
        return "+ ";
    }

}

class EQUAL extends ASMLtoken{

    @Override
    public String toString() {
        return "= ";
    }

}

class FEQUAL extends ASMLtoken{

    @Override
    public String toString() {
        return "=. ";
    }

}

//modified to avoid duplicate class
class LEE extends ASMLtoken{
    
    @Override
    public String toString() {
        return "<= ";
    }

}

class FLE extends ASMLtoken{


    @Override
    public String toString() {
        return "<=. ";
    }

}

class GE extends ASMLtoken{

    @Override
    public String toString() {
        return ">= ";
    }

}

class IF extends ASMLtoken{
  
    @Override
    public String toString() {
        return "if ";
    }

}

class THEN extends ASMLtoken{
   
    @Override
    public String toString() {
        return "then ";
    }

}

class ELSE extends ASMLtoken{
 
    @Override
    public String toString() {
        return "else ";
    }

}

class LET extends ASMLtoken{
  
    @Override
    public String toString() {
        return "\nlet ";
    }

}
class IN extends ASMLtoken{
   
    @Override
    public String toString() {
        return "in ";
    }

}

class DOT extends ASMLtoken{
   
    @Override
    public String toString() {
        return ". ";
    }

}

class NEG extends ASMLtoken{
   
    @Override
    public String toString() {
        return "neg ";
    }

}

class FNEG extends ASMLtoken{
   
    @Override
    public String toString() {
        return "fneg ";
    }

}

class MEM extends ASMLtoken{
   
    @Override
    public String toString() {
        return "mem ";
    }

}

class FMUL extends ASMLtoken{

    @Override
    public String toString() {
        return "fmul ";
    }

}

class FDIV extends ASMLtoken{
  
    @Override
    public String toString() {
        return "fdiv ";
    }

}

class FSUB extends ASMLtoken{
  
    @Override
    public String toString() {
        return "fsub ";
    }

}

class FADD extends ASMLtoken{
 
    @Override
    public String toString() {
        return "fadd ";
    }

}

class ASSIGN extends ASMLtoken{
   
    @Override
    public String toString() {
        return "<- ";
    }

}

class ADD extends ASMLtoken{
 
    @Override
    public String toString() {
        return "add ";
    }

}

class SUB extends ASMLtoken{
 
    @Override
    public String toString() {
        return "sub ";
    }

}


class MUL extends ASMLtoken{
 
    @Override
    public String toString() {
        return "mul ";
    }

}

class DIV extends ASMLtoken{
 
    @Override
    public String toString() {
        return "div ";
    }

}

class CALL extends ASMLtoken{
   
    @Override
    public String toString() {
        return "call ";
    }

}

class NEW extends ASMLtoken{
 
    @Override
    public String toString() {
        return "new ";
    }

}

class NOP extends ASMLtoken{
 
    @Override
    public String toString() {
        return "new ";
    }

}

class CALLCLO extends ASMLtoken{
  
    @Override
    public String toString() {
        return "apply_closure ";
    }

}

class UNDERSC extends ASMLtoken{
  
    @Override
    public String toString() {
        return "_";
    }

}
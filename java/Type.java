import java.util.*;
abstract class Type {
    private static int x = 0; // var counter
    static Type gen() {
        return new TVar("?" + x++);
    }
    
}

class TUnit extends Type { 
    @Override
    public String toString(){
        return "unit";
    }
 }

class TBool extends Type {
    @Override
    public String toString(){
        return "bool";
    }
 }

class TInt extends Type { 
    @Override
    public String toString(){
        return "int";
    }
}

class TFloat extends Type { }

class TFun extends Type { 
    List<Type> from;
    Type to;

    TFun(List<Type> f, Type t){
        this.from = f;
        this.to = t;
    }

    TFun(){
        List<Type> new_list = new ArrayList<>();
        Type t1 = Type.gen();
        this.from = new_list;
        this.to = t1;
    }

    public void addArg(Type t){
        this.from.add(t);
    }

    public void setReturnType(Type t){
        this.to = t;
    }


    @Override
    public String toString(){ // change this for a better representation
        // and probably    empty from list should be shown as Unit
        return "(" + this.from + ") -> " + this.to;
    }
}

class TTuple extends Type { }

class TArray extends Type { }

class TVar extends Type {
    String v; // variable's name
    TVar(String v) {
        this.v = v;
    }
    @Override
    public String toString() {
        return v; 
    }
}


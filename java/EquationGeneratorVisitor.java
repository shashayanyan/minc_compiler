import java.util.*;
class EquationGeneratorVisitor implements ObjVisitor<Type> {
    private final List<Equation> equations = new ArrayList<>();
    private final Env env = new Env();

    public List<Equation> getEquations() {
        return equations;
    }

    public Env getEnv(){
        return env;
    }

    public Type visit(Unit e){
        return new TUnit();
    }

    public Type visit(Int e){
        return new TInt();
    }

    public Type visit(Float e){
        return new TFloat();
    }

    public Type visit(Bool e){
        return new TBool();
    }

    public Type visit(Add e){
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);

        Type resType = new TInt();
        equations.add(new Equation(t1, new TInt()));
        equations.add(new Equation(t2, new TInt()));
        return resType;
    }

    public Type visit(Let e){
        Type t1 = e.t != null ? e.t : Type.gen();
        //e.t = t1;
        env.add(e.id.id, t1);

        Type t1Generated = e.e1.accept(this);
        equations.add(new Equation(t1, t1Generated));

        return e.e2.accept(this);
    }

    public Type visit(LetRec e){
        // deal with fd first
        //  ?env.add(e.fd.id.id, new TVar(e.fd.id.id));
        // argument types list
        List<Type> type_list = new ArrayList<>();
        if ( e.fd.args.isEmpty() ) {
            Type t2 = new TUnit();
            type_list.add(t2);
        } else {
            for (Id id : e.fd.args){
                Type t = env.get(id.id);
                if (t == null){
                    t = Type.gen();// ytfsdkjhgfsuyjfgsdv
                    env.add(id.id, t);
                }
                type_list.add(t);
                
            }
        }
        Type t1 = e.fd.e.accept(this); // this is the return type of the fuc
        Type resType = new TFun(type_list, t1);
        env.add(e.fd.id.id, resType);
        Type func_type = Type.gen();
        equations.add(new Equation(func_type, resType));
        // now we have function definition typing done
        // we got to check the expression that follows
        
        return e.e.accept(this); // type check the next parts now

    }

    public Type visit(App e){
        // we first check if the function id is valid
        // first part is just a variable name, should be in the 
        // env and then second part is just the arguments

        // var part:
        //Var func_name = (Var) (e.e);
        Type t = e.e.accept(this);
/*        if (t == null){
            throw new RuntimeException("Unbound function name: " + func_name.id.id);
        }*/

        // if we get to this point, function name is valid
        // check arguments with the call

        TFun func_type = (TFun) t;
        List<Type> args = func_type.from;
        Type return_type = func_type.to; 

        Integer expl_size = e.es.size();
        Integer argl_size = args.size();

        if (argl_size > expl_size) {
            throw new RuntimeException((argl_size - expl_size) + " arguments missing in the function call for: - " );
        } else if (argl_size < expl_size) {
            throw new RuntimeException((argl_size - expl_size) + " arguments extra in the function call for: - " );
        }

        // past this point, we check if the provided expressions have the same
        // type as expected args of the function
        for (int i = 0; i < argl_size; i++){
            Type temp_type = e.es.get(i).accept(this);

            equations.add(new Equation(temp_type, args.get(i)));

            /*if (!temp_type.getClass().equals(args.get(i).getClass())){
                //throw new RuntimeException("Argument type missmatch for function call : - " );
                // problem is here I guess, we shouldn't be really typechecking
                // just make equations ...
            }*/
        }

        // we got here? yay :D
        return return_type;

    }

    public Type visit(Var exp) {
        Type t = env.get(exp.id.id);
        if (t == null) {
            throw new RuntimeException("Unbound variable: " + exp.id.id);
        }
        return t;
    }


    public Type visit(If exp) {
        Type conditionType = exp.e1.accept(this);
        Type thenType = exp.e2.accept(this);
        Type elseType = exp.e3.accept(this);

        equations.add(new Equation(conditionType, new TBool()));
        equations.add(new Equation(thenType, elseType));

        return thenType;
    }



// to be completed
    public Type visit(Not e){
        Type t = e.e.accept(this);
        Type b = new TBool();
        equations.add(new Equation(t, b));
        return b;
    }

    public Type visit(Neg e){
        Type t = e.e.accept(this);
        Type i = new TInt();
        equations.add(new Equation(t, i));
        return i;
    }

    public Type visit(Sub e){
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);

        Type resType = new TInt();
        equations.add(new Equation(t1, new TInt()));
        equations.add(new Equation(t2, new TInt()));
        return resType;
    }

    public Type visit(FNeg e){
        return new TUnit();
    }

    public Type visit(FAdd e){
        return new TUnit();
    }

    public Type visit(FSub e){
        return new TUnit();
    }

    public Type visit(FMul e){
        return new TUnit();
    }

    public Type visit(FDiv e){
        return new TUnit();
    }

    public Type visit(Eq e){
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);
        Type resType = new TBool();

        equations.add(new Equation(t1, new TInt));
        equations.add(new Equation(t2, new TInt));
        return resType;
    }

    public Type visit(LE e){
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);
        Type resType = new TBool();

        equations.add(new Equation(t1, new TInt));
        equations.add(new Equation(t2, new TInt));
        return resType;
    }





    public Type visit(Tuple e){
        return new TUnit();
    }

    public Type visit(LetTuple e){
        return new TUnit();
    }

    public Type visit(Array e){
        return new TUnit();
    }

    public Type visit(Get e){
        return new TUnit();
    }

    public Type visit(Put e){
        return new TUnit();
    }

}
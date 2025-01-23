import java.util.*;
class EquationGeneratorVisitor implements ObjVisitor<Type> {
    private final List<Equation> equations = new ArrayList<>();
    private final Env env = new Env();

    public List<Equation> getEquations() {
        return equations;
    }

    public void printEquations(){
        System.out.println("------Equations-------");
        System.out.print("{");
        for (Equation eq : equations){
            System.out.print(eq + ", ");
        }
        System.out.println("}");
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
        /* -------------------------- versio 1.1 --------------------------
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
        */
        
        // -------------------------- version 1.2 --------------------------
        // like before we start with fd, generate a TFun, put it in env
        TFun fd_type = new TFun();
        env.add(e.fd.id.id, fd_type);

        // not sure if fd.type needs updating for now

        // move on to agrs list if empty, let it be
        // if not, then type gen for ids, add to env, add to TFun.from
        if (!e.fd.args.isEmpty()){
            for (Id id : e.fd.args){
                Type tid = env.get(id.id);
                if (tid == null){
                    Type t = Type.gen();
                    env.add(id.id, t);
                    fd_type.addArg(t);
                }
            }
        }

        // now return type is the type of the body, i.e. e.fd.e
        fd_type.setReturnType(e.fd.e.accept(this));

        // finally we proceed with the rest of the program, e.e
        return e.e.accept(this);



    }

    public Type visit(App e){ 
        /* -------------------------- version 1.1 --------------------------
        // we first check if the function id is valid
        // first part is just a variable name, should be in the 
        // env and then second part is just the arguments

        // var part:
        //Var func_name = (Var) (e.e);
        Type t = e.e.accept(this);
        if (t == null){
            throw new RuntimeException("Unbound function name: " + func_name.id.id);
        }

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
        }

        // we got here? great!
        return return_type; */

        // -------------------------- version 1.2 --------------------------
        // we first check the type for the first part, e.e
        // it should be of a valid function type, obviously!
        Type t1 = e.e.accept(this);
        if (!(t1 instanceof TFun)){
            throw new RuntimeException("Wrong function call! "+e.e + " not a valid function call");            
        }
        // it's a valid function call 
        // so let's check the second part against the arguments, e.es
        TFun t2 = (TFun) t1;
        List<Type> t2_args = t2.from;
        Type resType = t2.to;
        // check number of passed and required args
        int t2_args_size = t2_args.size();
        int app_args_size = e.es.size();
        if (t2_args_size > app_args_size){
            throw new RuntimeException((t2_args_size - app_args_size) + " arguments missing in the function call for: - ");
        } else if (app_args_size > t2_args_size){
            throw new RuntimeException((app_args_size - t2_args_size) + " arguments extra in the function call for: -");
        }
        // if equal, add each pair to equations
        for (int i = 0; i < t2_args_size; i++){
            Type app_arg_type = e.es.get(i).accept(this);
            equations.add(new Equation(app_arg_type, t2_args.get(i)));
        }

        return resType;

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

        equations.add(new Equation(t1, new TInt()));
        equations.add(new Equation(t2, new TInt()));
        return resType;
    }

    public Type visit(LE e){
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);
        Type resType = new TBool();

        equations.add(new Equation(t1, new TInt()));
        equations.add(new Equation(t2, new TInt()));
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

    public Type visit(AppCls e) {
        return null;
    }

    public Type visit(MakeCls e) {
        return null;
    }

    public Type visit(AppDir e) {
        return null;
    }

}
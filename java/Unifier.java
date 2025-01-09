import java.util.*;
class Unifier{
    private final HashMap<TVar, Type> substitutions = new HashMap<>();


    HashMap<TVar, Type> unify(List<Equation> equations){
        for (Equation eq : equations){
            unifyTypes(eq.left, eq.right);
        }
        return substitutions;
    }


    private void unifyTypes(Type t1, Type t2){
        if (t1 instanceof TVar){
            applySubstitution((TVar) t1, t2);
        } else if (t2 instanceof TVar) {
            applySubstitution((TVar) t2, t1);
        } /*else if (t1 instanceof TFun && t2 instanceof TFun) {
            unifyTypes(((TFun) t1).from, ((TFun) t2).from);
            unifyTypes(((TFun) t1).to, ((TFun) t2).to);
        } */ else if (!t1.getClass().equals(t2.getClass())){
            throw new RuntimeException("Type missmatch: " + t1 + " vs " + t2);
        }
    }


    private void applySubstitution(TVar tvar, Type replacement){
        if (substitutions.containsKey(tvar)) {
            unifyTypes(substitutions.get(tvar), replacement);
        } else {
            substitutions.put(tvar, replacement);
        }
    }

    HashMap<TVar, Type> resolution(List<Equation> eqs){
        if (eqs.isEmpty()){
            return new HashMap<TVar, Type>();
        } else {
            Equation head = eqs.get(0);
            List<Equation> tail = eqs.subList(1, eqs.size());

            // now we continue with the algorithm
            Type t1 = head.left;
            Type t2 = head.right;
            if (ignoreCase(t1, t2)){
                return resolution(tail);
            } else if (t1 instanceof TFun && t2 instanceof TFun){
                functionCaseEqUpdate(t1, t2, tail); 
            } else if (t1 instanceof TVar){
                varCaseEqUpdate((TVar) t1, t2, tail);
                HashMap<TVar, Type> temp = resolution(tail);
                TVar t3 = (TVar) t1;
                temp.put(t3, t2);
                return temp;
                //return (resolution(tail)).put(((TVar)t1, t2)); // to be checked- syntax
            } else if (t2 instanceof TVar) {
                varCaseEqUpdate((TVar) t2, t1, tail);
                HashMap<TVar, Type> temp = resolution(tail);
                TVar t3 = (TVar) t2;
                temp.put(t3, t1);
                return temp;
                //return (resolution(tail)).put(((TVar)t2, t1)); // to be checked
            } else if (clearlyNonUnifiable(t1,t2)){
                throw new RuntimeException("type missmatch for " + t1 + " and " + t2);
            } else {
                // what other cases are there? to be completed
                return resolution(tail);
            }
        }

        return new HashMap<TVar, Type>();
    }

    // if the equation is of type (t=t) where t = {int,bool,float,unit}
    private boolean ignoreCase(Type t1, Type t2){
        if ((t1 instanceof TInt && t2 instanceof TInt) || 
            (t1 instanceof TBool && t2 instanceof TBool) ||
            (t1 instanceof TFloat && t2 instanceof TFloat) ||
            (t1 instanceof TUnit && t2 instanceof TUnit)
        ){
            return true;
        } else {
            return false;
        }
    }

    private void functionCaseEqUpdate(Type t1, Type t2, List<Equation> eqs){
        TFun tf1 = (TFun) t1;
        TFun tf2 = (TFun) t2;

        //first we add return types to list
        eqs.add(0, new Equation(tf1.to, tf2.to));
        
        // if arg list is empty, we are done else :
        if (!tf1.from.isEmpty() && !tf2.from.isEmpty()){
            // they have arg lists
            // we check the numbers first, if different error

            if (tf1.from.size() != tf2.from.size()){
                throw new RuntimeException("Unification FAILURE for " + tf1 + " and " + tf2);
            }

            // now we add all the args to list
            for (int i = 0; i < tf1.from.size(); i++){
                eqs.add(0, new Equation(tf1.from.get(i), tf2.from.get(i)));
            }
        }
    }

    // replace all occurances of tv in eqs with t1
    private void varCaseEqUpdate(TVar tv, Type t1, List<Equation> eqs){
        for (Equation eq: eqs){
            eq.left = replaceOcc(tv, t1, eq.left);
            eq.right = replaceOcc(tv, t1, eq.right);
        }
    }


    // replace all occurances of tv in t2 with t1
    private Type replaceOcc(TVar tv, Type t1, Type t2){
        // first case, it's another Var we working on
        if (t2 instanceof TVar){
            // it is a var we are going to replace
            // so we check if the same var as tv
            // if so we replace, if not, we do nothing
            TVar t3 = (TVar) t2;
            if (t3.equals(tv)) { //might have to check this, just replace with the string maybe?
                return t1;
            } else {
                return t2;
            }
        }

        // more complicated case now: it's a function type in which
        // we are going to replace occurances
        else if (t2 instanceof TFun){
            TFun t3 = (TFun) t2;
            List<Type> arg_types = t3.from;
            List<Type> new_arg_types = new ArrayList<>();

            // go through args, apply the replacement to each
            for (Type arg_t : arg_types){
                Type temp_type = replaceOcc(tv, t1, arg_t);
                new_arg_types.add(temp_type);
            }
            
            // update args
            t3.from = new_arg_types;
            // update return 
            t3.to = replaceOcc(tv, t1, t3.to);

            return t3; // should it be t2 again??????
        }

        // if not a var or a fun, then no replacement here
        else {
            return t2; // return as it was, no change needed
        }
    }

    // if t1, t2 are from different basic types
    private boolean clearlyNonUnifiable(Type t1, Type t2){
        if ((t1 instanceof TInt && (t2 instanceof TBool || t2 instanceof TFloat || t2 instanceof TUnit))||
            (t1 instanceof TBool && (t2 instanceof TInt || t2 instanceof TFloat || t2 instanceof TUnit))||
            (t1 instanceof TFloat && (t2 instanceof TInt || t2 instanceof TBool || t2 instanceof TUnit))||
            (t1 instanceof TUnit && (t2 instanceof TInt || t2 instanceof TBool || t2 instanceof TFloat))){
                return true;
            } else {
                return false;
            }
    }

}
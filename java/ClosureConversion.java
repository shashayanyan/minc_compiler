import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClosureConversion implements ObjVisitor<Exp> {
    List<FunDef> toplevel = new ArrayList<>();
    private Set<String> knownFunctions = new HashSet<>();

    private Id genLabel(String funcName) {
        return new Id("_" + funcName);
    }

    public boolean isCapturedAsValue(Id funcName, Exp body) {
        // checks if funcName appears as a Var in 'body'
        Set<Id> fv = freeVars(body, List.of());
        return fv.contains(funcName);
    }

    public List<Id> extendedParams(List<Id> params, Set<Id> fvs) {
        Set<Id> seen = new HashSet<>(params);
        List<Id> newParams = new ArrayList<>(params);
        for (Id fv : fvs) {
            if (!seen.contains(fv)) {
                newParams.add(fv);
                seen.add(fv);
            }
        }
        return newParams;
    }

    public Set<Id> freeVars(Exp e, List<Id> params) {
        if (e instanceof Var) {
            Var v = (Var) e;
            // If v.id is not in params, it's a free variable.
            if (!params.contains(v.id)) {
                // Return a new HashSet with just v.id
                Set<Id> result = new HashSet<>();
                result.add(v.id);
                System.out.println("freeVars(Var "+v.id+ ", "+params+") => " + result);
                return result;
            } else {
                return new HashSet<>();
            }
        } 
        else if (e instanceof Let) {
            Let letExp = (Let) e;
            // Free vars in e1
            Set<Id> fvE1 = freeVars(letExp.e1, params);
    
            // Extend params for e2
            Set<Id> extendedParams = new HashSet<>(params);
            extendedParams.add(letExp.id);
    
            // Free vars in e2
            Set<Id> fvE2 = freeVars(letExp.e2, new ArrayList<>(extendedParams));
    
            // Union them
            fvE1.addAll(fvE2);
            return fvE1;
        } 
        else if (e instanceof LetRec) {
            LetRec lr = (LetRec) e;
            FunDef fd = lr.fd;
    
            // Extend params with the function name + parameters
            List<Id> extendedEnv = new ArrayList<>(params);
            extendedEnv.add(fd.id);
            extendedEnv.addAll(fd.args);
    
            // Free variables in the function body
            Set<Id> fvFuncBody = freeVars(fd.e, extendedEnv);
    
            // Free variables in the outer body
            Set<Id> fvOuterBody = freeVars(lr.e, extendedEnv);
    
            // Combine them
            fvFuncBody.addAll(fvOuterBody);
            System.out.println("freeVars(LetRec) => " + fvFuncBody);
            return fvFuncBody;
        } 
        else if (e instanceof App) {
            App appExp = (App) e;
            // Free variables in the function expression
            Set<Id> fvFunc = freeVars(appExp.e, params);
    
            // Free variables in each argument
            for (Exp arg : appExp.es) {
                fvFunc.addAll(freeVars(arg, params));
            }
            return fvFunc;
        } 
    
        // Default for constants or unsupported expressions
        return new HashSet<>();
    }
    

    private Exp rewriteFuncBody(Exp funcBody, List<Id> originalParams, Set<Id> fvs) {
        return funcBody;
    }
    



    @Override
    public Exp visit(Unit e) {
        return e;
    }

    @Override
    public Exp visit(Bool e) {
        return e;
    }

    @Override
    public Exp visit(Int e) {
        return e;
    }

    @Override
    public Exp visit(Float e) {
        return e;
    }

    @Override
    public Exp visit(Var e) {
        return e;
    }

    @Override
    public Exp visit(Add e) {
        Exp convertedLeft = e.e1.accept(this);
        Exp convertedRight = e.e2.accept(this);

        // Return a new Add node with the converted subexpressions
        return new Add(convertedLeft, convertedRight);
    }

    @Override
    public Exp visit(Sub e) {
        Exp convertedLeft = e.e1.accept(this);
        Exp convertedRight = e.e2.accept(this);

        // Return a new Sub node with the converted subexpressions
        return new Sub(convertedLeft, convertedRight);
    }

    @Override
    public Exp visit(Eq e) {
        Exp convertedLeft = e.e1.accept(this);
        Exp convertedRight = e.e2.accept(this);

        // Return a new Eq node with the converted subexpressions
        return new Eq(convertedLeft, convertedRight);
    }

    @Override
    public Exp visit(LE e) {
        Exp convertedLeft = e.e1.accept(this);
        Exp convertedRight = e.e2.accept(this);

        // Return a new LE node with the converted subexpressions
        return new LE(convertedLeft, convertedRight);
    }

    @Override
    public Exp visit(If e) {
        Exp convertedCond = e.e1.accept(this);
        Exp convertedThen = e.e2.accept(this);
        Exp convertedElse = e.e3.accept(this);
        return new If(convertedCond, convertedThen, convertedElse);
    }

    @Override
    public Exp visit(Let e) {
        Exp convertedRhs = e.e1.accept(this);
        Exp convertedBody = e.e2.accept(this);

        return new Let(e.id, e.t, convertedRhs, convertedBody);
    }

    @Override
    public Exp visit(Not e) {
        Exp convertedExp = e.e.accept(this);
        return new Not(convertedExp);
    }

    @Override
    public Exp visit(Neg e) {
        Exp convertedExp = e.e.accept(this);
        return new Neg(convertedExp);
    }

    @Override
    public Exp visit(LetRec e) {
        throw new NotYetImplemented();
        // 1) Extract function’s name, parameters, body
        Id funcName = e.fd.id;
        List<Id> params = e.fd.args;
        Exp funcBody = e.fd.e;
        knownFunctions.add(funcName.id);

        // 2) CC the function body
        Exp convertedFuncBody = funcBody.accept(this);
        FunDef func = new FunDef(funcName, new TFun(), params, convertedFuncBody);
        toplevel.add(new FunDef(funcName, new TFun(), params, convertedFuncBody));
        System.out.println("177 added to toplevel: " + func.print(func));
        // 3) Check free vars
        Set<Id> fvs = freeVars(convertedFuncBody, params);
        boolean needsClosure = !fvs.isEmpty() || isCapturedAsValue(funcName, e.e);

        if (needsClosure) {
            knownFunctions.remove(funcName.id);
            Id funcLabel = genLabel(funcName.id);

            List<Id> exParams = extendedParams(params, fvs);
            FunDef topLevelFunc = new FunDef(
                    funcLabel,
                    new TFun(),
                    exParams,
                    rewriteFuncBody(convertedFuncBody, params, fvs));
            System.out.println("DEBUG extendedParams -> " + exParams);
            toplevel.add(topLevelFunc);
            System.out.println("193 Added to toplevel: " + topLevelFunc.print(topLevelFunc));

            Exp convertedOuterBody = e.e.accept(this);
            return new Let(
                    funcName,
                    new TInt(),
                    new MakeCls(funcLabel, new ArrayList<>(fvs)),
                    convertedOuterBody);
        } else {
            Id funcLabel = genLabel(funcName.id);
            FunDef topLevelFunc = new FunDef(funcLabel, new TFun(), params, convertedFuncBody);
            toplevel.add(topLevelFunc);
            System.out.println("207 Added to toplevel: " + topLevelFunc.print(topLevelFunc));

            Exp convertedOuterBody = e.e.accept(this);
            return convertedOuterBody;
        }
    }

    @Override
    public Exp visit(App e) {
        Exp convertedFunc = e.e.accept(this);
        List<Exp> convertedArgs = new ArrayList<>();
        for (Exp arg : e.es) {
            convertedArgs.add(arg.accept(this));
        }

        if (convertedFunc instanceof Var) {
            Var v = (Var) convertedFunc;
            if (knownFunctions.contains(v.id.id)) {
                // direct call
                Id funcLabel = new Id("_" + v.id.id);
                return new AppDir(funcLabel, convertedArgs);
            }
        }
        // closure call
        return new AppCls(convertedFunc, convertedArgs);
    }

    @Override
    public Exp visit(Tuple e) {
        List<Exp> convertedElements = new ArrayList<>();
        for (Exp element : e.es) {
            convertedElements.add(element.accept(this));
        }
        return new Tuple(convertedElements);
    }

    @Override
    public Exp visit(LetTuple e) {
        Exp convertedTupleExp = e.e1.accept(this);
        Exp convertedBody = e.e2.accept(this);
        return new LetTuple(e.ids, e.ts, convertedTupleExp, convertedBody);
    }

    @Override
    public Exp visit(Array e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(Get e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(Put e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(FNeg e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(FAdd e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(FSub e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(FMul e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(FDiv e) {
        // Implementation here
        return e;
    }

    @Override
    public Exp visit(MakeCls e) {
        return e;
    }

    @Override
    public Exp visit(AppDir e) {
        return e;
    }

    @Override
    public Exp visit(AppCls e) {
        return e;
    }
}

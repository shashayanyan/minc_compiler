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

    public Set<Id> freeVars(Exp e, List<Id> params) { // a function has a free variable if it is not in the parameters
        if (e instanceof Var) {
            Var v = (Var) e;
            if (!params.contains(v.id)) {
                return Set.of(v.id); // v is a free variable
            } else {
                return Set.of();
            }
        } else if (e instanceof Let) {
            Let letExp = (Let) e;
            Set<Id> fvE1 = new HashSet<>(freeVars(letExp.e1, params)); // free vars in e1
            Set<Id> extendedParams = new HashSet<>(params);
            extendedParams.add(letExp.id); // add the new binding to the params
            Set<Id> fvE2 = new HashSet<>(freeVars(letExp.e2, new ArrayList<>(extendedParams))); // free vars in e2
            fvE1.addAll(fvE2); // union of free vars in e1 and e2
            return fvE1;
        } else if (e instanceof LetRec) {
            LetRec lr = (LetRec) e;
            FunDef fd = lr.fd;

            // Function name and parameters are bound in their respective scopes
            List<Id> extendedEnv = new ArrayList<>(params);
            extendedEnv.add(fd.id);
            extendedEnv.addAll(fd.args);

            // Free variables in the function body
            Set<Id> fvFuncBody = freeVars(fd.e, extendedEnv);

            // Free variables in the body after 'in'
            Set<Id> fvOuterBody = freeVars(lr.e, extendedEnv);

            // Combine free vars from both parts
            fvFuncBody.addAll(fvOuterBody);
            return fvFuncBody;
        } else if (e instanceof App) {
            App appExp = (App) e;
            Set<Id> fvFunc = freeVars(appExp.e, params);
            for (Exp arg : appExp.es) {
                fvFunc.addAll(freeVars(arg, params));
            }
            return fvFunc;
        } else {
            Set<Id> result = new HashSet<>();
            // Handle other cases like Add, If, etc., similarly
            System.out.println("freeVars for " + e + ": " + result);
            
        }
        return result; // Default for constants or unsupported cases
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

            FunDef topLevelFunc = new FunDef(
                    funcLabel,
                    new TFun(),
                    extendedParams(params, fvs),
                    rewriteFuncBody(convertedFuncBody, params, fvs));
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

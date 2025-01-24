import java.util.List;


/* 8=============================================================================8
 * 
 *                              ASML Conversion file
 * 
 *  Content           : methods from ObjVisitor redifined
 *  Output            : ASMLTokens.java classes or ASMLRules.java classes
 * 
 *  Implemented following : ASML.html, ASMLRules, ASMLTokens 
 * 
 *  8============================================================================8
 */ 



/*
 * ident_or_imm:
Y| INT
Y| IDENT

exp:
Y| NOP
| LPAREN exp RPAREN
Y| INT
Y| IDENT
| LABEL
| NEG IDENT
X FNEG IDENT
X FADD IDENT IDENT
X FSUB IDENT IDENT
X FMUL IDENT IDENT
X FDIV IDENT IDENT
| NEW ident_or_imm
Y| ADD IDENT ident_or_imm
Y| SUB IDENT ident_or_imm
| MEM LPAREN IDENT PLUS ident_or_imm RPAREN
| MEM LPAREN IDENT PLUS ident_or_imm RPAREN ASSIGN IDENT
| IF IDENT EQUAL ident_or_imm THEN asmt ELSE asmt
| IF IDENT LE ident_or_imm THEN asmt ELSE asmt
| IF IDENT GE ident_or_imm THEN asmt ELSE asmt
| IF IDENT FEQUAL IDENT THEN asmt ELSE asmt
| IF IDENT FLE IDENT THEN asmt ELSE asmt
Y| CALL LABEL formal_args
Y| CALLCLO IDENT formal_args

asmt:
| LPAREN asmt RPAREN
| LET IDENT EQUAL exp IN asmt
| exp

formal_args:
| IDENT formal_args
| IDENT
| NIL

fundefs:
| LET UNDERSC EQUAL asmt
X LET LABEL EQUAL FLOAT fundefs
Y| LET LABEL formal_args EQUAL asmt fundefs

toplevel:
|  fundefs
 */



public class ASMLConversion implements ObjVisitor<ASML> {
    

    private exp encapsulate_up_to_exp(Exp e){
        exp e1;
        switch (e.accept(this)) {
            case exp bod -> e1=bod;
            case INT i -> e1 = new exp(i);
            case IDENT id -> e1 = new exp(id);
            case asmt a -> {
                if (a.childrens[0] instanceof exp ex) e1=ex;
                else throw new AssertionError(a.childrens[0].getClass()+"\n"+ a);
            }
            case ASML err -> throw new AssertionError(err.getClass()+"\n"+ err);
        }
        return e1;
    }

    private asmt encapsulate_up_to_asmt(Exp e){
        asmt e1;
        switch (e.accept(this)) {
            case asmt bod -> e1 = bod;
            case exp bod -> e1 = new asmt(bod);
            case INT i -> e1 = new asmt(new exp(i));
            case IDENT id -> e1 = new asmt(new exp(id));
            case ASML err -> throw new AssertionError(err.getClass()+"\n"+ err);
        }
        return e1;
    }


    //NOP
    @Override
    public NOP visit(Unit e) {
        
        return new NOP();
    }


    //INT
    @Override
    public INT visit(Int e) {
        // Integer literal
        return new INT(e.i);
    }

    //IDENT
    @Override
    public IDENT visit(Var e) {
        
        return new IDENT(e.id.id);
    }

   //LET IDENT EQUAL exp IN asmt
    @Override
    public asmt visit(Let e) {
        // let x = e1 in e2

        exp e1 = encapsulate_up_to_exp(e.e1);
        asmt e2 = encapsulate_up_to_asmt(e.e2);

            return new asmt(new LET(), new IDENT(e.id.id), new EQUAL(), e1, new IN(), e2);
    }

    //ADD IDENT ident_or_imm
    @Override
    public exp visit(Add e) {
        try{
        if (e.e1.accept(this) instanceof IDENT id1){
            
            switch (e.e2.accept(this)) {
                case IDENT id2 -> {
                    return new exp(new ADD(), id1, new ident_or_imm(id2));
                }
                case INT i -> {    
                    return new exp(new ADD(), id1, new ident_or_imm(i));
                }
                default -> {
                    throw new IllegalArgumentException();
                }
            }
        }
        } catch (Exception ex) {
            System.out.println("Error in ASMLConversion.java method visit(Add e)");
        }
        return null; //shouldn't append
    }

    //SUB IDENT ident_or_imm
    @Override
    public exp visit(Sub e) {
        try{
            if (e.e1.accept(this) instanceof IDENT id1){
                
                switch (e.e2.accept(this)) {
                    case IDENT id2 -> {
                        return new exp(new SUB(), id1, new ident_or_imm(id2));
                    }
                    case INT i -> {    
                        return new exp(new SUB(), id1, new ident_or_imm(i));
                    }
                    default -> {
                        throw new IllegalArgumentException();
                    }
                }
            }
            } catch (Exception ex) {
                System.out.println("Error in ASMLConversion.java method visit(Add e)");
            }
            return null; //shouldn't append
    }

    // ** Not defined in the syntax because it's converted to INT **
    @Override
    public INT visit(Bool e) {
        if (e instanceof Bool) {
            boolean b = e.b;
            if (b) {
                return new INT(1);
            } else {
                return new INT(0);
            }
        }
        System.out.println("Error in ASMLConversion.java method visit(Bool e)");
        return null;
    }

    @Override
    public exp visit(Neg e) {
        if (e.e.accept(this) instanceof IDENT id) {
            return new exp(new NEG(), id);
        }
        return null; //shouldn't append
    }

    @Override
    public exp visit(FNeg e) {

        return null; //shouldn't append
    }

    @Override
    public exp visit(FAdd e) {
        if (e.e1.accept(this) instanceof IDENT id1 && e.e2.accept(this) instanceof IDENT id2) {
            return new exp(new FADD(), id1, id2);
        }
        return null; //shouldn't append
    }

    @Override
    public  exp visit(FSub e) {
        if (e.e1.accept(this) instanceof IDENT id1 && e.e2.accept(this) instanceof IDENT id2) {
            return new exp(new FSUB(), id1, id2);
        }
        return null; //shouldn't append
    }

    @Override
    public exp visit(FMul e) {
        if (e.e1.accept((this)) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FMUL(), (IDENT)e.e1.accept(this), (IDENT)e.e2.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public exp visit(FDiv e) {
        if (e.e1.accept((this)) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FDIV(), (IDENT)e.e1.accept(this), (IDENT)e.e2.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public LEE visit(LE e) {

        return new LEE();
    }

    @Override
    public EQUAL visit(Eq e) {
        return new EQUAL();
    }

    // ** Unchanged because not done in our compiler
    @Override
    public ASML visit(Float e) {
        System.out.println("Not expected in ASMLConversion.java method visit(Float e) used");
        return null;
    }

    // -- All other methods can be empty stubs, since we are not doing them in ARMGenerator -

    //CALL LABEL formal_args
    //CALLCL0 IDENT formal_args
    @Override
    public exp visit(App e) {

        //Build formal_args from the argument list (e.es)
        formal_args argsNode = null;
        for (int i = e.es.size() - 1; i >= 0; i--) {
            Exp arg = e.es.get(i);
            ASML processedArg = arg.accept(this);

            if (!(processedArg instanceof IDENT)) {
                throw new RuntimeException("Invalid argument type: " + processedArg + " in ASMLConversion.java method visit(App e)");
            }

            argsNode = new formal_args((IDENT) processedArg, argsNode);
        }

        //Validate the function being called
        switch(e.e.accept(this)){
            case LABEL func -> {
                return new exp( new CALL(), func, argsNode);
            }
            case IDENT closure ->{
                return new exp( new CALLCLO(), closure, argsNode);
            }
            default -> {
                return null;
            }
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //LET UNDERSCORE EQUALS asmt
    //LET LABEL format_args EQUALS asmt fundefs
    @Override
    public fundefs visit(LetRec e) {
       // Case: LET UNDERSCORE EQUAL asmt
       if (e.fd.id.toString().equals("_")) {
            return new fundefs(new LET(), new UNDERSC(), new EQUAL(), (asmt)e.fd.e.accept(this));
       } else {
            //Case: LET LABEL formal_args EQUAL asmt fundefs
            //Convert function ID to LABEL
            LABEL funcLabel = new LABEL(e.fd.id.toString());
            //Use getFormalArgs to construct the formal_args
            formal_args argsNode = getFormalArgs(e.fd.args);
            //Process the function body (asmt)
            ASML processedAsmt = e.fd.e.accept(this);
            //Process the remaining fundefs (e.e)
            ASML restFundefs = e.e.accept(this);
            //Construct and return the ASML fundefs
            return new fundefs(new LET(), funcLabel, argsNode, new EQUAL(), (asmt) processedAsmt, (fundefs) restFundefs);
        }
    }

    // Construct formal_args recursively
    formal_args getFormalArgs(List<Id> args) {
        if (args.isEmpty()) {
            return new formal_args(new NIL());
        } else {
            // Initialize with the first argument
            formal_args result = new formal_args(new IDENT(args.get(0).id));
            for (int i = 1; i < args.size(); i++) {
                result = getFormalArgsHelper(result, args.get(i));
            }
            return result;
        }
    }

    // Helper to add an argument to formal_args
    formal_args getFormalArgsHelper(formal_args fa, Id arg) {
        return new formal_args(new IDENT(arg.id), fa);
    }

    //handle conditional statments
    @Override
    public exp visit(If e) {

        IDENT cond1 ;
        ident_or_imm cond2;

        switch (e.e1) {
            case LE co -> {
                cond1 = (IDENT) co.e1.accept(this);
                switch(co.e1.accept(this)){
                    case IDENT id -> cond2 = new ident_or_imm(id);
                    case INT i -> cond2 = new ident_or_imm(i);
                    default -> throw new AssertionError();
                }
                return new exp(new IF(), cond1, (LEE) co.accept(this), cond2, new THEN(), (asmt) e.e2.accept(this), new ELSE(), (asmt) e.e2.accept(this));
            }
            case Eq co -> {
                cond1 = (IDENT) co.e1.accept(this);
                switch(co.e1.accept(this)){
                    case IDENT id -> cond2 = new ident_or_imm(id);
                    case INT i -> cond2 = new ident_or_imm(i);
                    default -> throw new AssertionError();
                }
                return new exp(new IF(), cond1, (EQUAL) co.accept(this), cond2, new THEN(), (asmt) e.e2.accept(this), new ELSE(), (asmt) e.e2.accept(this));
            }
            case Neg coTemp -> {
                if ( coTemp.e instanceof LE co){
                    cond1 = (IDENT) co.e1.accept(this);
                    switch(co.e1.accept(this)){
                        case IDENT id -> cond2 = new ident_or_imm(id);
                        case INT i -> cond2 = new ident_or_imm(i);
                        default -> throw new AssertionError();
                    }
                    return new exp(new IF(), cond1, (GE) co.accept(this), cond2, new THEN(), (asmt) e.e2.accept(this), new ELSE(), (asmt) e.e2.accept(this));                  
                }else throw new AssertionError();
            }
            default -> throw new AssertionError();
        }
    }

    @Override
    public ASML visit(Put e) {
        return null;
    }

    @Override
    public ASML visit(Array e) {
        return null;
    }

    @Override
    public ASML visit(Get e) {
        return null;
    }

    @Override
    public ASML visit(Tuple e) {
        return null;
    }

    @Override
    public ASML visit(LetTuple e) {
        return null;
    }

    @Override
    public ASML visit(Not e) {
        return null;
    }

    @Override
    public ASML visit(MakeCls e) {
        return null;
    }

    @Override
    public ASML visit(AppDir e) {
        return null;
    }

    @Override
    public ASML visit(AppCls e) {
        return null;
    }
}

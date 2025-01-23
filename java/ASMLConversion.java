import java.util.*;
import java.util.stream.Collectors;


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
| FNEG IDENT
| FADD IDENT IDENT
| FSUB IDENT IDENT
| FMUL IDENT IDENT
| FDIV IDENT IDENT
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
| LET LABEL EQUAL FLOAT fundefs
Y| LET LABEL formal_args EQUAL asmt fundefs

toplevel:
|  fundefs
 */



public class ASMLConversion implements ObjVisitor<ASML> {


    //NOP
    @Override
    public ASML visit(Unit e) {
        
        return new NOP();
    }


    //INT
    @Override
    public ASML visit(Int e) {
        // Integer literal
        return new INT(e.i);
    }

    //IDENT
    @Override
    public ASML visit(Var e) {
        
        return new IDENT(e.id.id);
    }

    //LET IDENT EQUAL exp IN asmt
    @Override
    public ASML visit(Let e) {
        // let x = e1 in e2
        ASML e1 = e.e1.accept(this);
        ASML e2 = e.e2.accept(this);
        if ((e1 instanceof exp) && (e2 instanceof asmt)) {
            return new asmt(
            new LET(), 
            new IDENT(e.id.id), 
            new EQUAL(),
            (exp)e1,
            new IN(),
            (asmt)e2
        );
        }
        return null;
        
    }

    //ADD IDENT ident_or_imm
    @Override
    public ASML visit(Add e) {
        try{
        if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new ADD(), (IDENT) e.e1.accept(this), new ident_or_imm((IDENT) e.e2.accept(this)));
        }
        else if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof INT) {
            return new exp(new ADD(), (IDENT) e.e1.accept(this), new ident_or_imm((INT) e.e2.accept(this)));
        }
        } catch (Exception ex) {
            System.out.println("Error in ASMLConversion.java method visit(Add e)");
        }
        return null; //shouldn't append
    }

    //SUB IDENT ident_or_imm
    @Override
    public ASML visit(Sub e) {
        try{
        if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new SUB(), (IDENT) e.e1.accept(this), new ident_or_imm((IDENT) e.e2.accept(this)));
        }
        else if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof INT) {
            return new exp(new SUB(), (IDENT) e.e1.accept(this), new ident_or_imm((INT) e.e2.accept(this)));
        }
        } catch (Exception ex) {
            System.out.println("Error in ASMLConversion.java method visit(Sub e)");
        }
        return null; //shouldn't append
    }

    // ** Not defined in the syntax because it's converted to INT **
    @Override
    public ASML visit(Bool e) {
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
    public ASML visit(Neg e) {
        if (e.accept(this) instanceof IDENT) {
            return new exp(new NEG(), (IDENT)e.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(FNeg e) {
        if (e.accept(this) instanceof IDENT) {
            return new exp(new FNEG(), (IDENT)e.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(FAdd e) {
        if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FADD(), (IDENT)e.e1.accept(this), (IDENT)e.e2.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(FSub e) {
    /*     if (e.e1.accept(this) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FSUB(), (IDENT) e.e1.acccept(this), (IDENT) e.e2.accept(this));
        }
    */ // The expression up there was not compiling (we had an error for no reason because all other F... are compiling, it has been removed because we don't do Float anyway)        
        return null; //shouldn't append
    }

    @Override
    public ASML visit(FMul e) {
        if (e.e1.accept((this)) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FMUL(), (IDENT)e.e1.accept(this), (IDENT)e.e2.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(FDiv e) {
        if (e.e1.accept((this)) instanceof IDENT && e.e2.accept(this) instanceof IDENT) {
            return new exp(new FDIV(), (IDENT)e.e1.accept(this), (IDENT)e.e2.accept(this));
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(LE e) {
        if (e.accept(this) instanceof LEE) {
            return new LEE();
        }
        return null; //shouldn't append
    }

    @Override
    public ASML visit(Eq e) {
        if (e.accept(this) instanceof EQUAL) {
            return new EQUAL();
        }
        return null; //shouldn't append
    }

    // ** Unchanged because not done in our compiler
    @Override
    public ASML visit(Float e) {
        System.out.println("Not expected in ASMLConversion.java method visit(Float e) used");
        return null;
    }

    // -- All other methods can be empty stubs, since we are not doing them in ARMGenerator -

    //CALL LABEL formal_args
    //NOT DONE - CALLCL0 IDENT formal_args
    @Override
    public ASML visit(App e) {
        //Validate the function being called
        if (!(e.e.accept(this) instanceof LABEL)) {
            throw new RuntimeException("Unsupported function call type: " + e.e + " in ASMLConversion.java method visit(App e)");
        }
        LABEL func = (LABEL) e.e.accept(this);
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

        //Generate and return the ASML representation
        return new exp(new CALL(), func, argsNode);
    }

    //LET UNDERSCORE EQUALS asmt
    //LET LABEL format_args EQUALS asmt fundefs
    @Override
    public ASML visit(LetRec e) {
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


    @Override
    public ASML visit(If e) {
        return null;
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

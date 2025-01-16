import java.util.HashMap;

abstract class ASML{

     public ASMLrule parent;
     //hash map for immediate translation from the code text to ASML syntax
     static final private HashMap<String, String> imediateTranslation = new HashMap(); 

     public static HashMap<String, String> getImediateTranslationHashMap(){
     // https://docs.oracle.com/cd/E19695-01/802-1947/802-1947.pdf
          imediateTranslation.put("+","ADD");
          imediateTranslation.put("-","SUB");
          imediateTranslation.put("*","SMUL");
          imediateTranslation.put("/","SDIV");
          return imediateTranslation;
    }
 
    public abstract String translate();
}

abstract class ASMLrule extends ASML{
     public ASML childrens[];

     private String operator;
     private String adress1;
     private String adress2;
     private String adress3;

     void setOperator(String s){
          operator=s;
     }
     //supposed to be a register
     void setAdress1(String s){
          adress1=s;
     }
     //supposed to be a register
     void setAdress2(String s){
          adress2=s;
     }
     //can contain two argument or no argument if need be
     void setAdress3(String s){
          adress3=s;
     }

     String getOperator(){
          return operator;
     }

     String getAdress1(){
          return adress1;
     }

     String getAdress2(){
          return adress2;
     }

     String getAdress3(){
          return adress3;
     }

     
}

abstract class ASMLtoken extends ASML{       
}


//node object to represent the minCaml code in ASML in the shape of a tree

     //parent in the AST

    /*
    private final static String LPAREN = "(";
    private final static String RPAREN = ")";
    private final static String PLUS   = "+";
    private final static String EQUAL  = "=";
    private final static String FEQUAL = "=.";
    private final static String LE     = "<=";
    private final static String FLE    = "<=.";
    private final static String GE     = ">=";
    private final static String IF     = "if";
    private final static String THEN   = "then";
    private final static String ELSE   = "else";
    private final static String LET    = "let";
    private final static String IN     = "in";
    private final static String DOT    = ".";
    private final static String NEG    = "neg";
    private final static String FNEG   = "fneg";
    private final static String MEM    = "mem";
    private final static String FMUL   = "fmul";
    private final static String FDIV   = "fdiv";
    private final static String FSUB   = "fsub";
    private final static String FADD   = "fadd";
    private final static String ASSIGN = "<-";
    private final static String ADD    = "add";
    private final static String SUB    = "sub";
    private final static String CALL   = "call";
    private final static String NEW    = "new";
    private final static String NOP    = "nop";
    private final static String APPCLO = "apply_closure";
    private final static String UNDERSC= "_";
    */
    
   
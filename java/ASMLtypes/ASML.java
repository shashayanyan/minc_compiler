
abstract class ASML{


     // Generic traversal method
     public void traverse(NodeProcessor processor) {
          processor.process(this);
     
          // If this node has children, recursively process them
          if (this instanceof ASMLrule rule && rule.childrens != null) {
               for (ASML child : rule.childrens) {
                    if (child != null) {
                    child.traverse(processor);
                    }
               }     
          }
     }
      
      
      // Functional interface for processing nodes
      @FunctionalInterface
      interface NodeProcessor {
          void process(ASML node);
      }
      
 
    public abstract String translate();
}

abstract class ASMLrule extends ASML{
     public ASML childrens[];     
}

abstract class ASMLtoken extends ASML{       
}


//node object to represent the minCaml code in ASML in the shape of a tree

     //parent in the AST

    /*



     public ASMLrule parent;
     //hash map for immediate translation from the code text to ASML syntax
     static final private HashMap<String, String> imediateTranslation = new HashMap(); 

     public void traverse(NodeProcessor processor) {
        processor.process(this);

        // If this node has children, recursively process them
        if (this instanceof ASMLrule) {
            ASMLrule rule = (ASMLrule) this;
            if (rule.childrens != null) {
                for (ASML child : rule.childrens) {
                    if (child != null) {
                        child.traverse(processor);
                    }
                }
            }
        }
    }

     public static HashMap<String, String> getImediateTranslationHashMap(){
     // https://docs.oracle.com/cd/E19695-01/802-1947/802-1947.pdf
          imediateTranslation.put("+","ADD");
          imediateTranslation.put("-","SUB");
          imediateTranslation.put("*","SMUL");
          imediateTranslation.put("/","SDIV");
          return imediateTranslation;
    }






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
    
   
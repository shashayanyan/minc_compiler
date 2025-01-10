import java.util.HashMap;


class ASMLtoken{
    //node object to represent the minCaml code in ASML in the shape of a tree

    /**
     * \/ need to be changed to be actual subtypes of the class
     */
    public String type; // operator, value, identifier, branch, ...
    public String content; //"name" of the node, token text
    public ASMLnode prevToken; //previous token in the code
    public ASMLnode nextToken; //next token in the code
    public ASMLnode rightChild; //right child in the AST , null for leaves
    public ASMLnode leftChild; //left child in the AST , null for leaves
    public ASMLnode parent; //parent in the AST

    //hash map for immediate translation from the code text to ASML syntax
    static private HashMap<String, String> imediateTranslation = new HashMap<String, String>(); 
    
    /**
     * prevToken, nextToken, rightChild, leftChild, and parent are to be set as soon as they are known
     * if there is no precToken, nextToken rightChild, leftChild, or parent, it is to be set to NULL
     */
    public ASMLtoken(String type, String content){
        this.type=type;
        this.content=content;
        this.rightChild=null;
        this.leftChild=null;

        // https://docs.oracle.com/cd/E19695-01/802-1947/802-1947.pdf

        imediateTranslation.put("+","ADD");
        imediateTranslation.put("-","SUB");
        imediateTranslation.put("*","SMUL");
        imediateTranslation.put("/","SDIV");
    }

    public static String get(String token)throws IllegalArgumentException {
        String ret = imediateTranslation.get(token);
        if (ret==null) throw new IllegalArgumentException();
        return imediateTranslation.get(token);
    }
    


}





import java.util.HashMap;

class Asml_parser_backend{

	private int lignNum;  
	
	private HashMap<String, String> instructions = new HashMap<String, String>();

	
    /**
	 * 
	 * @param program_text : the whole asml code to be translated to ARM
	 * @return ARM code
	 * @throws IllegalArgumentException when the complation fails
	 */
	public String translate_to_arm(String program_text) throws IllegalArgumentException{

		String left_to_translate=program_text;
		String output="";

		lignNum=0;
		int i;
		while(left_to_translate.length()>0) {
			i=next_line_idx(0,left_to_translate); // at the moment we suppose we can translate line by line
			output+=translate_instruction(left_to_translate.substring(0, i));
			left_to_translate=left_to_translate.substring(i);
		}


		return output;
	}

    /**
	 * @param currentIdx 
	 * @param s : the string being explored
	 * @return the index after the next token
	 */
	private int next_token_idx(int currentIdx, String s) {
		while(currentIdx<s.length()&&s.charAt(currentIdx)==' '){currentIdx++;}
		return currentIdx;
	}

	/**
	 * @param currentIdx 
	 * @param s : the string being explored
	 * @return the start index of the next line
	 */
	private int next_line_idx(int currentIdx, String s) {

		while(currentIdx+2<s.length()&&s.charAt(currentIdx)!='\r'&&s.charAt(currentIdx+1)!='\n') {
			currentIdx++;
		}
		if(currentIdx+2<s.length()) { //nextline
			return currentIdx+2;
		}else { //end of string
			return currentIdx;
		}

	}

    /**
	 * 
	 * @param instruction : a single ASML instruction
	 * @return The corresponding ARM instructions
	 * @throws IllegalArgumentException if the instruction is incorect
	 */
	private String translate_instruction(String instruction) throws IllegalArgumentException{

		String rest= instruction;
		String ret= "";
		int i=0;
		int j;

		while (i<rest.length()) {
			j=i;

			i=next_token_idx(i, rest);
			
			switch (rest.substring(j,i)){ //TODO
                case "let" : 
					int vStart = i;
					i=next_token_idx(i,rest);
					String vName= vName(rest.substring(vStart,i));
					i=next_token_idx(i,rest);
					String aExpr="";
					if(rest.charAt(i)=='='){
						aExpr= aExpr(rest.substring(i));
					}
				ret+="mov "+vName+", "+aExpr; //TODO
				break;
				case "in" :
				 	ret+="";
					break;
            }
			rest=rest.substring(i);
        }
		return ret;
    }

	private HashMap<String, String> variables = new HashMap<String, String>();
	private int numVar=0;
	String fp = "[fp, ";

	/**
	 * @param variableDescriptor : ASML variable name
	 * @return The corresponding ARM spilled variable name
	 * can be modified later when actually allocating registers
	 */
	private String vName(String variableDescriptor){

		int offset=4;
		if( variables.containsKey(variableDescriptor)){
			return variables.get(variableDescriptor);
		}else{
			numVar+=offset;
			String value=fp+numVar+']';
			variables.put(variableDescriptor, value);
			return value;
		}
	}

	private String readOperand(String exprDescriptor){
		int i = 0 ;
		i = next_token_idx(i, exprDescriptor);

		try {
			read_int(exprDescriptor);
			return exprDescriptor.substring(0,i);
		} catch (IllegalArgumentException ex) {	
			return vName(exprDescriptor.substring(0,i));
		}	
	}

	private int read_int(String exprDescriptor)throws IllegalArgumentException{
		int ret=0;
		int end = next_token_idx(0,exprDescriptor);
		if (exprDescriptor.charAt(0)=='-'){
			for(int i=1; i<end; i++){
				char l= exprDescriptor.charAt(i);
				if (l<'0' || l>'9'){
					throw new IllegalArgumentException(exprDescriptor.substring(0, end));
				}
				ret *=10;
				ret -=(int)(l-'0');
			}
		}else{
			for(int i=0; i<end; i++){
				char l= exprDescriptor.charAt(i);
				if (l<'0' || l>'9'){
					throw new IllegalArgumentException(exprDescriptor.substring(0, end));
				}
				ret *=10;
				ret +=(int)(l-'0');
			}	
		}				
		return ret;
	}

	 /**
	 * @param currentIdx 
	 * @param s : the string being explored
	 * @return the index after the next parenthesis group
	 */
	private int jump_paranthesis(int currentIdx, String rest) {	

		if (currentIdx>1&&rest.charAt(currentIdx-3)=='(') {
			int parenthesisCounter=1;
			//on cherche la fin du groupe
			for(;currentIdx<rest.length()&&parenthesisCounter!=0;currentIdx++) {
				if (rest.charAt(currentIdx)==')') {
					parenthesisCounter--;
				}else if (rest.charAt(currentIdx)=='(') {
					parenthesisCounter++;
				}
			}
			return currentIdx;
		}else {
			return -1;
		}
	}
    
}
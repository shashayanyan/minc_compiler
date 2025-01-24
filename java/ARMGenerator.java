import java.io.File;  
import java.io.FileWriter;
import java.io.IOException;

/**
 * ARMGenerator generates ARM assembly code from an ASML program.
 * Covers all constructs defined in ASMLrules.java.
 */
public class ARMGenerator {

    private final RegAllocator regAllocator;
    FileWriter writer;
    String mainLabel = generateLabel("main");
    //get the definition of mincaml functions
    String minCamlFunctions = MinCamlFunction.getFUNCDEF();

    public ARMGenerator(RegAllocator allocator) {
        this.regAllocator = allocator;
    }

    /**
     * Entry point for ARM code generation.
     * Traverses the ASML AST and emits ARM instructions.
     * 
     * @param program The root node of the ASML AST (e.g., `topLevel` node).
     */
    public void generateARMCode(topLevel program) {

        try {
            
            File file = new File("generatedARM.txt");
                try {
                  
                  if (file.createNewFile()) {
                    System.err.println("File created: " + file.getName());
                  } else {
                    System.err.println("File already exists.");
                  }
                } catch (IOException e) {
                  System.err.println("An error occurred.");
                  e.printStackTrace();
                }
            

            
            writer = new FileWriter(file);
            System.err.println("wrote in generatedARM.txt");
            
            // Initialize heap pointer
            initializeHeap();
            // Else branch
            writer.write("B " + mainLabel + " ; branch to the \"main\" label (unconditionally)\n");
            
            /* 
             *      / \
             *     / | \
             *    /__°__\
             * 
             * As we currently have no ay of determining wheter or not a native minCaml function will be used 
             * we paste at the beginning of each Assembly output all the definitions as given by the teachers
             */
            writer.write(minCamlFunctions);

            // Traverse the ASML program and emit ARM code
            processFunctionDefinition((fundefs)program.childrens[0]);

            writer.close();

            System.err.println("Successfully wrote to the file.");

          } catch (IOException e) {
            System.err.println("An error occurred.");
            e.printStackTrace();
          }
    }

    /**
     * Initializes the heap pointer at the start of the program.
     * TO CUSTOMIZE
     */
    private void initializeHeap() throws IOException{
        writer.write("LDR r12, =HEAP_BASE ; Initialize heap pointer\n");
    }

    /**
     * Processes an assignment statement (`LET`, `IN`, etc.).
     * 
     * @param statement The assignment node.
     */
    private void processAssignment(asmt statement) throws IOException{
        if (statement.childrens[0] instanceof LET) {
            // LET <variable> = <expression> IN <next_statement>
            IDENT variable = (IDENT) statement.childrens[1];
            exp expression = (exp) statement.childrens[3];

            // Allocate the variable (currently spill to stack)
            regAllocator.allocateLocalVariable(variable.name);

            // Process the expression
            processExpression(expression);

            // Store the result in the variable's location
            writer.write("STR r0, " + regAllocator.getARMRepresentation(variable.name) + " ; Storing the result \n");

            // Process the next statement (childrens[5])
            if (statement.childrens[5] != null) {
                processAssignment((asmt)statement.childrens[5]);
            }
        } else if (statement.childrens.length == 1) {
            // Direct expression
            processExpression((exp) statement.childrens[0]);
        }else if (statement.childrens[0] instanceof LPAREN){

            processAssignment((asmt)statement.childrens[1]);
        }else{
            throw  new IllegalArgumentException("incorect asmt");
        }
    }

    /**
     * Processes a function definition.
     * 
     * @param function The function definition node.
     */
    private void processFunctionDefinition(fundefs function)throws IOException {
        
        LABEL functionLabel;
        
        switch (function.childrens.length) {
            case 6 -> {
                // Function label
                functionLabel = (LABEL) function.childrens[1];
                writer.write(functionLabel.name + ":\n");

                // Prologue: Save callee-saved registers and set up stack frame
                writer.write("PUSH {r4-r11, lr} ; Save callee-saved registers\n");

                // Allocate registers for arguments (r0-r3)
                allocateFunctionArguments((formal_args) function.childrens[2]);

                // Process the function body
                processAssignment((asmt) function.childrens[4]);

                // Epilogue: Restore callee-saved registers and return
                writer.write("POP {r4-r11, pc} ; Restore callee-saved registers and return\n");

                //continue with another function definition
                processFunctionDefinition((fundefs) function.childrens[5]);
            }
            case 5 -> {
                // Function label
                functionLabel = (LABEL) function.childrens[1];
                writer.write(functionLabel.name + ":\n");

                // Prologue: Save callee-saved registers and set up stack frame
                writer.write("PUSH {r4-r11, lr} ; Save callee-saved registers\n");

                // Process the function body
                FLOAT f= (FLOAT) function.childrens[3];
                writer.write("LDR r0, #" + f + " ; Request " + f + " bytes\n");

                // Epilogue: Restore callee-saved registers and return
                writer.write("POP {r4-r11, pc} ; Restore callee-saved registers and return\n");

                //continue with another function definition
                processFunctionDefinition((fundefs) function.childrens[5]);
            }
            
            // Process the main function        
            case 4 -> {
                writer.write(mainLabel + ": ; \"main\" label\n");
                processAssignment((asmt) function.childrens[3]);
            }

            default -> throw new AssertionError(function.childrens.length);
        }
        //case LET LABEL formal_args EQUAL asmt fundefs
                
    }

    /**
     * Allocates registers for function arguments.
     * 
     * @param args The `formal_args` node.
     */
    private void allocateFunctionArguments(formal_args args) {
        formal_args arglist = args;
        int i = 0;
        for (; arglist.childrens.length==2; i++) {
            IDENT arg = (IDENT) arglist.childrens[0];
            regAllocator.allocateFunctionArgument(arg.name, i);
            arglist=(formal_args) arglist.childrens[1];
        }
        if (arglist.childrens[0] instanceof IDENT arg){
            regAllocator.allocateFunctionArgument(arg.name, i);
        }
    }

    /**
     * Processes an expression node.
     * Handles all expression types based on its children.
     * 
     * @param expression The expression node.
     */

        //TO COMPLETE
    private void processExpression(exp expression)throws IOException {
        
        switch (expression.childrens[0]) {
            case NOP _ -> writer.write("NOP\n");
            case LPAREN _ -> processExpression((exp)expression.childrens[1]);
            case INT num -> writer.write("MOV r0, #" + num.i + " ; Return an integer\n");
            case IDENT id ->  writer.write("MOV r0, " + regAllocator.getARMRepresentation(id.name) + " ; return a variable\n");
            case LABEL lbl -> writer.write("MOV r0, " + regAllocator.getARMRepresentation(lbl.name) + " ; return a label\n");
            case NEG _ -> {
                IDENT id = (IDENT) expression.childrens[1];
                writer.write("MVN r0, "+ regAllocator.getARMRepresentation(id.name) + " ; return a negated variable\n");
            }
            case NEW _ -> handleHeapAllocation(expression);
            case ADD _ -> handleBinaryOperation("ADD", expression);
            case SUB _ -> handleBinaryOperation("SUB", expression);
            case MUL _ -> handleBinaryOperation("MUL", expression);
            case DIV _ -> handleBinaryOperation("SDIV", expression);
            case MEM _ ->  handleMemoryAccess(expression);
            case IF _ -> handleConditional(expression);
            case CALL _ -> handleFunctionCall(expression);
            case CALLCLO _ -> handleClosureCall(expression);
            default -> {  
                throw new AssertionError();
            }
        }
    }


    /**
     * Handles binary operations (e.g., ADD, SUB).
     * 
     * @param operation The ARM operation ("ADD", "SUB", "MUL", "SDIV").
     * @param expression The binary operation node.
     */
    private void handleBinaryOperation(String operation, exp expression) throws IOException{
        IDENT operand1 = (IDENT) expression.childrens[1];
        ident_or_imm operand2 = (ident_or_imm) expression.childrens[2];

        // Load operands into registers (because of spill)
        writer.write("LDR r0, " + regAllocator.getARMRepresentation(operand1.name) + " ; load the first operand\n");

        //The second operand is either an integer or a variable
        switch (operand2.childrens[0]) {
            // If it's an integer we perform the operation immedatly
            case INT num -> writer.write(operation + " r0, #" + num.i + ", r0 ; Binary operation on the variable with an integer\n");
            //if it's a vairable we load it from stack
            case IDENT id ->{
                writer.write("LDR r1, " + regAllocator.getARMRepresentation(id.name) + " ; load the second operand\n");
                // then we perform the operation
                writer.write(operation + " r0, r1, r0 ; Binary operation on the two variables\n");
            } 
            default -> {  
                throw new AssertionError();
            }
        }        
    }

    /**
     * Handles heap allocation (`new` operator).
     *
     * @param expression The expression node representing a `new` array
     */

    //do tommorrow
    private void handleHeapAllocation(exp expression) throws IOException{
        IDENT variable = (IDENT) expression.childrens[1];
        int size = ((INT)expression.childrens[2]).i;
        // Allocate space on the heap
        regAllocator.allocateLocalVariable(variable.name);
        writer.write("MOV r0, #" + size + " ; Request " + size + " bytes\n");
        writer.write("MOV " + regAllocator.getARMRepresentation(variable.name) + ", r12 ; Store heap pointer\n");
        writer.write("ADD r12, r12, r0 ; Update heap pointer\n");
    }

    /**
     * Handles memory access (`mem` and `mem <-`).
     * 
     * @param expression The memory access node.
     */
    private void handleMemoryAccess(exp expression) throws IOException{
        if (expression.childrens.length == 6) {
            // Read from memory: mem(x + y)
            IDENT base = (IDENT) expression.childrens[2];
            IDENT offset = (IDENT) expression.childrens[4];

            writer.write("LDR r0, " + regAllocator.getARMRepresentation(base.name) + " ; load base\n");
            writer.write("LDR r1, " + regAllocator.getARMRepresentation(offset.name) + " ; load offset\n");
            writer.write("LDR r0, [r0, r1] ; load what's at base + offset\n");
        } else if (expression.childrens.length == 8) {
            // Write to memory: mem(x + y) <- z
            IDENT base = (IDENT) expression.childrens[2];
            IDENT offset = (IDENT) expression.childrens[4];
            IDENT value = (IDENT) expression.childrens[7];

            writer.write("LDR r0, " + regAllocator.getARMRepresentation(base.name) + " ; load base\n");
            writer.write("LDR r1, " + regAllocator.getARMRepresentation(offset.name) + " ; load offset\n");
            writer.write("LDR r2, " + regAllocator.getARMRepresentation(value.name) + " ; load value to store\n");
            writer.write("STR r2, [r0, r1] ; store value in base + offset\n");
        }
    }


    /**
     * Handles conditional statements (`if-then-else`) in ASML.
     * Supports multiple forms: EQUAL, LE, and GE conditions.
     *
     * @param expression The conditional expression node.
     */
    private void handleConditional(exp expression) throws IOException{
        // Extract the components of the conditional
        IDENT conditionVar = (IDENT) expression.childrens[1];        // Condition variable
        ASMLtoken operator = (ASMLtoken) expression.childrens[2];    // Operator (EQUAL, LE, GE)
        ident_or_imm comparisonValue = (ident_or_imm) expression.childrens[3]; // Comparison value
        asmt thenBranch = (asmt) expression.childrens[5];            // Then branch
        asmt elseBranch = (asmt) expression.childrens[7];            // Else branch

        // Generate unique labels for the branches
        String thenLabel = generateLabel("then");
        String elseLabel = generateLabel("else");
        String endLabel = generateLabel("end");

        // Load the condition variable into r0
        writer.write("LDR r0, " + regAllocator.getARMRepresentation(conditionVar.name) + " ; load the condition variable 1\n");

        // Load the comparison value into r1
        switch (comparisonValue.childrens[0]) {
            // Immediate value
            case INT num -> {
                // Immediate value
                writer.write("MOV r1, #" + num.i + " ; load the condition value\n");
                }
                // Variable (identifier) 
            case IDENT comparisonVar ->{           
            writer.write("LDR r1, " + regAllocator.getARMRepresentation(comparisonVar.name) + " ; load the condition variable 2\n");
            } 
            default -> {  
                throw new AssertionError();
            }

        }    
        // Emit comparison instruction
        writer.write("CMP r0, r1 ; compare the the conditions variables/value\n");

        // Branch based on the operator (B+<cond> label)
        switch(operator){
            case EQUAL _ -> writer.write("BEQ " + thenLabel + " ; branch if the zero flag is set (comaprison -> equal)\n");
            case GE _ -> writer.write("BGE " + thenLabel+ " ; branch if the negative flag and overflow flag are equal (comparison -> greater or equal)\n");
            case LEE _ -> writer.write("BLE " + thenLabel+ " ; branch if the negative flag and overflow flag are different (comparison -> less or equal)\n");
            default -> { 
            throw new IllegalStateException("Unsupported operator in conditional: " + operator.getClass().getSimpleName());
            }
        }

        // Else branch
        writer.write("B " + elseLabel + " ; branch to the \"else\" label (unconditionally)\n");

        // Then branch
        writer.write(thenLabel + ": ; \"then\" label\n");
        processAssignment(thenBranch);
        writer.write("B " + endLabel + " ; branch to the \"end\" label (unconditionally)\n");

        // Else branch
        writer.write(elseLabel + ": ; branch to the \"else\" label unconditionally\n");
        processAssignment(elseBranch);

        // End label
        writer.write(endLabel + ": ; \"else\" label\n");
    }


    /**
     * Handles a function call.
     * 
     * @param expression The function call node.
     */
    private void handleFunctionCall(exp expression)throws IOException {
        LABEL functionLabel = (LABEL) expression.childrens[1];
        formal_args args = (formal_args) expression.childrens[2];

        // Save caller-saved registers
        regAllocator.saveCallerSavedRegisters(writer);
        regAllocator.shiftCurrenStackOffset(36); // r4-r11 + lr : 9 words * 4

        
        // Load arguments into r0-r3
        /* 
        * /!\ may not be necessary dependending on how the function arguments are processed in the body
        * need to be checked during test
        */
        formal_args arglist = args;
        int i = 0;
        while(arglist.childrens.length==2) {
            IDENT arg = (IDENT) arglist.childrens[0];
            if(i<=3){
                writer.write("LDR r" + i + ", " + regAllocator.getARMRepresentation(arg.name) + " ; load the arguments\n");
            }else{
                throw new IllegalArgumentException("Function arguments exceed four registers.");
            }
            arglist=(formal_args) arglist.childrens[1];
            i++;
            
        }
        if (arglist.childrens[0] instanceof IDENT arg){
            if(i<=3){
                writer.write("LDR r" + i + ", " + regAllocator.getARMRepresentation(arg.name) + " ; load the last argument\n");
            }else{
                throw new IllegalArgumentException("Function arguments exceed four registers.");
            }
        }

        // Call the function
        writer.write("BL " + functionLabel.name + " ; Call to the function\n");

        // Restore caller-saved registers
        regAllocator.restoreCallerSavedRegisters(writer);
        regAllocator.shiftCurrenStackOffset(-36); // r4-r11 + lr : 9 words * 4
    }



    private void handleClosureCall(exp closureCall) {

        IDENT closureIdent = (IDENT) closureCall.childrens[1]; // The closure's identifier
        formal_args args = (formal_args) closureCall.childrens[2]; // The formal arguments

        // Load the closure's environment (first word in closure structure)
        System.err.println("LDR r4, =" + regAllocator.getARMRepresentation(closureIdent.name)); // Address of the closure
        System.err.println("LDR r5, [r4]");                 // Load the environment pointer

        // Load the function pointer (second word in closure structure)
        System.err.println("LDR r6, [r4, #4]");             // Function pointer in closure

        // Load arguments into registers r0-r3
        allocateFunctionArguments(args);

        // Call the function
        System.err.println("BLX r4"); // Branch to the function pointer
    }

    /**
     * Generates a unique label for branching.
     * 
     * @param prefix The label prefix.
     * @return A unique label string.
     */
    private String generateLabel(String prefix) {
        return prefix + "_" + System.nanoTime();
    }
}

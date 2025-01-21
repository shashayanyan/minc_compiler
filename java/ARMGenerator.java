/**
 * ARMGenerator generates ARM assembly code from an ASML program.
 * Covers all constructs defined in ASMLrules.java.
 */
public class ARMGenerator {

    private final RegAllocator regAllocator;

    public ARMGenerator(RegAllocator allocator) {
        this.regAllocator = allocator;
    }

    /**
     * Entry point for ARM code generation.
     * Traverses the ASML AST and emits ARM instructions.
     * 
     * @param program The root node of the ASML AST (e.g., `topLevel` node).
     */
    public void generateARMCode(ASML program) {
        // Initialize heap pointer
        initializeHeap();

        // Traverse the ASML program and emit ARM code
        program.traverse(this::processNode);
    }

    /**
     * Initializes the heap pointer at the start of the program.
     * TO CUSTOMIZE
     */
    private void initializeHeap() {
        System.out.println("LDR r12, =HEAP_BASE ; Initialize heap pointer");
    }

    /**
     * Processes a generic ASML node by determining its type.
     * 
     * @param node The ASML node to process.
     */
    private void processNode(ASML node) {
        if (node instanceof asmt) {
            processAssignment((asmt) node);
        } else if (node instanceof exp) {
            processExpression((exp) node);
        } else if (node instanceof fundefs) {
            processFunctionDefinition((fundefs) node);
        }
    }

    /**
     * Processes an assignment statement (`LET`, `IN`, etc.).
     * 
     * @param statement The assignment node.
     */
    private void processAssignment(asmt statement) {
        if (statement.childrens[0] instanceof LET) {
            // LET <variable> = <expression> IN <next_statement>
            IDENT variable = (IDENT) statement.childrens[1];
            exp expression = (exp) statement.childrens[3];

            // Allocate the variable (currently spill to stack)
            regAllocator.allocateLocalVariable(variable.name);

            // Process the expression
            processExpression(expression);

            // Store the result in the variable's location
            System.out.println("STR r0, " + regAllocator.getARMRepresentation(variable.name) + " ; Storing the result ");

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
    private void processFunctionDefinition(fundefs function) {
        
        LABEL functionLabel;
        
        switch (function.childrens.length) {
            
            //case LET LABEL formal_args EQUAL asmt fundefs
            case 6:
            
            // Function label
            functionLabel = (LABEL) function.childrens[1];
            System.out.println(functionLabel.name + ":");

            // Prologue: Save callee-saved registers and set up stack frame
            System.out.println("PUSH {r4-r11, lr} ; Save callee-saved registers");

            // Allocate registers for arguments (r0-r3)
            allocateFunctionArguments((formal_args) function.childrens[2]);

            // Process the function body
            processAssignment((asmt) function.childrens[4]);

            // Epilogue: Restore callee-saved registers and return
            System.out.println("POP {r4-r11, pc} ; Restore callee-saved registers and return");

            //continue with another function definition
            processFunctionDefinition((fundefs) function.childrens[5]);

                break;
            case 5:

            // Function label
            functionLabel = (LABEL) function.childrens[1];
            System.out.println(functionLabel.name + ":");

            // Prologue: Save callee-saved registers and set up stack frame
            System.out.println("PUSH {r4-r11, lr} ; Save callee-saved registers");

            // Process the function body
            FLOAT f= (FLOAT) function.childrens[3];
            System.out.println("LDR r0, #" + f + " ; Request " + f + " bytes");

            // Epilogue: Restore callee-saved registers and return
            System.out.println("POP {r4-r11, pc} ; Restore callee-saved registers and return");

            //continue with another function definition
            processFunctionDefinition((fundefs) function.childrens[5]);

            break;

            case 4:

            // Process the main function
            processAssignment((asmt) function.childrens[3]);

            default:
                throw new AssertionError();
        }
        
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
    private void processExpression(exp expression) {
        
        switch (expression.childrens[0]) {
            case NOP _ -> System.out.println("NOP\n");
            case LPAREN _ -> processExpression((exp)expression.childrens[1]);
            case INT num -> System.out.println("MOV r0, #" + num.i + " ; Return an integer");
            case IDENT id ->  System.out.println("MOV r0, " + regAllocator.getARMRepresentation(id.name) + " ; return a variable");
            case LABEL lbl -> System.out.println("MOV r0, " + regAllocator.getARMRepresentation(lbl.name) + " ; return a label");
            case NEG _ -> {
                IDENT id = (IDENT) expression.childrens[1];
                System.out.println("MVN r0, "+ regAllocator.getARMRepresentation(id.name) + " ; return a negated variable");
            }
            case NEW _ -> handleHeapAllocation(expression);
            case ADD _ -> handleBinaryOperation("ADD", expression);
            case SUB _ -> handleBinaryOperation("SUB", expression);
            case MUL _ -> handleBinaryOperation("MUL", expression);
            case DIV _ -> handleBinaryOperation("SDIV", expression);
            case MEM _ ->  handleMemoryAccess(expression);
            case IF _ -> handleConditional(expression);
            case CALL _ -> handleFunctionCall(expression);
            default -> {  
                throw new AssertionError();
            }
        }
    }


    /**
     * Handles binary operations (e.g., ADD, SUB).
     * 
     * @param operation The ARM operation ("ADD", "SUB").
     * @param expression The binary operation node.
     */
    private void handleBinaryOperation(String operation, exp expression) {
        IDENT operand1 = (IDENT) expression.childrens[1];
        ident_or_imm operand2 = (ident_or_imm) expression.childrens[2];

        // Load operands into registers (because of spill)
        System.out.println("LDR r0, " + regAllocator.getARMRepresentation(operand1.name) + " ; load the first operand");

        //The second operand is either an integer or a variable
        switch (operand2.childrens[0]) {
            // If it's an integer we perform the operation immedatly
            case INT num -> System.out.println(operation + " r0, #" + num.i + ", r0 ; Binary operation on the variable with an integer");
            //if it's a vairable we load it from stack
            case IDENT id ->{
                System.out.println("LDR r1, " + regAllocator.getARMRepresentation(id.name) + " ; load the second operand");
                // then we perform the operation
                System.out.println(operation + " r0, r1, r0 ; Binary operation on the two variables");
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
    private void handleHeapAllocation(exp expression) {
        IDENT variable = (IDENT) expression.childrens[1];
        int size = ((INT)expression.childrens[2]).i;
        // Allocate space on the heap
        regAllocator.allocateLocalVariable(variable.name);
        System.out.println("MOV r0, #" + size + " ; Request " + size + " bytes");
        System.out.println("MOV " + regAllocator.getARMRepresentation(variable.name) + ", r12 ; Store heap pointer");
        System.out.println("ADD r12, r12, r0 ; Update heap pointer");
    }

    /**
     * Handles memory access (`mem` and `mem <-`).
     * 
     * @param expression The memory access node.
     */
    private void handleMemoryAccess(exp expression) {
        if (expression.childrens.length == 6) {
            // Read from memory: mem(x + y)
            IDENT base = (IDENT) expression.childrens[2];
            IDENT offset = (IDENT) expression.childrens[4];

            System.out.println("LDR r0, " + regAllocator.getARMRepresentation(base.name) + " ; load base");
            System.out.println("LDR r1, " + regAllocator.getARMRepresentation(offset.name) + " ; load offset");
            System.out.println("LDR r0, [r0, r1] ; load what's at base + offset");
        } else if (expression.childrens.length == 8) {
            // Write to memory: mem(x + y) <- z
            IDENT base = (IDENT) expression.childrens[2];
            IDENT offset = (IDENT) expression.childrens[4];
            IDENT value = (IDENT) expression.childrens[7];

            System.out.println("LDR r0, " + regAllocator.getARMRepresentation(base.name) + " ; load base");
            System.out.println("LDR r1, " + regAllocator.getARMRepresentation(offset.name) + " ; load offset");
            System.out.println("LDR r2, " + regAllocator.getARMRepresentation(value.name) + " ; load value to store");
            System.out.println("STR r2, [r0, r1] ; store value in base + offset");
        }
    }


    /**
     * Handles conditional statements (`if-then-else`) in ASML.
     * Supports multiple forms: EQUAL, LE, and GE conditions.
     *
     * @param expression The conditional expression node.
     */
    private void handleConditional(exp expression) {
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
        System.out.println("LDR r0, " + regAllocator.getARMRepresentation(conditionVar.name) + " ; load the condition variable 1");

        // Load the comparison value into r1
        switch (comparisonValue.childrens[0]) {
            // Immediate value
            case INT num -> {
                // Immediate value
                System.out.println("MOV r1, #" + num.i + " ; load the condition value");
                }
                // Variable (identifier) 
            case IDENT comparisonVar ->{           
            System.out.println("LDR r1, " + regAllocator.getARMRepresentation(comparisonVar.name) + " ; load the condition variable 2");
            } 
            default -> {  
                throw new AssertionError();
            }

        }    
        // Emit comparison instruction
        System.out.println("CMP r0, r1 ; compare the the conditions variables/value");

        // Branch based on the operator (B+<cond> label)
        switch(operator){
            case EQUAL _ -> System.out.println("BEQ " + thenLabel + " ; branch if the zero flag is set (comaprison -> equal)");
            case GE _ -> System.out.println("BGE " + thenLabel+ " ; branch if the negative flag and overflow flag are equal (comparison -> greater or equal)");
            //shoud be LE but unkown complation error prevent it
            case FLE _ -> System.out.println("BLE " + thenLabel+ " ; branch if the negative flag and overflow flag are different (comparison -> less or equal)");
            default -> { 
            throw new IllegalStateException("Unsupported operator in conditional: " + operator.getClass().getSimpleName());
            }
        }

        // Else branch
        System.out.println("B " + elseLabel + " ; branch to the \"else\" label (unconditionally)");

        // Then branch
        System.out.println(thenLabel + ": ; \"then\" label");
        processNode(thenBranch);
        System.out.println("B " + endLabel + " ; branch to the \"end\" label (unconditionally)");

        // Else branch
        System.out.println(elseLabel + ": ; branch to the \"else\" label unconditionally");
        processNode(elseBranch);

        // End label
        System.out.println(endLabel + ": ; \"else\" label");
    }


    /**
     * Handles a function call.
     * 
     * @param expression The function call node.
     */
    private void handleFunctionCall(exp expression) {
        LABEL functionLabel = (LABEL) expression.childrens[1];
        formal_args args = (formal_args) expression.childrens[2];

        // Save caller-saved registers
        regAllocator.saveCallerSavedRegisters();

        
        // Load arguments into r0-r3
        /* 
        * /!\ may not be necessary dependending on how the function arguments are processed in the body
        * need to be checked durin test
        */
        formal_args arglist = args;
        int i = 0;
        while(arglist.childrens.length==2) {
            IDENT arg = (IDENT) arglist.childrens[0];
            if(i<=3){
                System.out.println("LDR r" + i + ", " + regAllocator.getARMRepresentation(arg.name) + " ; load the arguments");
            }else{
                throw new IllegalArgumentException("Function arguments exceed four registers.");
            }
            arglist=(formal_args) arglist.childrens[1];
            i++;
            
        }
        if (arglist.childrens[0] instanceof IDENT arg){
            if(i<=3){
                System.out.println("LDR r" + i + ", " + regAllocator.getARMRepresentation(arg.name) + " ; load the last argument");
            }else{
                throw new IllegalArgumentException("Function arguments exceed four registers.");
            }
        }

        // Call the function
        System.out.println("BL " + functionLabel.name + " ; Call to the function");

        // Restore caller-saved registers
        regAllocator.restoreCallerSavedRegisters();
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

import java.util.ArrayList;
import java.util.List;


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
            System.out.println("STR r0, " + regAllocator.getARMRepresentation(variable.name));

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
        if (expression.childrens[0] instanceof NOP) {
            // No operation
            System.out.println("NOP");
        } else if (expression.childrens[0] instanceof NEW) {
            handleHeapAllocation(expression);
        } else if (expression.childrens[0] instanceof ADD) {
            handleBinaryOperation("ADD", expression);
        } else if (expression.childrens[0] instanceof SUB) {
            handleBinaryOperation("SUB", expression);
        } else if (expression.childrens[0] instanceof MEM) {
            handleMemoryAccess(expression);
        } else if (expression.childrens[0] instanceof IF) {
            handleConditional(expression);
        } else if (expression.childrens[0] instanceof CALL) {
            handleFunctionCall(expression);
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
        IDENT operand2 = (IDENT) expression.childrens[2];

        // Load operands into registers (becaus eof spill)
        System.out.println("LDR r0, " + regAllocator.getARMRepresentation(operand1.name));
        System.out.println("LDR r1, " + regAllocator.getARMRepresentation(operand2.name));

        // Perform the operation
        System.out.println(operation + " r0, r1, r0");
    }

    /**
     * Handles heap allocation (`new` operator).
     *
     * @param expression The expression node representing a `new` varaible or integer
     */

    //do tommorrow
    private void handleHeapAllocation(exp expression) {
        IDENT variable = (IDENT) expression.childrens[1];
        int size = Integer.parseInt(expression.childrens[2].translate());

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

            System.out.println("LDR r0, " + regAllocator.getARMRepresentation(base.name));
            System.out.println("LDR r1, " + regAllocator.getARMRepresentation(offset.name));
            System.out.println("LDR r0, [r0, r1]");
        } else if (expression.childrens.length == 8) {
            // Write to memory: mem(x + y) <- z
            IDENT base = (IDENT) expression.childrens[2];
            IDENT offset = (IDENT) expression.childrens[4];
            IDENT value = (IDENT) expression.childrens[7];

            System.out.println("LDR r0, " + regAllocator.getARMRepresentation(base.name));
            System.out.println("LDR r1, " + regAllocator.getARMRepresentation(offset.name));
            System.out.println("LDR r2, " + regAllocator.getARMRepresentation(value.name));
            System.out.println("STR r2, [r0, r1]");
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
    System.out.println("LDR r0, " + regAllocator.getARMRepresentation(conditionVar.name));

    // Load the comparison value into r1
    if (comparisonValue.childrens[0] instanceof INT) {
        // Immediate value
        int immediateValue = Integer.parseInt(comparisonValue.translate());
        System.out.println("MOV r1, #" + immediateValue);
    } else {
        // Variable (identifier)
        IDENT comparisonVar = (IDENT) comparisonValue.childrens[0];
        System.out.println("LDR r1, " + regAllocator.getARMRepresentation(comparisonVar.name));
    }

    // Emit comparison instruction
    System.out.println("CMP r0, r1");

    // Branch based on the operator
    if (operator instanceof EQUAL) {
        System.out.println("BEQ " + thenLabel);
    } else if (operator instanceof GE) {
        System.out.println("BGE " + thenLabel);
    } else if (operator instanceof LE) {
        System.out.println("BLE " + thenLabel);
    } else {
        throw new IllegalStateException("Unsupported operator in conditional: " + operator.getClass().getSimpleName());
    }

    // Else branch
    System.out.println("B " + elseLabel);

    // Then branch
    System.out.println(thenLabel + ":");
    processNode(thenBranch);
    System.out.println("B " + endLabel);

    // Else branch
    System.out.println(elseLabel + ":");
    processNode(elseBranch);

    // End label
    System.out.println(endLabel + ":");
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
        formal_args arglist = args;
        for (int i = 0; arglist.childrens.length==2; i++) {
            IDENT arg = (IDENT) arglist.childrens[0];
            System.out.println("LDR r" + i + ", " + regAllocator.getARMRepresentation(arg.name));
            arglist=(formal_args) arglist.childrens[1];
        }

        // Call the function
        System.out.println("BL " + functionLabel.name);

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

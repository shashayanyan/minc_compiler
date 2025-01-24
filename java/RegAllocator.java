import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * RegAllocator manages the mapping of variables to registers or stack locations.
 * Implements a "spill-everything" strategy: all variables are stored in the stack.
 */
public class RegAllocator {

    private static final int NUM_LOCAL_REGISTERS = 8; // r4 to r11
    private static final int NUM_ARG_REGISTERS = 4;  // r0 to r3

    private final RegisterMapping registerMapping;
    private int currentStackOffset = 0; // Tracks the next available stack slot for spills

    public RegAllocator() {
        this.registerMapping = new RegisterMapping();
    }

    /**
     * Allocates a variable for local use (spills to stack if no registers are available).
     * 
     * @param variableName The name of the variable to allocate.
     */
    public void allocateLocalVariable(String variableName) {
        if (!registerMapping.contains(variableName)) {
            // Spill variable to stack
            registerMapping.spillToStack(variableName, currentStackOffset);
            currentStackOffset += 4; // Advance stack offset (4 bytes per word)
        }
    }

    // to be used at function calls since we move push stuff on it and pop after terminations
    public void shiftCurrenStackOffset(int offset){
        currentStackOffset += offset;
    }

    /**
     * Allocates registers for function arguments.
     * 
     * @param variableName The name of the argument variable.
     * @param argIndex The argument index (0-based).
     */
    public void allocateFunctionArgument(String variableName, int argIndex) {
        if (argIndex >= 0 && argIndex < NUM_ARG_REGISTERS) {
            registerMapping.assignArgumentRegister(variableName, argIndex);
        } else {
            throw new IllegalArgumentException("Function arguments exceed four registers.");
        }
    }

    /**
     * Allocates a return value to r0.
     * 
     * @param variableName The name of the return value variable.
     */
    public void allocateReturnValue(String variableName) {
        registerMapping.assignReturnRegister(variableName);
    }

 
    /**
     * Gets the ARM representation for a variable (stack location or register).
     * 
     * @param variableName The name of the variable.
     * @return The ARM representation (e.g., "r4", "[fp, #0]").
     */
    public String getARMRepresentation(String variableName) {
        return registerMapping.getMapping(variableName);
    }

    // Saves caller-saved registers before a function call
    public void saveCallerSavedRegisters(FileWriter writer) throws IOException {
        for (int i = 0; i < NUM_ARG_REGISTERS; i++) {
            writer.write("STR r" + i + ", [sp, #" + currentStackOffset + "]\n");
            currentStackOffset += 4;
        }
        writer.write("STR r14, [sp, #" + currentStackOffset + "]\n");
        currentStackOffset += 4;
    }

    // Restores caller-saved registers after a function call
    public void restoreCallerSavedRegisters(FileWriter writer) throws IOException{
        currentStackOffset -= 4;
        writer.write("LDR r14, [sp, #" + currentStackOffset + "]\n");
        for (int i = NUM_ARG_REGISTERS - 1; i >= 0; i--) {
            currentStackOffset -= 4;
            writer.write("LDR r" + i + ", [sp, #" + currentStackOffset + "]\n");
        }
    }

    private static class RegisterMapping {
        private final Map<String, String> variableToLocation;
        private int localRegisterCount = 0;

        public RegisterMapping() {
            this.variableToLocation = new HashMap<>();
        }

        public void assignLocalRegister(String variableName) {
            variableToLocation.put(variableName, "r" + (4 + localRegisterCount));
            localRegisterCount++;
        }

        public void assignArgumentRegister(String variableName, int argIndex) {
            variableToLocation.put(variableName, "r" + argIndex);
        }

        public void assignReturnRegister(String variableName) {
            variableToLocation.put(variableName, "r0");
        }

        public void spillToStack(String variableName, int stackOffset) {
            variableToLocation.put(variableName, "[fp, #" + stackOffset + "]");
        }

        public boolean contains(String variableName) {
            return variableToLocation.containsKey(variableName);
        }

        public String getMapping(String variableName) {
            return variableToLocation.get(variableName);
        }
    }



}

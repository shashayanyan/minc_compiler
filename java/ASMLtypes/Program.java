import java.util.*;
// This class is a wrapper of the program which gets output into assembly
// code
public class Program{
    List<Function> functions;
    asmt main_function;
    Map<IDENT, Location> locations = new HashMap<>(); // should this be a set?


    Program(List<Function> functions, asmt main_function, Map<IDENT, Location> locations){
        this.functions = functions;
        this.main_function = main_function;
        this.locations = locations;
    }

    // a constructor for when we give just the code itself
    Program(topLevel tl){
        this.functions = new ArrayList<>();
        fundefs current = tl.childrens[0]; // no conversion needed already fundefs type
        int children_count = current.childrens.size();
        while (children_count!=4){ // if == 4 means we found main!
            if (children_count == 6){
                LABEL lbl = (LABEL) current.childrens[1]; // get label
                formal_args fargs = (formal_args) current.childrens[2]; 
                List<IDENT> args = fargs.args_list(new ArrayList<>()); // get args list
                asmt body = (asmt) current.childrens[4]; // get boyd
                Function func = new Function(lbl.name, args, body, null);
                this.functions.add(func); // put in the list


                current = (fundefs) current.childrens[5];
            } else {
                throw new RuntimeException("children count error");
            }
            children_count = current.childrens.size();
        }
        // if we arrive here, means children_count is 4, means we are 
        // reading the main function now
        LABEL main_lbl = new LABEL(tl, "main"); // should the name change?
        List<IDENT> args = new ArrayList<>(); // empty for main
        asmt main_body = (asmt) current.childrens[3];
        Function main_func = new Function(main_lbl, args, main_body, null);
        this.functions.add(main_func);
        this.main_function = main_func;

        // locations we don't know yet
    }


    void init_locations(topLevel tl){
        
    }

    public Set<IDENT> getVarList(Set<IDENT> vars){
        
    }

}

class Function{
    String name; // maybe use label?
    List<IDENT> args;
    asmt body;
    String returnType; // maybe a Type type?

    Function(String name, List<IDENT> args, asmt body, String returnType){
        this.name = name;
        this.args = args;
        this.body = body;
        this.returnType = returnType;
    }    
}

class Register{
    int reg_num;
    static boolean available_regs[16] = {true, true, true, true, 
                                true, true, true, true, 
                                true, true, true, true, 
                                true, true, true, true};

    Register(int num){
        this.reg_num = num;
        available_regs[num] = false; // is this how we do it? not sure for now, will recheck for sophisticated algorithms
    }

    @Override
    public String toString(){
        return "%r" + this.reg_num;
    }
}

class Location{
    // location of storage, either a register, or in the stack
    boolean onRegister;
    String loc;
    Register reg;

    Location(boolean onRegister, String loc){
        this.onRegister = onRegister;
        this.loc = loc;
    }

    Location(boolean onRegister, int reg_num){
        this.onRegister = onRegister;
        this.reg = new Register(reg_num);
    }

    public String getLocation(){
        if (this.onRegister){
            return this.reg.toString();
        } else {
            return "stack"; // or "s" for simplicity?
        }
    }

    
}
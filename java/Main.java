import java.io.*;
import java.util.*;
import java.io.File; 
import java.io.IOException; 


public class Main {
    // Command line options
    static final String OUTPUT      = "-o";
    static final String HELP        = "-h";
    static final String VERSION     = "-v";
    static final String TYPE        = "-t";
    static final String PARSE       = "-p";
    static final String ASML        = "-asml";
    static final String OPT         = "-my-opt";
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println("Usage: ./mincamlc <file> <option>");
            System.err.println("Error: Invalid number of arguments");
            System.exit(1);
        }
        String path = args[0]; //path to the file to execute
        String option = args[1]; //option to execute

        System.out.print(path + " " + option + "\n");

        if (option.equals(HELP)) 
        {
            System.out.println("Usage: ./mincamlc <file> <option>");
            System.out.println("Options:");
            System.out.println("  -o        Generate ARM code");
            System.out.println("  -t        Type check");
            System.out.println("  -v        Version");
            System.out.println("  -p        Parse");
            System.out.println("  -asml     Generate ASML code");
            System.out.println("  -my-opt   My optimization");

            System.out.println("\n  -h     Display this help message");
            System.exit(0); 
        }
        if (option.equals(VERSION)) 
        {
            System.out.println("mincamlc version 1.0");
            System.exit(0);
        }
        if (option.equals(PARSE)) 
        {
            try {
                Parser parser = new Parser(new Lexer(new FileReader(path)));
                Exp expression = (Exp) parser.parse().value;
                expression.accept(new PrintVisitor());
                System.exit(0);
            } catch (Exception e) {
                System.err.println("Error parsing file: " + path);
                System.exit(1);
            }
        } 
        if (option.equals(TYPE)) 
        {
            try {
                Parser parser = new Parser(new Lexer(new FileReader(path)));
                Exp expression = (Exp) parser.parse().value;
                EquationGeneratorVisitor EGV = new EquationGeneratorVisitor();
                Type prog_type = (Type) expression.accept(EGV);
                List<Equation> eqs = EGV.getEquations();
                Env env = EGV.getEnv();
                Unifier unif = new Unifier();
                Map<TVar, Type> solution = unif.resolution(eqs);
                System.exit(0);
            } catch (Exception e) {
                System.err.println("Error in type-checker" + path);
                System.exit(1);
            }
        } 
        if (option.equals(ASML)) 
        {
            // Print the translated ASML program
            File file = new File("asml_output.aslm");
                try {
                  
                  if (file.createNewFile()) {
                    System.err.println("File created: " + file.getName());
                  } else {
                    System.err.println("File already exists.");
                  }
                } catch (IOException e) {
                  System.err.println("An error occurred.");
                  e.printStackTrace();
                  System.exit(1);
                }
            
            //print asml into a file
            FileWriter writer = new FileWriter(file);
            writer.write(translateToASML(path).toString());
            //System.out.println("ASML printd to asml_output.asml");
            System.exit(0);

        }
        if (option.equals(OPT)) 
        {
            throw new NotYetImplementedException("Optimization not yet implemented");
        }
        if (option.equals(OUTPUT)) 
        {
            //instanciate the allocator and the generator
            RegAllocator reg = new RegAllocator();
            ARMGenerator gen = new ARMGenerator(reg);
            //generate the code
            gen.generateARMCode(translateToASML(path));
            System.err.println("the assembly code is in generatedARM.txt");
            System.exit(0);
        }
        else 
        {
            System.err.println("Error: Invalid option");
            System.exit(1);
        }
    }


    private static topLevel translateToASML(String path){


        try {
        //Parser
        Parser parser = new Parser(new Lexer(new FileReader(path)));
        Exp expression = (Exp) parser.parse().value;
        //expression.accept(new PrintVisitor());
        //K-normalization
        KNormalizeVisitor knormalizeVisitor = new KNormalizeVisitor();
        Exp KnormedExp = expression.accept(new KNormalizeVisitor());
        //Alpha-conversion
        Exp alphaConvertedExpression = KnormedExp.accept(new AlphaConversionVisitor());
        //Reduction of nested let expressions
        Exp reducedExpression = alphaConvertedExpression.accept(new ReductionNestedLet());
        //Closure conversion
        ClosureConversion closureConverter = new ClosureConversion();
        Exp closureConvertedExpression = reducedExpression.accept(closureConverter);
        List<FunDef> globalTopLevelFunctions = new ArrayList<>();
        // Process the top-level functions without printing
        for (FunDef funDef : closureConverter.toplevel) {
            // Add each FunDef to the global list for further processing
            globalTopLevelFunctions.add(funDef);
        }
        
        ASMLConversion visitor = new ASMLConversion();


        // ASML conversion of main
        asmt mainBody; 
        switch (closureConvertedExpression.accept(visitor)) {
            case asmt m -> mainBody=m;
            case exp m -> mainBody= new asmt(m);
            default -> throw new AssertionError("the main function is of unsuported type");
        }
        fundefs main = new fundefs(new LET(), new UNDERSC(), new EQUAL(), mainBody);

        fundefs prev = main;
        for(FunDef f : globalTopLevelFunctions){
            asmt funcBod;
            switch (f.e.accept(visitor)) {
                case asmt b -> funcBod = b;
                case exp b -> funcBod = new asmt(b);
                default -> throw new AssertionError("one function is of unsuported type");
            }
            prev = new fundefs(new LET(), new LABEL(f.id.id), visitor.getFormalArgs(f.args), new EQUAL(), funcBod, prev);
        }

        return new topLevel(prev);

        } catch (Exception e) {
            System.err.println("Error on translating file: " + path + "\n"+e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
        return null;
    }

}

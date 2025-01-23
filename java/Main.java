import java.io.*;
import java.util.*;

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
            System.out.println("mincamlc version ");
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
            try {
                //Parser
                Parser parser = new Parser(new Lexer(new FileReader(path)));
                Exp expression = (Exp) parser.parse().value;
                expression.accept(new PrintVisitor());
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
                //ASML code generation
                //to be continued
                /*
                 * 
                        ASML Tree = expression.accept(new ASMLConversion()); 
                        if (Tree instanceof Let) {
                            Tree = exp(new LET(), new UNDERSC(), new EQUAL(), Tree);
                        }

                 */
                System.exit(0);
                } catch (Exception e) {
                System.err.println("Error on translating file: " + path + "");
                System.exit(1);
            }

        }
        if (option.equals(OPT)) 
        {
            throw new NotYetImplementedException("Optimization not yet implemented");
        }
        if (option.equals(OUTPUT)) 
        {
            throw new NotYetImplementedException("Output not yet implemented");
        }
        else 
        {
            System.err.println("Error: Invalid option");
            System.exit(1);
        }
    }
}



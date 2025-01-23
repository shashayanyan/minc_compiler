import java_cup.runtime.*;
import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.println("");
        System.out.println("Type 'help' for a list of commands or 'quit' to exit.");

        boolean running = true;

        while (running) {
            System.out.print("\n" + "> ");
            String input = scanner.nextLine().trim();
            String[] parts = input.split("\\s+");

            if (parts.length == 0) continue;

            String command = parts[0].toLowerCase();

            switch (command) {
                case "help":
                    printUsage();
                    break;

                case "quit":
                    System.out.println("Exiting...");
                    running = false;
                    break;

                case "run":
                    if (parts.length < 3) {
                        System.out.println("Usage: run <file> [-k-norm -alpha -reduce-let -closure -asml -t]");
                    } else {
                        String file = parts[1];
                        List<String> options = Arrays.asList(parts).subList(2, parts.length);
                        processFile(file, options);
                    }
                    break;

                default:
                    System.out.println("Unknown command: " + command);
                    System.out.println("Type 'help' for a list of commands.");
            }
        }

        scanner.close();
    }

    private static void processFile(String file, List<String> options) {
        try {
            System.out.println("Processing file: " + file);
            Parser parser = new Parser(new Lexer(new FileReader(file)));
            Exp expression = (Exp) parser.parse().value;

            for (String option : options) {
                switch (option) {
                    case "-k-norm":
                        System.out.println("Performing K-Normalization...");
                        expression = expression.accept(new KNormalizeVisitor());
                        System.out.println("K-Normalized AST:");
                        expression.accept(new PrintVisitor());
                        break;

                    case "-alpha":
                        System.out.println("Performing Alpha-Conversion...");
                        expression = expression.accept(new AlphaConversionVisitor());
                        System.out.println("Alpha-Converted AST:");
                        expression.accept(new PrintVisitor());
                        break;

                    case "-reduce-let":
                        System.out.println("Reducing Nested Let-Expressions...");
                        expression = expression.accept(new ReductionNestedLet());
                        System.out.println("Reduced AST:");
                        expression.accept(new PrintVisitor());
                        break;

                    case "-closure":
                        System.out.println("Performing Closure Conversion...");
                    //    expression = expression.accept(new ClosureConversionVisitor());
                        System.out.println("Closure-Converted AST:");
                    //    expression.accept(new PrintVisitor());
                        System.out.println("$$$$ Not implemented yet");
                        break;

                    case "-asml":
                        System.out.println("Generating ASML code...");
                        ASML Tree = expression.accept(new ASMLConversion()); 
                        if (Tree instanceof Let) {
                            Tree = exp(new LET(), new UNDERSC(), new EQUAL(), Tree);
                        }
                        System.out.println("Generated ASML Code:");
                        System.out.println(Tree);

                        break;

                    case "-t":
                        try {
                          EquationGeneratorVisitor EGV = new EquationGeneratorVisitor();
                          Type prog_type = expression.accept(EGV);
                          List<Equation> eqs = EGV.getEquations();
                          Env env = EGV.getEnv();
                          Unifier unif = new Unifier();
                          Map<TVar, Type> solution = unif.resolution(eqs);
                          System.out.println("Type check result: Unification successful! Program well-typed");
                        } catch (Exception e) {
                          System.err.println("error in type-checker");
                          System.out.println("Type check result: Program not well-typed!");
                        }
                        break;

                    default:
                        System.out.println("Unknown option: " + option);
                        break;
                }
            }

        } catch (Exception e) {
            System.out.println("Error processing file: " + file);
            e.printStackTrace();
        }
    }

    private static void printUsage() {
        System.out.println("Available commands:");
        System.out.println("  help                Display this help message");
        System.out.println("  quit                Exit the program");
        System.out.println("  run <file> [options] Process the specified file with the given options");
        System.out.println("Options:");
        System.out.println("  -k-norm      Perform K-Normalization");
        System.out.println("  -alpha       Perform Alpha-Conversion");
        System.out.println("  -reduce-let  Reduce Nested Let-Expressions");
        System.out.println("  -closure     Perform Closure Conversion");
        System.out.println("  -asml        Generate ASML code");
        System.out.println("  -test        Test all the file from the same directory");
        System.out.println("  -t           Check type");
        /*
         * closure, asml, test are not implemented, they should be implemented as :
         * closure : like the previous one
         * asml : like the previous one
         * test : we move into a directory that contains 2 directorys (input / expected output), for each file in
         * the input we compare it to the expected output, if good, test x is completed. We move to the next input file.
         * We should do tests for each options, so maybe we will have multiples expected output for differents options.
         */
    }
}
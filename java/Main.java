import java_cup.runtime.*;
import java.io.*;
import java.security.KeyPairGenerator;
import java.util.*;

public class Main {
  static public void main(String argv[]) {    
    try {
      Parser p = new Parser(new Lexer(new FileReader(argv[0])));
      Exp expression = (Exp) p.parse().value;      
      assert (expression != null);

      System.out.println("------ AST ------");
      expression.accept(new PrintVisitor());
      System.out.println();

      System.out.println("------ Height of the AST ----");
      int height = Height.computeHeight(expression);
      System.out.println("using Height.computeHeight: " + height);

      ObjVisitor<Integer> v = new HeightVisitor();
      height = expression.accept(v);
      System.out.println("using HeightVisitor: " + height);

      

      System.out.println("------ K-Normalization ----");
      
      KNormalizeVisitor knormalizeVisitor = new KNormalizeVisitor();
      Exp KnormedExp = expression.accept(new KNormalizeVisitor());
      PrintVisitor printer = new PrintVisitor();
      KnormedExp.accept(printer);
      System.out.println();

    // testing with GenEq
      System.out.println("Typing");
      EquationGeneratorVisitor EGV = new EquationGeneratorVisitor();
      Type prog_type = expression.accept(EGV);

      List<Equation> eqs = EGV.getEquations();
      // print eqs
      EGV.printEquations();
      // print env
      Env env = EGV.getEnv();
      env.printEnv();
      // resolution
      Unifier unif = new Unifier();
      Map<TVar, Type> solution = unif.resolution(eqs);
      System.out.println("Unification successful! Program well-typed");
      System.out.println("Program type is =====> " + prog_type);
      // print resolution results
      unif.printResults(solution);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}


import java_cup.runtime.*;
import java.io.*;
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

    // testing with GenEq
      System.out.println("Typing tests");
      EquationGeneratorVisitor EGV = new EquationGeneratorVisitor();
      Type prog_type = expression.accept(EGV);
      System.out.println("Program type is =====> " + prog_type);
      System.out.println("------Equations-------");
      List<Equation> eqs = EGV.getEquations();
      eqs.forEach(System.out::println);
      Env env = EGV.getEnv();
      System.out.println("-------Environment------'");
      for (Map.Entry<String, Type> entry :  env.getMap().entrySet() ){
        System.out.println(entry.getKey() + " : " + entry.getValue());
      }
      System.out.println("-------Resolution------'");
      Unifier unif = new Unifier();
      Map<TVar, Type> solution = unif.resolution(eqs);
      for (Map.Entry<TVar, Type> entry : solution.entrySet()){
        System.out.println(entry.getKey() + " : " + entry.getValue());
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}


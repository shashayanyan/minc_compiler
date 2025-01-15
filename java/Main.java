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

      System.out.println("------ Alpha Conversion ----");
      AlphaConversionVisitor alphaConverter = new AlphaConversionVisitor();
      Exp alphaConvertedExpression = expression.accept(alphaConverter);

      // Print the alpha-converted AST
      System.out.println("Alpha-converted AST:");
      alphaConvertedExpression.accept(new PrintVisitor());
      System.out.println();

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}


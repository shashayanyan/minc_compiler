import java.util.ArrayList;
import java.util.List;

class Equation {
    public Type left;
    public Type right;

    Equation(Type left, Type right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return "("+ left + " = " + right + ")";
    }
    
}   
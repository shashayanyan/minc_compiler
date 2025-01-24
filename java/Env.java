import java.util.*;
class Env {
    private final Map<String, Type> map = new HashMap<>();

    Env(){
        List<Type> type_list = new ArrayList<>();
        type_list.add(new TInt());
        this.add("print_int", new TFun(type_list, new TUnit()));
    }

    void add(String name, Type type) {
        map.put(name, type);
    }

    Type get(String name) {
        return map.getOrDefault(name, null);
    }

    public Map<String, Type> getMap(){
        return map;
    }

    public void printEnv(){
        System.err.println("-------Environment-------");
        System.err.print("{");
        for (Map.Entry<String, Type> entry : this.getMap().entrySet() ){
            System.err.print("(" + entry.getKey() + " : " + entry.getValue() + "), ");
        }
        System.err.println("}");
    }

}

public class ASMLtest1 {

    public static void main(String[] args) {
        // Example 1: Generate the ASML program for "_f" and "_"
        
       System.out.println("running...)");

        // Function body of "_f": let z = add x y in let t = 2 in sub t z
        asmt body_f = 
        new asmt( 
            new LET(), new IDENT("z"), new EQUAL(), new exp(
                new ADD(), new IDENT("w"), new ident_or_imm(new IDENT("v"))
            ) , new IN(), new asmt(
                new LET(), new IDENT("t"), new EQUAL(), new exp(
                    new INT(2)
                ), new IN(), 
            new asmt(
                new exp(
                    new SUB(), 
                    new IDENT("t"), 
                    new ident_or_imm(new IDENT("z"))
                )
            )
            )
        );
        
        
        // Main body: let x = 0 in let y = 1 in let z = call _f x y in call _min_caml_print_int z
        asmt mainBody = new asmt(
            new LET(), new IDENT("x"), new EQUAL(), new exp(new INT(0)), new IN(),
                new asmt(
                    new LET(), new IDENT("y"), new EQUAL(), new exp(new INT(1)), new IN(),
                    new asmt(
                        new LET(),new IDENT("z"), new EQUAL(), new exp(
                            new CALL(),new LABEL("_f"), new formal_args(new IDENT("x"), new formal_args(new IDENT("y")))
                        ), new IN(),
                        new asmt(
                            new exp(
                                new CALL(), new LABEL("_min_caml_print_int"), new formal_args(new IDENT("z"))
                            )
                        )
                    )
                )
        );

        // Define "_"
        fundefs main_fundef = new fundefs(
            new LET(), new LABEL("_f"),  new formal_args(new IDENT("w"), new formal_args(new IDENT("v"))), new EQUAL(), body_f, new fundefs(
                new LET(), new UNDERSC(), new EQUAL(), mainBody
            )
        );

        // Program toplevel
        topLevel program = new topLevel(main_fundef);

        RegAllocator reg = new RegAllocator();
        ARMGenerator gen = new ARMGenerator(reg);
        // Print the translated ASML program
        gen.generateARMCode(program);
        System.out.println(program.toString());

    }
}

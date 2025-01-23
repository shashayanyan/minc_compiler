class MinCamlFunction{

    //given by teachers
    private static final String FUNCDEF= """
           .text\n
                .globl _min_caml_exit\n
        /* exit syscall */
        _min_caml_exit:\n
            mov	r0, #0\n
            mov	r7, #1  @ exit syscall\n
            swi	#0      @ perform syscall\n

            .globl _min_caml_print_newline\n
        _min_caml_print_newline:\n
            stmfd	sp!, {lr}\n
            mov	r0, #10\n
            bl	_min_caml_print_char\n
            mov	r0, #0\n
            ldmfd	sp!, {lr}\n
                bx	lr\n
                .size	_min_caml_print_newline, .-_min_caml_print_newline\n

            .globl stringlength\n
        stringlength:             @ note: r1 is untouched\n
            mov	r3, #0   @ number of char\n
                b	stringlength_first\n
        stringlength_loop:\n
            add	r0, #1\n
            add	r3, #1\n
        stringlength_first:\n
            ldrb	r2, [r0]  @ r2 <- current char\n
            cmp	r2, #0    @ r2 /= \0?\n
            bne	stringlength_loop	@ yes -> shift and again\n
                mov	r0, r3    @ return num of char\n
                bx	lr\n
                .size	stringlength, .-stringlength\n

            .globl _min_caml_print_string\n
        _min_caml_print_string:\n
            stmfd	sp!, {lr}\n
                mov	r1, r0          @ save r0 in r1 untouched by stringlength\n
                bl	stringlength\n
                mov	r2, r0                   @ length of string\n
                mov	r0, #1                   @ on stdout\n
                mov	r7, #4                   @ write syscall\n
                swi	#0\n
                nop            @ why is that needed?\n
            ldmfd	sp!, {lr}\n
                bx	lr\n
                .size	_min_caml_print_string, .-_min_caml_print_string\n

            .data\n
        hello_world_string:\n
            .asciz	\"Hello world!\\n\"\n

            .text\n
            .globl _min_caml_hello_world\n
        _min_caml_hello_world:\n
            stmfd	sp!, {lr}\n
            ldr	r0, =hello_world_string  @ the string\n
                bl	_min_caml_print_string\n
            ldmfd	sp!, {lr}\n
                bx	lr
            .size _min_caml_hello_world, .-_min_caml_hello_world\n

            .globl _min_caml_print_char\n
        _min_caml_print_char:\n
            sub	sp, #4   @ room for char\n
                strb	r0, [sp]\n
            mov	r0, #1 @ file descriptor\n
            mov	r1, sp\n
            mov	r2, #1\n
            mov	r7, #4 @ write syscall\n
            swi	#0      @ perform syscall\n
            nop\n
            add	sp, #4   @ get back room for char\n
                bx	lr\n
                .size	_min_caml_print_char, .-_min_caml_print_char\n

            .data\n
        .string_for_int:\n
            .asciz "-2147483648"    @ 12 char are sufficient (for 32-bit ints, incl '\0')\n

        @ Warning: does not work for -2147483648\n
            .text\n
            .globl	stringofint\n
        stringofint:\n
            stmfd	sp!, {r4, r5}\n
            mov	r3, r0    @ the number\n
            ldr	r0, =.string_for_int  @ pointer to begining of buffer\n
                add	r0, #11     @ pointer to end of buffer (char '\0')\n
            @special case for -2147483648\n
            ldr	r2, .i2s_constants+4\n
                cmp	r3, r2\n
                moveq	r1, #56     @ char '8'\n
                subeq	r0, #1\n
                streq	r1, [r0]\n
                ldreq	r3, .i2s_constants+8\n
            @special case for 0\n
                cmp	r3, #0\n
                bne	.i2s_non_zero @ here number is zero\n
                moveq	r1, #48     @ char '0'\n
                subeq	r0, #1\n
                streq	r1, [r0]\n
                beq	.i2s_exit\n
        .i2s_non_zero:\n
            movgt	r5, #43    @ char '+'\n
                movlt	r5, #45    @ char '-'\n
            rsblt	r3, r3, #0 @ get absolute number\n
            ldr	r4, .i2s_constants  @ load before loop\n
        .i2s_positive:\n
            @ tricky stuff to divide r3 and get modulo 10\n
            smull	r2, r1, r4, r3\n
            mov	r2, r3, asr #31\n
            rsb	r2, r2, r1, asr #2\n
            add	r1, r2, r2, asl #2\n
            sub	r3, r3, r1, asl #1\n
            add	r3, r3, #48  @ add '0' to modulo\n
                sub	r0, #1\n
            strb	r3, [r0]\n
            mov	r3, r2       @ prepare result of division for next step\n
            cmp	r2, #0\n
                bne	.i2s_positive\n
                cmp	r5, #45    @ char '-'\n
                subeq	r0, #1\n
                streqb	r5, [r0]\n
        .i2s_exit:\n
            ldmfd	sp!, {r4, r5}\n
                bx	lr\n
        .i2s_constants:\n
            .word	1717986919\n
            .word	-2147483648\n
            .word	-214748364\n
            .size	stringofint, .-stringofint\n
                .align	2\n


                .globl _min_caml_print_int\n
        _min_caml_print_int:\n
            stmfd	sp!, {lr}\n
            bl	stringofint\n
            bl	_min_caml_print_string\n
            ldmfd	sp!, {lr}\n
                bx	lr\n
                .size _min_caml_print_int, .-_min_caml_print_int\n
        """;

        public static String getFUNCDEF(){
            return FUNCDEF;
        }
}
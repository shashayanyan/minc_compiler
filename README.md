# Minimalistic Compiler for MinCaml

This project is a minimalistic compiler for the MinCaml language, developed by the **Miaou group** during the **MOSIG M1 2024-2025** program. The compiler uses **ASML** as an intermediate representation and **ARM assembly** as the target translation.

## Features

As of now, our compiler supports the following:
- Arithmetic expressions
- `if-then-else` clauses
- Function definitions and function calls

**Not implemented:**
- Floating point numbers
- Tuples
- Arrays

Closures are supported but only up to the ASML representation. The type checker does not support arrays, tuples, and floats.

## Requirements

- **Java version:** 23.0.1

## How to Use

1. To compile the project, navigate to the `/java` directory and run:
   ```bash
   make
2. Run the executable to see usage details with:
   ```bash
   ./mincamlc
3. Execute with the `-h` option to see all possible functionalities.

## Test scripts
1. To use the test script, navigate to the `/scripts` directory and run:
   ```bash
   ./mincaml-tests.sh
2. Tests in valid directories will show 'OK' on execution, as they terminate normally.
3. Tests in invalid directories will show 'KO' on execution, as an error occurs.

## Test scenarios
1. To view the tests for each part, view the `/tests` directory.
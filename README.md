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
2. Run the executable with:
   ```bash
   ./mincamlc
3. Execute the `help` command to see all possible options.

## Commands

- `help` - Displays a list of all commands.
- `quit` - Exits the program.
- `run` - Runs the program.

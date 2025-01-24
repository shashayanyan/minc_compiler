#! /bin/sh
cd "$(dirname "$0")"/.. || exit 1

# TODO change this to point to your mincamlc executable if it's different, or add
# it to your PATH. Use the appropriate option to run the parser as soon
# as it is implemented
MINCAMLC=java/mincamlc

# run all test cases in syntax/valid and make sure they are parsed without error
# run all test cases in syntax/invalid and make sure the parser returns an error

# TODO extends this script to run test in subdirectories
# 

# Define the path to your Main.java and output class

PARSER_OPTION="-p"
echo "--------------- Testing the parser ---------------"
for test_case in tests/syntax/valid/*.ml
do
    echo "testing parser on: $test_case"
    if $MINCAMLC "$test_case" "$PARSER_OPTION" 2> /dev/null 1> /dev/null
    then
        echo "OK - Test Passed"
    else 
        echo "%%% KO - Test Failed %%%"
    fi
done

for test_case in tests/syntax/invalid/*.ml
do
    echo "testing parser on: $test_case"
    if $MINCAMLC "$test_case" "$PARSER_OPTION" 2> /dev/null 1> /dev/null
    then
        echo  "%%% KO - Test Failed %%%"
    else 
        echo "OK - Test Passed"
    fi
done

echo "--------------- Testing the typechecker ---------------"
# extended test cases for the typechecker
PARSER_OPTION="-t"

for test_case in tests/typechecking/valid/*.ml
do
    echo "testing typechecker on: $test_case"
    if $MINCAMLC "$test_case" "$PARSER_OPTION" 2> /dev/null 1> /dev/null
    then 
        echo "OK - Test Passed"
    else
        echo "%%% KO - Test Failed %%%"
    fi
done

for test_case in tests/typechecking/invalid/*.ml
do
    echo "testing typechecker on: $test_case"
    if $MINCAMLC "$test_case" "$PARSER_OPTION" 2> /dev/null 1> /dev/null
    then 
        echo "%%% KO - Test Failed %%%"
    else
        echo "OK - Test Passed"
    fi
done


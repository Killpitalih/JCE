#!/bin/sh
javac -d out $(find src -name "*.java" ! -name "MoveValidatorTest.java") && cd out && jar cfe JCE.jar Main Main.class Engine/ Game/ && cd ..

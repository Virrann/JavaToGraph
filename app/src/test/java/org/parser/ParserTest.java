package org.parser;

//import org.parser.Parser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Files;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;


import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    @Test
    void testParseFile() throws Exception {

        Path path = Path.of("src/test/examples/helloworld.java").toAbsolutePath();

        assertTrue(Files.exists(path), "file not finded: " + path);

        CompilationUnit cu = Parser.parseFile(path);

        assertNotNull(cu, "Parser return Null");
    }

    public void testGetMethodCalls(Path fileP, List<String> expectedMethods) throws Exception {

        Iterator<Map.Entry<String, Set<String>>> calls = Parser.getMethodCalls(fileP);

        List<String> foundedcalls = new ArrayList<>();

        calls.forEachRemaining(entry ->{

            String className = entry.getKey();
            for(String meth : entry.getValue()){
                foundedcalls.add(className + "." + meth);
            }
        });

        List<String> missing = new ArrayList<>();

        for (String expected : expectedMethods){
            if (!foundedcalls.contains(expected)){
                missing.add(expected);
            }
        }

        assertTrue(missing.isEmpty(), 
                   "Missing Methods: " + missing + 
                   "\n Founded Methods: " + foundedcalls);
        
    }

    public void testGetUsedParameters(Path fileP, List<String> expectedParams) throws Exception {

        Iterator<Map.Entry<String, Set<String>>> calls = Parser.getUsedParameters(fileP);

        List<String> foundedcalls = new ArrayList<>();

        calls.forEachRemaining(entry -> {

            String className = entry.getKey();
            for (String param: entry.getValue()){
                foundedcalls.add(className + "." + param);
            }
        });
        
        List<String> missing =  new ArrayList<>();

        for(String expected : expectedParams){
            if (!foundedcalls.contains(expected)){
                missing.add(expected);
            }
        }

        assertTrue(missing.isEmpty(), 
                   "Missing parameters: " + missing + 
                   "\n Founded parameters: " + foundedcalls);
    }

    public void testGetImports(Path fileP, List<String> expectedImports) throws Exception {

        Iterator<String> importsIterator = Parser.getImports(fileP);
        List<String> imports = new ArrayList<>();
        importsIterator.forEachRemaining(imports::add);

        for (String imp: expectedImports){
            assertTrue(imports.contains(imp), "Missing " + imp);
        }

    }

    /* Especific  testGetMethodCalls */
    @Test
    void testGetUsedMethodCallsExp1_1() throws Exception{
        Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();

        List<String> expected = List.of(
            "e1.metodo1",
            "e2.metodo2",
            "System.out.println"
        );
        testGetMethodCalls(path, expected);
    }

    /* Especific  testGetUsedParameters */
    @Test
    void testGetUsedParametersExp1_1() throws Exception{
        Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();

        List<String> expected = List.of(
            "e2.a",
            "System.out"
        );

        testGetUsedParameters(path, expected);
    }

    /* Especific testGetImports*/
    @Test
    void testGetImportsExp1_1() throws Exception{
        Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();

        List<String> expected = List.of("org.Exp1_2");

        testGetImports(path, expected);
    }
}

package org;

import org.parser.Parser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Files;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    @Test
    void testParseFile() throws Exception {

        Path path = Path.of("src/test/examples/helloworld.java").toAbsolutePath();

        assertTrue(Files.exists(path), "file not finded: " + path);

        CompilationUnit cu = Parser.parseFile(path);

        assertNotNull(cu, "Parser return Null");
    }

    void testGetImports(Path filePath, List<String> expectedImports) throws Exception {

        Iterator<String> importsIterator = Parser.getImports(filePath);
        List<String> imports = new ArrayList<>();
        importsIterator.forEachRemaining(imports::add);

        for (String imp: expectedImports){
            assertTrue(imports.contains(imp), "Missing " + imp);
        }

    }
    /* Especific testGetImports*/
    @Test
    void testGetImportsExp1_1() throws Exception{
        Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();

        List<String> expected = List.of("org.Exp1_2");

        testGetImports(path, expected);
    }
}

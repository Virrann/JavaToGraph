/*
 * For now this class is only used for manual testing 
 */

package org;

import org.parser.Parser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.nio.file.Path;

import java.util.Iterator;

public class JGraph {

    public static void main(String[] args) {
        try {
            Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();
            Iterator<String> imports = Parser.getImports(path);

            System.out.println("Imports encontrados:");
            while (imports.hasNext()) {
                System.out.println("|-- " + imports.next());
            }

        } catch (Exception e) {
            System.err.println("Erro ao parsear: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

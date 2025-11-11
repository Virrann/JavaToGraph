package org.parser;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

public class Parser {

    public static CompilationUnit parseFile(Path fileP) throws IOException {
        File file = fileP.toFile();

        if (!file.exists() || !file.getName().endsWith(".java")) {
            throw new IllegalArgumentException("fileP must point to a .java file.");
        }

        return StaticJavaParser.parse(file);
    }

    public static Iterator<String> getImports(Path fileP) throws IOException {

        CompilationUnit cu = parseFile(fileP);

        List<String> imports = cu.findAll(ImportDeclaration.class)
                                 .stream()
                                 .map(ImportDeclaration::getNameAsString)
                                 .collect(Collectors.toList());
        
        return imports.iterator();
    }
}

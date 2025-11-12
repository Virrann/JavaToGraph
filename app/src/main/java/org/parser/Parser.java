package org.parser;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.FieldAccessExpr;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.NoSuchElementException;

public class Parser {

    public static CompilationUnit parseFile(Path fileP) throws IOException {
        File file = fileP.toFile();

        if (!file.exists() || !file.getName().endsWith(".java")) {
            throw new IllegalArgumentException("fileP must point to a .java file.");
        }

        return StaticJavaParser.parse(file);
    }

    /* modificar para set */

    public static Iterator<String> getImports(Path fileP) throws IOException {

        CompilationUnit cu = parseFile(fileP);

        List<String> imports = cu.findAll(ImportDeclaration.class)
                                 .stream()
                                 .map(ImportDeclaration::getNameAsString)
                                 .collect(Collectors.toList());
        
        return imports.iterator();
    }

    public static Iterator<String> getDependencies(Path fileP) throws IOException{
        CompilationUnit cu = parseFile(fileP);

        List<String> typeDeps = cu.findAll(ClassOrInterfaceType.class)
                                  .stream()
                                  .map(ClassOrInterfaceType::getNameAsString)
                                  .distinct()
                                  .collect(Collectors.toList());
        
        return typeDeps.iterator();
    }

    private static String resolveScopeClass(String scope, List<String> imports) {
        for (String imp : imports) {
            if (imp.endsWith(scope)) {
                return imp;
            }
        }
        return scope != null ? scope : "UNKNOWN";
    }

    public static Iterator<Map.Entry<String, Set<String>>> getMethodCalls(Path fileP) throws IOException{

        CompilationUnit cu = parseFile(fileP);

        List<String> imports = cu.findAll(ImportDeclaration.class)
                                     .stream()
                                     .map(ImportDeclaration::getNameAsString)
                                     .collect(Collectors.toList());

        Map<String, Set<String>> classMethods = new HashMap<>();

        for (MethodCallExpr m : cu.findAll(MethodCallExpr.class)){

            String scopeClass = m.getScope().isPresent()
                                ? resolveScopeClass(m.getScope().get().toString(), imports)
                                : "UNKNOWN";
            classMethods.computeIfAbsent(scopeClass, k -> new HashSet<>())
                        .add(m.getNameAsString());
        }

        return classMethods.entrySet().iterator();
            
    }

    public static Iterator<Map.Entry<String, Set<String>>> getUsedParameters(Path fileP) throws IOException {
        CompilationUnit cu = parseFile(fileP);

        List<String> imports = cu.findAll(ImportDeclaration.class)
                                 .stream()
                                 .map(ImportDeclaration::getNameAsString)
                                 .collect(Collectors.toList());

        Map<String, Set<String>> classParams = new HashMap<>();

        for (FieldAccessExpr f : cu.findAll(FieldAccessExpr.class)) {
            String scopeClass = resolveScopeClass(f.getScope().toString(), imports);
            classParams.computeIfAbsent(scopeClass, k -> new HashSet<>())
                       .add(f.getNameAsString());

        }

        return classParams.entrySet().iterator();
    }

    /* working for now, but it will change */

    public static Map<String, Iterator<String>> buildDependencyGraph(Path rootFile, Path baseDir) throws IOException {
        Map<String, Iterator<String>> graph = new HashMap<>();
        Set<Path> visited = new HashSet<>();
    
        traverseDependencies(rootFile, baseDir, graph, visited);
        return graph;
    }

    private static void traverseDependencies(Path file, Path baseDir,
                                             Map<String, Iterator<String>> graph,
                                             Set<Path> visited) throws IOException {
        if (visited.contains(file)) return;
        visited.add(file);

        String className = file.getFileName().toString().replace(".java", "");

        Iterator<String> importsIterator = Parser.getImports(file);

        Iterator<String> depsIterator = new Iterator<String>() {
            private String nextValue;
    
            @Override
            public boolean hasNext() {
                while (nextValue == null && importsIterator.hasNext()) {
                    String imp = importsIterator.next();
                    Path depPath = baseDir.resolve(imp.replace('.', '/') + ".java");
                    if (Files.exists(depPath)) {
                        nextValue = depPath.getFileName().toString().replace(".java", "");
                        try {
                            traverseDependencies(depPath, baseDir, graph, visited);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    } else {
                        nextValue = "external:" + imp;
                    }
                }
                return nextValue != null;
            }
    
            @Override
            public String next() {
                if (!hasNext()) throw new NoSuchElementException();
                String result = nextValue;
                nextValue = null;
                return result;
            }
        };
    
        graph.put(className, depsIterator);
    }

}

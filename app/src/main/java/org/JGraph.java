/*
 * For now this class is only used for manual testing 
 */

package org;

import org.parser.Parser;

import java.nio.file.Path;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class JGraph {

    public static void main(String[] args) {
        try {
            Path path = Path.of("src/test/examples/exp1/Exp1_1.java").toAbsolutePath();
            Iterator<Map.Entry<String, Set<String>>> calls = Parser.getUsedParameters(path);

            while (calls.hasNext()){
                Map.Entry<String, Set<String>> entry = calls.next();
                String key = entry.getKey();
                Set<String> values = entry.getValue();

                for (String value : values){
                    System.out.println(key + "." + value);
                }
            }

        } catch (Exception e) {
            System.err.println("Erro" + e.getMessage());
            e.printStackTrace();
        }
    }
}

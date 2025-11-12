package org.graphdb;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;
// import org.neo4j.driver.Transaction;
// import org.neo4j.driver.TransactionWork;
import org.neo4j.driver.Result;

import java.util.Iterator;
import java.util.Map;
// import java.util.Set;
import java.nio.file.Path;

public class GraphDB implements AutoCloseable{

    private final Driver driver;

    public GraphDB(String uri, String user, String password) {
        this.driver = GraphDatabase.driver(uri, AuthTokens.basic(user, password));
    }

    @Override
    public void close() {
        driver.close();
    }

    public void createNode(String className, Path filePath) {
        try (Session session = driver.session()) {
            session.executeWrite(tx -> {
                tx.run("""
                    MERGE (c:Class {name: $name})
                    SET c.path = $path
                    """,
                    Map.of(
                        "name", className,
                        "path", filePath != null ? filePath.toString() : "external"
                    ));
                return null;
            });
        }
    }

    public void createDependency(String fromClass, String toClass) {
        try (Session session = driver.session()) {
            session.executeWrite(tx -> {
                tx.run("""
                    MATCH (a:Class {name: $from}), (b:Class {name: $to})
                    MERGE (a)-[:DEPENDS_ON]->(b)
                    """,
                    Map.of("from", fromClass, "to", toClass));
                return null;
            });
        }
    }

    public void listAllDependencies() {
        try (Session session = driver.session()) {
            Result result = session.run("""
                MATCH (a:Class)-[:DEPENDS_ON]->(b:Class)
                RETURN a.name AS from, a.path AS fromPath, 
                       b.name AS to, b.path AS toPath
                """);
            result.list().forEach(record ->
                System.out.printf("%s (%s) -> %s (%s)%n",
                    record.get("from").asString(),
                    record.get("fromPath").asString(),
                    record.get("to").asString(),
                    record.get("toPath").asString()
                )
            );
        }
    }
    
    /* Needs to change */

    public void populateFromGraph(Map<String, Path> classPaths,
                                  Map<String, Iterator<Map.Entry<String, Path>>> dependencyGraph) {

        dependencyGraph.forEach((cls, deps) -> {
            Path clsPath = classPaths.getOrDefault(cls, null);
            createNode(cls, clsPath);

            while (deps.hasNext()) {
                Map.Entry<String, Path> depEntry = deps.next();
                String depName = depEntry.getKey();
                Path depPath = depEntry.getValue();

                createNode(depName, depPath);
                createDependency(cls, depName);
            }
        });
    }

    
    
}

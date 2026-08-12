import java.util.List;

public class SemanticSearchTest {

    public static void main(String[] args) throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       SEMANTIC SEARCH EVALUATION");
        System.out.println("========================================");
        System.out.println();

        String databasePath =
                "data/maintenance.db";

        EmbeddingModel model =
                new EmbeddingModel(
                        "model/model.onnx",
                        "model/vocab.txt"
                );

        VectorStore vectorStore =
                new VectorStore(databasePath);

        vectorStore.initialize();

        VectorSearch search =
                new VectorSearch(vectorStore);

        DatabaseReader databaseReader =
                new DatabaseReader(databasePath);

        String[] queries = {

                "Something is wrong with the rotating part of the machine",

               
        };

        for (String query : queries) {

            System.out.println();
            System.out.println(
                    "========================================"
            );

            System.out.println("QUERY:");
            System.out.println(query);

            System.out.println(
                    "========================================"
            );

            long embeddingStart =
                    System.nanoTime();

            float[] queryEmbedding =
                    model.embed(query);

            long embeddingEnd =
                    System.nanoTime();

            double embeddingTime =
                    (embeddingEnd - embeddingStart)
                    / 1_000_000.0;

            long searchStart =
                    System.nanoTime();

            List<VectorSearch.SearchResult> results =
                    search.search(
                            queryEmbedding,
                            3
                    );

            long searchEnd =
                    System.nanoTime();

            double searchTime =
                    (searchEnd - searchStart)
                    / 1_000_000.0;

            System.out.printf(
                    "Embedding time: %.2f ms%n",
                    embeddingTime
            );

            System.out.printf(
                    "Search time: %.2f ms%n",
                    searchTime
            );

            System.out.println();

            for (int i = 0;
                 i < results.size();
                 i++) {

                VectorSearch.SearchResult result =
                        results.get(i);

                DatabaseReader.MaintenanceRecord record =
                        databaseReader.getRecordById(
                                result.recordId
                        );

                System.out.printf(
                        "Result %d | Similarity: %.4f%n",
                        i + 1,
                        result.similarity
                );

                System.out.printf(
                        "Record ID: %d%n",
                        record.id
                );

                System.out.printf(
                        "Problem: %s%n",
                        record.problemDescription
                );

                System.out.printf(
                        "Root Cause: %s%n",
                        record.rootCause
                );

                System.out.printf(
                        "Corrective Action: %s%n",
                        record.correctiveAction
                );

                System.out.printf(
                        "Area: %s | Line: %s | Station: %s%n",
                        record.area,
                        record.line,
                        record.station
                );

                System.out.println();
            }
        }

        System.out.println(
                "========================================"
        );

        System.out.println(
                "Semantic evaluation completed."
        );

        System.out.println(
                "========================================"
        );
    }
}

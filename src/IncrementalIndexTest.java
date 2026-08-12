public class IncrementalIndexTest {

    public static void main(String[] args) throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("      INCREMENTAL INDEX TEST");
        System.out.println("========================================");
        System.out.println();

        String databasePath =
                "data/maintenance.db";

        VectorStore vectorStore =
                new VectorStore(databasePath);

        vectorStore.initialize();

        System.out.println(
                "Current embeddings: "
                + vectorStore.getEmbeddingCount()
        );

        System.out.println();

        int[] testIds = {
                1,
                2,
                3,
                999999
        };

        for (int id : testIds) {

            boolean exists =
                    vectorStore.hasEmbedding(id);

            System.out.println(
                    "Record " + id
                    + " -> "
                    + (exists
                        ? "EMBEDDING EXISTS"
                        : "NEEDS EMBEDDING")
            );
        }

        System.out.println();
        System.out.println(
                "Incremental index test completed."
        );
    }
}

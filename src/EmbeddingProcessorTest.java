public class EmbeddingProcessorTest {

    public static void main(String[] args) throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("      EMBEDDING PROCESSOR TEST");
        System.out.println("========================================");
        System.out.println();

        String databasePath =
                "data/maintenance.db";

        DatabaseReader databaseReader =
                new DatabaseReader(databasePath);

        EmbeddingModel embeddingModel =
                new EmbeddingModel(
                        "model/model.onnx",
                        "model/vocab.txt"
                );

        VectorStore vectorStore =
                new VectorStore(databasePath);

        vectorStore.initialize();

        System.out.println(
                "Starting embedding processor..."
        );

        EmbeddingProcessor processor =
                new EmbeddingProcessor(
                        databaseReader,
                        embeddingModel,
                        vectorStore
                );

        processor.processAll(100);

        System.out.println();

        System.out.println(
                "Embeddings currently stored: " +
                vectorStore.getEmbeddingCount()
        );

        System.out.println();
        System.out.println(
                "Embedding processor test completed."
        );
    }
}

import java.util.List;
import java.util.Scanner;

public class SearchEngine {

    private final String databasePath;
    private final String modelPath;
    private final String vocabularyPath;

    private DatabaseReader databaseReader;
    private EmbeddingModel embeddingModel;
    private VectorStore vectorStore;
    private VectorSearch vectorSearch;

    public SearchEngine(
            String databasePath,
            String modelPath,
            String vocabularyPath) {

        this.databasePath = databasePath;
        this.modelPath = modelPath;
        this.vocabularyPath = vocabularyPath;
    }

    public void initialize() throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("        SEMANTIC SEARCH ENGINE");
        System.out.println("========================================");
        System.out.println();

        System.out.println("Loading database...");

        databaseReader =
                new DatabaseReader(databasePath);

        System.out.println("Loading embedding model...");

        embeddingModel =
                new EmbeddingModel(
                        modelPath,
                        vocabularyPath
                );

        System.out.println("Opening vector store...");

        vectorStore =
                new VectorStore(databasePath);

        vectorStore.initialize();

        vectorSearch =
                new VectorSearch(vectorStore);

        System.out.println();
        System.out.println("Engine initialized.");
        System.out.println(
                "Maintenance records: " +
                databaseReader.getTotalRecords()
        );

        System.out.println(
                "Stored embeddings: " +
                vectorStore.getEmbeddingCount()
        );
    }

    public void updateIndex() throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("          UPDATING SEARCH INDEX");
        System.out.println("========================================");
        System.out.println();

        EmbeddingProcessor embeddingProcessor =
                new EmbeddingProcessor(
                        databaseReader,
                        embeddingModel,
                        vectorStore
                );

        /*
         * Process records in batches of 100.
         *
         * Existing embeddings are skipped.
         * Only newly imported records are embedded.
         */
        embeddingProcessor.processAll(100);

        System.out.println();
        System.out.println("Search index update completed.");
    }

    public void search(String query, int topK)
            throws Exception {

        if (query == null ||
            query.trim().isEmpty()) {

            System.out.println(
                    "Query cannot be empty."
            );

            return;
        }

        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println(
                "Query: " + query
        );
        System.out.println("----------------------------------------");

        System.out.println(
                "Generating query embedding..."
        );

        long embeddingStart =
                System.nanoTime();

        float[] queryEmbedding =
                embeddingModel.embed(query);

        long embeddingEnd =
                System.nanoTime();

        double embeddingTime =
                (embeddingEnd - embeddingStart)
                        / 1_000_000.0;

        System.out.printf(
                "Embedding time: %.2f ms%n",
                embeddingTime
        );

        long searchStart =
                System.nanoTime();

        List<VectorSearch.SearchResult> results =
                vectorSearch.search(
                        queryEmbedding,
                        topK
                );

        long searchEnd =
                System.nanoTime();

        double searchTime =
                (searchEnd - searchStart)
                        / 1_000_000.0;

        System.out.printf(
                "Search time: %.2f ms%n",
                searchTime
        );

        System.out.println();
        System.out.println("## SEARCH RESULTS");
        System.out.println();

        if (results.isEmpty()) {

            System.out.println(
                    "No results found."
            );

            return;
        }

        int rank = 1;

        for (VectorSearch.SearchResult result :
                results) {

            DatabaseReader.MaintenanceRecord record =
                    databaseReader.getRecordById(
                            result.recordId
                    );

            System.out.printf(
                    "%d. Similarity: %.4f%n",
                    rank,
                    result.similarity
            );

            System.out.println(
                    "   Record ID: " +
                    result.recordId
            );

            if (record != null) {

                System.out.println(
                        "   Problem: " +
                        record.problemDescription
                );

                System.out.println(
                        "   Root Cause: " +
                        record.rootCause
                );

                System.out.println(
                        "   Corrective Action: " +
                        record.correctiveAction
                );

                System.out.println(
                        "   Area: " +
                        record.area
                );

                System.out.println(
                        "   Line: " +
                        record.line
                );

                System.out.println(
                        "   Station: " +
                        record.station
                );
            }

            System.out.println();

            rank++;
        }
    }

    public void runInteractive() throws Exception {

        Scanner scanner =
                new Scanner(System.in);

        while (true) {

            System.out.println();
            System.out.println("========================================");
            System.out.println("          MAINTENANCE SEARCH");
            System.out.println("========================================");
            System.out.println();
            System.out.println("1. Search");
            System.out.println("2. Update embeddings");
            System.out.println("3. Exit");
            System.out.println();

            System.out.print("Choose option: ");

            String choice =
                    scanner.nextLine().trim();

            if ("1".equals(choice)) {

                System.out.println();
                System.out.print(
                        "Enter maintenance problem: "
                );

                String query =
                        scanner.nextLine();

                search(query, 5);

            } else if ("2".equals(choice)) {

                updateIndex();

            } else if ("3".equals(choice)) {

                System.out.println();
                System.out.println(
                        "Exiting search engine..."
                );

                break;

            } else {

                System.out.println(
                        "Invalid option."
                );
            }
        }

        scanner.close();
    }

    public static void main(String[] args)
            throws Exception {

        String databasePath =
                "data/maintenance.db";

        String modelPath =
                "model/model.onnx";

        String vocabularyPath =
                "model/vocab.txt";

        SearchEngine engine =
                new SearchEngine(
                        databasePath,
                        modelPath,
                        vocabularyPath
                );

        engine.initialize();

        /*
         * IMPORTANT:
         *
         * We do NOT automatically generate embeddings
         * every time the application starts.
         *
         * The user can choose:
         *
         * 1. Search
         * 2. Update embeddings
         * 3. Exit
         *
         * This matches the standalone application design.
         */
        engine.runInteractive();
    }
}

import java.util.ArrayList;
import java.util.List;

public class EmbeddingProcessor {

    private final DatabaseReader databaseReader;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public EmbeddingProcessor(
            DatabaseReader databaseReader,
            EmbeddingModel embeddingModel,
            VectorStore vectorStore) {

        this.databaseReader = databaseReader;
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
    }

    public void processAll(int batchSize) throws Exception {

        int totalRecords =
                databaseReader.getTotalRecords();

        System.out.println(
                "Total maintenance records: " +
                totalRecords
        );

        int offset = 0;

        int totalProcessed = 0;
        int totalSkipped = 0;

        while (offset < totalRecords) {

            List<DatabaseReader.MaintenanceRecord> records =
                    databaseReader.readBatch(
                            offset,
                            batchSize
                    );

            if (records.isEmpty()) {
                break;
            }

            List<DatabaseReader.MaintenanceRecord> newRecords =
                    new ArrayList<DatabaseReader.MaintenanceRecord>();

            for (DatabaseReader.MaintenanceRecord record : records) {

                if (vectorStore.hasEmbedding(record.id)) {

                    totalSkipped++;

                } else {

                    newRecords.add(record);
                }
            }

            System.out.println();
            System.out.println(
                    "Batch: " +
                    offset +
                    " - " +
                    (offset + records.size())
            );

            System.out.println(
                    "Records in batch: " +
                    records.size()
            );

            System.out.println(
                    "Already embedded: " +
                    (records.size() - newRecords.size())
            );

            System.out.println(
                    "New records: " +
                    newRecords.size()
            );

            if (!newRecords.isEmpty()) {

                List<String> texts =
                        new ArrayList<String>();

                List<Integer> recordIds =
                        new ArrayList<Integer>();

                for (DatabaseReader.MaintenanceRecord record :
                        newRecords) {

                    recordIds.add(record.id);
                    texts.add(record.toSearchText());
                }

                System.out.println(
                        "Generating embeddings..."
                );

                long start =
                        System.nanoTime();

                float[][] embeddings =
                        embeddingModel.embedBatch(texts);

                long end =
                        System.nanoTime();

                double milliseconds =
                        (end - start)
                                / 1_000_000.0;

                System.out.printf(
                        "Embedding time: %.2f ms%n",
                        milliseconds
                );

                vectorStore.saveBatch(
                        recordIds,
                        embeddings
                );

                totalProcessed +=
                        newRecords.size();

                System.out.println(
                        "Saved: " +
                        newRecords.size()
                );
            }

            offset += records.size();

            System.out.println(
                    "Progress: " +
                    offset +
                    " / " +
                    totalRecords
            );
        }

        System.out.println();
        System.out.println(
                "========================================"
        );
        System.out.println(
                "       INDEXING COMPLETED"
        );
        System.out.println(
                "========================================"
        );

        System.out.println(
                "New embeddings generated: " +
                totalProcessed
        );

        System.out.println(
                "Existing embeddings skipped: " +
                totalSkipped
        );

        System.out.println(
                "Total embeddings stored: " +
                vectorStore.getEmbeddingCount()
        );
    }
}

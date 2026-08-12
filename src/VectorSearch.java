import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VectorSearch {

    public static class SearchResult {

        public int recordId;
        public double similarity;

        public SearchResult(
                int recordId,
                double similarity) {

            this.recordId = recordId;
            this.similarity = similarity;
        }
    }

    private final VectorStore vectorStore;

    public VectorSearch(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<SearchResult> search(
            float[] queryEmbedding,
            int topK) throws Exception {

        List<SearchResult> results =
                new ArrayList<SearchResult>();

        int totalRecords =
                vectorStore.getEmbeddingCount();

        for (int recordId = 1;
             recordId <= totalRecords;
             recordId++) {

            float[] storedEmbedding =
                    vectorStore.getEmbedding(recordId);

            if (storedEmbedding == null) {
                continue;
            }

            double similarity =
                    cosineSimilarity(
                            queryEmbedding,
                            storedEmbedding);

            results.add(
                    new SearchResult(
                            recordId,
                            similarity
                    )
            );
        }

        Collections.sort(
                results,
                new Comparator<SearchResult>() {

                    @Override
                    public int compare(
                            SearchResult a,
                            SearchResult b) {

                        return Double.compare(
                                b.similarity,
                                a.similarity
                        );
                    }
                }
        );

        if (results.size() > topK) {

            return new ArrayList<SearchResult>(
                    results.subList(0, topK)
            );
        }

        return results;
    }

    private double cosineSimilarity(
            float[] a,
            float[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Vector dimensions do not match"
            );
        }

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < a.length; i++) {

            dotProduct +=
                    a[i] * b[i];

            magnitudeA +=
                    a[i] * a[i];

            magnitudeB +=
                    b[i] * b[i];
        }

        if (magnitudeA == 0.0 ||
            magnitudeB == 0.0) {

            return 0.0;
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) *
                 Math.sqrt(magnitudeB));
    }
}

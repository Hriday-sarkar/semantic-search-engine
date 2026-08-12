
public class EmbeddingTest {

    public static void main(String[] args)
            throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       EMBEDDING MODEL TEST");
        System.out.println("========================================");
        System.out.println();

        long startLoad =
                System.nanoTime();

        EmbeddingModel model =
                new EmbeddingModel(
                        "model/model.onnx",
                        "model/vocab.txt");

        long endLoad =
                System.nanoTime();

        double loadTime =
                (endLoad - startLoad)
                / 1_000_000.0;

        System.out.printf(
                "Model loading time: %.2f ms%n",
                loadTime);

        System.out.println();

        String text =
                "Motor overheating during continuous operation";

        System.out.println("Input:");
        System.out.println(text);
        System.out.println();

        /*
         * Warm-up inference.
         *
         * The first inference can be slower because
         * ONNX Runtime initializes internal resources.
         */

        System.out.println(
                "Running warm-up inference...");

        model.embed(text);

        System.out.println(
                "Warm-up complete.");

        System.out.println();

        /*
         * Actual benchmark.
         */

        int iterations = 10;

        long totalTime = 0;

        float[] embedding = null;

        for (int i = 0;
             i < iterations;
             i++) {

            long start =
                    System.nanoTime();

            embedding =
                    model.embed(text);

            long end =
                    System.nanoTime();

            long elapsed =
                    end - start;

            totalTime += elapsed;

            System.out.printf(
                    "Inference %2d: %.2f ms%n",
                    i + 1,
                    elapsed / 1_000_000.0);
        }

        double averageTime =
                (totalTime / 1_000_000.0)
                / iterations;

        System.out.println();

        System.out.printf(
                "Average inference time: %.2f ms%n",
                averageTime);

        System.out.println();

        /*
         * Verify embedding.
         */

        System.out.println(
                "Embedding dimensions: " +
                embedding.length);

        /*
         * Calculate magnitude.
         *
         * Because we normalized the vector,
         * this should be approximately 1.0.
         */

        double magnitude = 0.0;

        for (int i = 0;
             i < embedding.length;
             i++) {

            magnitude +=
                    embedding[i] *
                    embedding[i];
        }

        magnitude =
                Math.sqrt(magnitude);

        System.out.printf(
                "Vector magnitude: %.6f%n",
                magnitude);

        System.out.println();

        System.out.println(
                "First 10 embedding values:");

        for (int i = 0;
             i < 10;
             i++) {

            System.out.printf(
                    "%.6f ",
                    embedding[i]);
        }

        System.out.println();
        System.out.println();

        model.close();

        System.out.println(
                "Embedding test completed.");
    }
}



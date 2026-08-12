import java.util.Arrays;
import java.util.List;

public class BatchEmbeddingTest {

    public static void main(String[] args) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       BATCH EMBEDDING TEST");
        System.out.println("========================================");
        System.out.println();

        try {

            EmbeddingModel model =
                    new EmbeddingModel(
                            "model/model.onnx",
                            "model/vocab.txt"
                    );

            List<String> texts = Arrays.asList(

                    "Motor overheating during continuous operation",

                    "Conveyor stopped because sensor failed",

                    "Machine vibration caused by damaged bearing",

                    "Motor making noise due to worn bearing",

                    "Machine stopped because of power failure"
            );

            System.out.println(
                    "Input records: " + texts.size()
            );

            System.out.println();

            System.out.println(
                    "Generating embeddings..."
            );

            long start = System.nanoTime();

            float[][] embeddings =
                    model.embedBatch(texts);

            long end = System.nanoTime();

            double timeMs =
                    (end - start) / 1_000_000.0;

            System.out.printf(
                    "Batch inference time: %.2f ms%n",
                    timeMs
            );

            System.out.println();

            System.out.println(
                    "Embeddings generated: "
                    + embeddings.length
            );

            System.out.println(
                    "Vector dimensions: "
                    + embeddings[0].length
            );

            System.out.println();

            for (int i = 0;
                 i < embeddings.length;
                 i++) {

                System.out.println(
                        "Record " + (i + 1)
                        + " first 5 values:"
                );

                for (int j = 0; j < 5; j++) {

                    System.out.printf(
                            "%.6f ",
                            embeddings[i][j]
                    );
                }

                System.out.println();
            }

            System.out.println();

            System.out.println(
                    "Batch embedding test completed."
            );

        } catch (Exception e) {

            System.err.println();
            System.err.println(
                    "ERROR: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}

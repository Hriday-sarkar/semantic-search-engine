public class VectorStoreTest {

    public static void main(String[] args) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("          VECTOR STORE TEST");
        System.out.println("========================================");
        System.out.println();

        try {

            VectorStore store =
                    new VectorStore(
                            "data/maintenance.db"
                    );

            System.out.println(
                    "Initializing vector table..."
            );

            store.initialize();

            System.out.println(
                    "Vector table ready."
            );

            float[] testVector = new float[384];

            for (int i = 0; i < testVector.length; i++) {
                testVector[i] = i * 0.001f;
            }

            System.out.println();
            System.out.println(
                    "Saving test vector..."
            );

            store.saveEmbedding(
                    1,
                    testVector
            );

            System.out.println(
                    "Test vector saved."
            );

            float[] loadedVector =
                    store.getEmbedding(1);

            System.out.println();
            System.out.println(
                    "Loading test vector..."
            );

            if (loadedVector == null) {

                System.out.println(
                        "ERROR: Vector not found."
                );

                return;
            }

            System.out.println(
                    "Vector loaded successfully."
            );

            System.out.println(
                    "Dimensions: "
                    + loadedVector.length
            );

            System.out.println();
            System.out.println(
                    "First 5 values:"
            );

            for (int i = 0; i < 5; i++) {

                System.out.printf(
                        "%.6f ",
                        loadedVector[i]
                );
            }

            System.out.println();

            System.out.println();
            System.out.println(
                    "Stored vectors: "
                    + store.getEmbeddingCount()
            );

            System.out.println();
            System.out.println(
                    "Vector store test completed."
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


import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

public class EmbeddingModel {

    private static final int VECTOR_SIZE = 384;
    private static final int SEQUENCE_LENGTH = 128;

    private final OrtEnvironment environment;
    private final OrtSession session;
    private final Tokenizer tokenizer;

    public EmbeddingModel(
            String modelPath,
            String vocabularyPath) throws Exception {

        System.out.println("Loading embedding model...");

        environment =
                OrtEnvironment.getEnvironment();

        OrtSession.SessionOptions options =
                new OrtSession.SessionOptions();

        session =
                environment.createSession(
                        modelPath,
                        options);

        tokenizer =
                new Tokenizer(vocabularyPath);

        System.out.println(
                "Embedding model loaded.");
    }

    /*
     * =========================================================
     * SINGLE TEXT EMBEDDING
     * =========================================================
     */

    public float[] embed(String text)
            throws Exception {

        Tokenizer.TokenizedInput input =
                tokenizer.tokenize(text);

        long[] inputIds =
                input.getInputIds();

        long[] attentionMask =
                input.getAttentionMask();

        long[] tokenTypeIds =
                input.getTokenTypeIds();

        long[][] inputIdsBatch =
                new long[][] {
                    inputIds
                };

        long[][] attentionMaskBatch =
                new long[][] {
                    attentionMask
                };

        long[][] tokenTypeIdsBatch =
                new long[][] {
                    tokenTypeIds
                };

        OnnxTensor inputIdsTensor =
                OnnxTensor.createTensor(
                        environment,
                        inputIdsBatch);

        OnnxTensor attentionMaskTensor =
                OnnxTensor.createTensor(
                        environment,
                        attentionMaskBatch);

        OnnxTensor tokenTypeIdsTensor =
                OnnxTensor.createTensor(
                        environment,
                        tokenTypeIdsBatch);

        OrtSession.Result result = null;

        try {

            java.util.Map<String, OnnxTensor> inputs =
                    new java.util.HashMap<String, OnnxTensor>();

            inputs.put(
                    "input_ids",
                    inputIdsTensor);

            inputs.put(
                    "attention_mask",
                    attentionMaskTensor);

            inputs.put(
                    "token_type_ids",
                    tokenTypeIdsTensor);

            result =
                    session.run(inputs);

            float[][][] hiddenStates =
                    (float[][][]) result
                            .get(0)
                            .getValue();

            float[] embedding =
                    createEmbedding(
                            hiddenStates[0],
                            attentionMask);

            return embedding;

        } finally {

            if (result != null) {
                result.close();
            }

            inputIdsTensor.close();
            attentionMaskTensor.close();
            tokenTypeIdsTensor.close();
        }
    }

    /*
     * =========================================================
     * BATCH EMBEDDING
     * =========================================================
     */

    public float[][] embedBatch(
            java.util.List<String> texts)
            throws Exception {

        if (texts == null || texts.isEmpty()) {

            throw new IllegalArgumentException(
                    "Text list cannot be empty.");
        }

        int batchSize =
                texts.size();

        /*
         * Tokenize all texts.
         */

        java.util.List<Tokenizer.TokenizedInput> tokenized =
                new java.util.ArrayList<Tokenizer.TokenizedInput>();

        for (String text : texts) {

            tokenized.add(
                    tokenizer.tokenize(text));
        }

        /*
         * Create batch arrays.
         *
         * Shape:
         *
         * [batch][128]
         */

        long[][] inputIds =
                new long[batchSize][SEQUENCE_LENGTH];

        long[][] attentionMask =
                new long[batchSize][SEQUENCE_LENGTH];

        long[][] tokenTypeIds =
                new long[batchSize][SEQUENCE_LENGTH];

        for (int i = 0;
             i < batchSize;
             i++) {

            Tokenizer.TokenizedInput input =
                    tokenized.get(i);

            inputIds[i] =
                    input.getInputIds();

            attentionMask[i] =
                    input.getAttentionMask();

            tokenTypeIds[i] =
                    input.getTokenTypeIds();
        }

        OnnxTensor inputIdsTensor =
                OnnxTensor.createTensor(
                        environment,
                        inputIds);

        OnnxTensor attentionMaskTensor =
                OnnxTensor.createTensor(
                        environment,
                        attentionMask);

        OnnxTensor tokenTypeIdsTensor =
                OnnxTensor.createTensor(
                        environment,
                        tokenTypeIds);

        OrtSession.Result result = null;

        try {

            java.util.Map<String, OnnxTensor> inputs =
                    new java.util.HashMap<String, OnnxTensor>();

            inputs.put(
                    "input_ids",
                    inputIdsTensor);

            inputs.put(
                    "attention_mask",
                    attentionMaskTensor);

            inputs.put(
                    "token_type_ids",
                    tokenTypeIdsTensor);

            /*
             * ONE ONNX inference for
             * the entire batch.
             */

            result =
                    session.run(inputs);

            /*
             * Output:
             *
             * [batch][128][384]
             */

            float[][][] hiddenStates =
                    (float[][][]) result
                            .get(0)
                            .getValue();

            float[][] embeddings =
                    new float[batchSize][VECTOR_SIZE];

            /*
             * Process every item in the batch.
             */

            for (int batch = 0;
                 batch < batchSize;
                 batch++) {

                embeddings[batch] =
                        createEmbedding(
                                hiddenStates[batch],
                                attentionMask[batch]);
            }

            return embeddings;

        } finally {

            if (result != null) {
                result.close();
            }

            inputIdsTensor.close();
            attentionMaskTensor.close();
            tokenTypeIdsTensor.close();
        }
    }

    /*
     * =========================================================
     * MEAN POOLING + L2 NORMALIZATION
     * =========================================================
     */

    private float[] createEmbedding(
            float[][] hiddenState,
            long[] attentionMask) {

        float[] embedding =
                new float[VECTOR_SIZE];

        int activeTokens = 0;

        /*
         * Mean pooling.
         *
         * Padding tokens are ignored.
         */

        for (int token = 0;
             token < SEQUENCE_LENGTH;
             token++) {

            if (attentionMask[token] == 0) {
                continue;
            }

            activeTokens++;

            for (int dimension = 0;
                 dimension < VECTOR_SIZE;
                 dimension++) {

                embedding[dimension] +=
                        hiddenState[token][dimension];
            }
        }

        if (activeTokens == 0) {

            throw new IllegalStateException(
                    "No active tokens found.");
        }

        /*
         * Calculate mean.
         */

        for (int dimension = 0;
             dimension < VECTOR_SIZE;
             dimension++) {

            embedding[dimension] /=
                    activeTokens;
        }

        /*
         * L2 normalization.
         */

        double magnitude = 0.0;

        for (int dimension = 0;
             dimension < VECTOR_SIZE;
             dimension++) {

            magnitude +=
                    embedding[dimension] *
                    embedding[dimension];
        }

        magnitude =
                Math.sqrt(magnitude);

        if (magnitude == 0.0) {

            throw new IllegalStateException(
                    "Embedding magnitude is zero.");
        }

        for (int dimension = 0;
             dimension < VECTOR_SIZE;
             dimension++) {

            embedding[dimension] =
                    (float)
                    (embedding[dimension] /
                     magnitude);
        }

        return embedding;
    }

    /*
     * =========================================================
     * CLOSE MODEL
     * =========================================================
     */

    public void close() {

        try {

            session.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        try {

            environment.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}


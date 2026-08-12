public class TokenizerTest {

    public static void main(String[] args) throws Exception {

        System.out.println("========================================");
        System.out.println("          TOKENIZER TEST");
        System.out.println("========================================");
        System.out.println();

        Tokenizer tokenizer =
                new Tokenizer("model/vocab.txt");

        String text =
                "Motor overheating during continuous operation";

        System.out.println("Original text:");
        System.out.println(text);
        System.out.println();

        Tokenizer.TokenizedInput result =
                tokenizer.tokenize(text);

        long[] inputIds =
                result.getInputIds();

        long[] attentionMask =
                result.getAttentionMask();

        long[] tokenTypeIds =
                result.getTokenTypeIds();

        System.out.println(
                "Sequence length: " +
                inputIds.length);

        System.out.println();

        System.out.println("input_ids:");
        printArray(inputIds);

        System.out.println();

        System.out.println("attention_mask:");
        printArray(attentionMask);

        System.out.println();

        System.out.println("token_type_ids:");
        printArray(tokenTypeIds);

        System.out.println();

        int activeTokens = 0;

        for (long value : attentionMask) {

            if (value == 1) {
                activeTokens++;
            }
        }

        System.out.println(
                "Active tokens: " +
                activeTokens);

        System.out.println(
                "Padding tokens: " +
                (attentionMask.length -
                 activeTokens));
    }

    private static void printArray(long[] array) {

        System.out.print("[");

        for (int i = 0;
             i < array.length;
             i++) {

            System.out.print(array[i]);

            if (i < array.length - 1) {
                System.out.print(", ");
            }
        }

        System.out.println("]");
    }
}

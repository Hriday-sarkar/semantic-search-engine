import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Tokenizer {

    private static final int PAD_ID = 0;
    private static final int UNK_ID = 100;
    private static final int CLS_ID = 101;
    private static final int SEP_ID = 102;

    private static final int MAX_LENGTH = 128;

    private final Map<String, Integer> vocabulary;

    public Tokenizer(String vocabularyPath) throws IOException {
        vocabulary = loadVocabulary(vocabularyPath);
    }

    private Map<String, Integer> loadVocabulary(
            String vocabularyPath) throws IOException {

        Map<String, Integer> vocab =
                new HashMap<String, Integer>();

        BufferedReader reader =
                new BufferedReader(
                        new FileReader(vocabularyPath));

        String line;
        int id = 0;

        while ((line = reader.readLine()) != null) {

            vocab.put(line, id);
            id++;
        }

        reader.close();

        System.out.println(
                "Vocabulary loaded: " + vocab.size());

        return vocab;
    }

    public TokenizedInput tokenize(String text) {

        List<String> basicTokens =
                basicTokenize(text);

        List<String> wordPieceTokens =
                new ArrayList<String>();

        for (String token : basicTokens) {

            wordPieceTokens.addAll(
                    wordPieceTokenize(token));
        }

        List<Integer> ids =
                new ArrayList<Integer>();

        List<Long> attention =
                new ArrayList<Long>();

        List<Long> tokenTypes =
                new ArrayList<Long>();

        /*
         * [CLS]
         */
        ids.add(CLS_ID);
        attention.add(1L);
        tokenTypes.add(0L);

        /*
         * WordPiece tokens.
         *
         * Leave room for [SEP].
         */
        int maxTokens = MAX_LENGTH - 2;

        int count = 0;

        for (String token : wordPieceTokens) {

            if (count >= maxTokens) {
                break;
            }

            Integer id = vocabulary.get(token);

            if (id == null) {
                id = UNK_ID;
            }

            ids.add(id);
            attention.add(1L);
            tokenTypes.add(0L);

            count++;
        }

        /*
         * [SEP]
         */
        ids.add(SEP_ID);
        attention.add(1L);
        tokenTypes.add(0L);

        /*
         * Padding
         */
        while (ids.size() < MAX_LENGTH) {

            ids.add(PAD_ID);
            attention.add(0L);
            tokenTypes.add(0L);
        }

        long[] inputIds =
                new long[MAX_LENGTH];

        long[] attentionMask =
                new long[MAX_LENGTH];

        long[] tokenTypeIds =
                new long[MAX_LENGTH];

        for (int i = 0; i < MAX_LENGTH; i++) {

            inputIds[i] =
                    ids.get(i);

            attentionMask[i] =
                    attention.get(i);

            tokenTypeIds[i] =
                    tokenTypes.get(i);
        }

        return new TokenizedInput(
                inputIds,
                attentionMask,
                tokenTypeIds);
    }

    private List<String> basicTokenize(
            String text) {

        List<String> tokens =
                new ArrayList<String>();

        if (text == null) {
            return tokens;
        }

        /*
         * BERT tokenizer uses lowercase.
         */
        String normalized =
                text.toLowerCase();

        /*
         * Separate punctuation.
         */
        StringBuilder current =
                new StringBuilder();

        for (int i = 0;
             i < normalized.length();
             i++) {

            char c =
                    normalized.charAt(i);

            /*
             * Control characters.
             */
            if (isControl(c)) {
                continue;
            }

            /*
             * Whitespace.
             */
            if (Character.isWhitespace(c)) {

                flushToken(
                        current,
                        tokens);

                continue;
            }

            /*
             * Punctuation.
             */
            if (isPunctuation(c)) {

                flushToken(
                        current,
                        tokens);

                tokens.add(
                        String.valueOf(c));

                continue;
            }

            current.append(c);
        }

        flushToken(
                current,
                tokens);

        return tokens;
    }

    private void flushToken(
            StringBuilder current,
            List<String> tokens) {

        if (current.length() > 0) {

            tokens.add(
                    current.toString());

            current.setLength(0);
        }
    }

    private boolean isControl(char c) {

        if (c == '\t' ||
            c == '\n' ||
            c == '\r') {

            return false;
        }

        int type =
                Character.getType(c);

        return type ==
                Character.CONTROL;
    }

    private boolean isPunctuation(char c) {

        int type =
                Character.getType(c);

        return type ==
                    Character.CONNECTOR_PUNCTUATION
                || type ==
                    Character.DASH_PUNCTUATION
                || type ==
                    Character.START_PUNCTUATION
                || type ==
                    Character.END_PUNCTUATION
                || type ==
                    Character.INITIAL_QUOTE_PUNCTUATION
                || type ==
                    Character.FINAL_QUOTE_PUNCTUATION
                || type ==
                    Character.OTHER_PUNCTUATION
                || c == '!'
                || c == '"'
                || c == '#'
                || c == '$'
                || c == '%'
                || c == '&'
                || c == '\''
                || c == '('
                || c == ')'
                || c == '*'
                || c == '+'
                || c == ','
                || c == '-'
                || c == '.'
                || c == '/'
                || c == ':'
                || c == ';'
                || c == '<'
                || c == '='
                || c == '>'
                || c == '?'
                || c == '@'
                || c == '['
                || c == '\\'
                || c == ']'
                || c == '^'
                || c == '_'
                || c == '`'
                || c == '{'
                || c == '|'
                || c == '}'
                || c == '~';
    }

    private List<String> wordPieceTokenize(
            String token) {

        List<String> output =
                new ArrayList<String>();

        if (vocabulary.containsKey(token)) {

            output.add(token);
            return output;
        }

        int start = 0;

        boolean failed = false;

        while (start < token.length()) {

            int end =
                    token.length();

            String currentSubToken =
                    null;

            while (start < end) {

                String substring =
                        token.substring(
                                start,
                                end);

                if (start > 0) {

                    substring =
                            "##" + substring;
                }

                if (vocabulary.containsKey(
                        substring)) {

                    currentSubToken =
                            substring;

                    break;
                }

                end--;
            }

            if (currentSubToken == null) {

                failed = true;
                break;
            }

            output.add(
                    currentSubToken);

            start = end;
        }

        if (failed) {

            output.clear();

            output.add("[UNK]");
        }

        return output;
    }

    public static class TokenizedInput {

        private final long[] inputIds;
        private final long[] attentionMask;
        private final long[] tokenTypeIds;

        public TokenizedInput(
                long[] inputIds,
                long[] attentionMask,
                long[] tokenTypeIds) {

            this.inputIds = inputIds;
            this.attentionMask =
                    attentionMask;
            this.tokenTypeIds =
                    tokenTypeIds;
        }

        public long[] getInputIds() {
            return inputIds;
        }

        public long[] getAttentionMask() {
            return attentionMask;
        }

        public long[] getTokenTypeIds() {
            return tokenTypeIds;
        }
    }
}



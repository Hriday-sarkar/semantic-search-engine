import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {

    private final String filePath;
    private BufferedReader reader;

    public CSVReader(String filePath) {
        this.filePath = filePath;
    }

    public List<String> readHeader() throws IOException {

        BufferedReader headerReader =
                new BufferedReader(new FileReader(filePath));

        String header = headerReader.readLine();

        headerReader.close();

        if (header == null || header.trim().isEmpty()) {
            throw new IOException("CSV file is empty.");
        }

        return parseLine(header);
    }

    public void open() throws IOException {

        reader = new BufferedReader(
                new FileReader(filePath));
        
        // Skip header
        reader.readLine();
    }

    public String[] readNextRow() throws IOException {

        if (reader == null) {
            throw new IllegalStateException(
                    "CSV reader is not open.");
        }

        String line = reader.readLine();

        if (line == null) {
            return null;
        }

        if (line.trim().isEmpty()) {
            return readNextRow();
        }

        List<String> fields = parseLine(line);

        return fields.toArray(
                new String[fields.size()]);
    }

    public void close() throws IOException {

        if (reader != null) {
            reader.close();
            reader = null;
        }
    }

    private List<String> parseLine(String line) {

        List<String> fields =
                new ArrayList<String>();

        StringBuilder currentField =
                new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                insideQuotes = !insideQuotes;

            } else if (character == ','
                    && !insideQuotes) {

                fields.add(
                        currentField.toString().trim());

                currentField.setLength(0);

            } else {

                currentField.append(character);
            }
        }

        fields.add(
                currentField.toString().trim());

        return fields;
    }
}

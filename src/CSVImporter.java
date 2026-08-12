import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CSVImporter {


private final String databaseUrl;

public CSVImporter(String databasePath) {
    this.databaseUrl = "jdbc:sqlite:" + databasePath;
}

public int importCSV(String csvPath) throws Exception {

    int inserted = 0;
    int skipped = 0;
    int processed = 0;

    String insertSql =
            "INSERT INTO maintenance_data (" +
            "date, shift, area, line, station, " +
            "problem_description, root_cause, " +
            "corrective_action, attended_by, status" +
            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    String duplicateSql =
            "SELECT id FROM maintenance_data " +
            "WHERE date = ? " +
            "AND shift = ? " +
            "AND area = ? " +
            "AND line = ? " +
            "AND station = ? " +
            "AND problem_description = ? " +
            "AND root_cause = ? " +
            "AND corrective_action = ? " +
            "AND attended_by = ? " +
            "AND status = ? " +
            "LIMIT 1";

    try (Connection connection =
                 DriverManager.getConnection(databaseUrl);
         BufferedReader reader =
                 new BufferedReader(
                         new FileReader(csvPath));
         PreparedStatement insertStatement =
                 connection.prepareStatement(insertSql);
         PreparedStatement duplicateStatement =
                 connection.prepareStatement(duplicateSql)) {

        connection.setAutoCommit(false);

        String header = reader.readLine();

        if (header == null) {
            throw new Exception("CSV file is empty.");
        }

        String line;

        while ((line = reader.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            processed++;

            String[] columns = parseCSVLine(line);

            if (columns.length != 10) {

                System.out.println(
                        "Skipping malformed row: " + line
                );

                skipped++;
                continue;
            }

            /*
             * Check whether the complete maintenance
             * record already exists.
             */

            for (int i = 0; i < 10; i++) {
                duplicateStatement.setString(
                        i + 1,
                        columns[i]
                );
            }

            boolean exists = false;

            try (ResultSet resultSet =
                         duplicateStatement.executeQuery()) {

                if (resultSet.next()) {
                    exists = true;
                }
            }

            if (exists) {
                skipped++;
                continue;
            }

            /*
             * New record.
             */

            for (int i = 0; i < 10; i++) {

                insertStatement.setString(
                        i + 1,
                        columns[i]
                );
            }

            insertStatement.executeUpdate();

            inserted++;

            if (processed % 1000 == 0) {

                connection.commit();

                System.out.println(
                        "CSV rows processed: " +
                        processed
                );
            }
        }

        connection.commit();
    }

    System.out.println();
    System.out.println("CSV import completed.");
    System.out.println(
            "New records inserted: " + inserted
    );
    System.out.println(
            "Existing/skipped records: " + skipped
    );

    return inserted;
}

private String[] parseCSVLine(String line) {

    java.util.List<String> values =
            new java.util.ArrayList<String>();

    StringBuilder current =
            new StringBuilder();

    boolean insideQuotes = false;

    for (int i = 0;
         i < line.length();
         i++) {

        char c = line.charAt(i);

        if (c == '"') {

            if (insideQuotes &&
                    i + 1 < line.length() &&
                    line.charAt(i + 1) == '"') {

                current.append('"');
                i++;

            } else {

                insideQuotes = !insideQuotes;
            }

        } else if (c == ',' &&
                !insideQuotes) {

            values.add(
                    current.toString()
            );

            current.setLength(0);

        } else {

            current.append(c);
        }
    }

    values.add(
            current.toString()
    );

    return values.toArray(
            new String[values.size()]
    );
}


}


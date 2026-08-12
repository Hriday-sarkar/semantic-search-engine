import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println(
                "========================================");

        System.out.println(
                "       Offline Data Processor");

        System.out.println(
                "========================================");

        System.out.println();

        if (args.length == 0) {

            System.out.println("Usage:");

            System.out.println(
                    "java -cp \"out:lib/sqlite-jdbc-3.53.2.1.jar\" Main <csv-file>");

            return;
        }

        String csvFile = args[0];

        System.out.println(
                "CSV file: " + csvFile);

        System.out.println();

        CSVReader csvReader =
                new CSVReader(csvFile);

        try {

            System.out.println(
                    "Reading CSV header...");

            List<String> columns =
                    csvReader.readHeader();

            System.out.println(
                    "Columns found: " +
                    columns.size());

            for (String column : columns) {

                System.out.println(
                        "  - " + column);
            }

            System.out.println();

            DatabaseManager databaseManager =
                    new DatabaseManager();

            System.out.println(
                    "Creating SQLite table...");

            databaseManager.createTable(
                    columns);

            System.out.println(
                    "SQLite table ready.");

            System.out.println();

            System.out.println(
                    "Importing data...");

            int totalRows =
                    databaseManager.insertRows(
                            columns,
                            csvReader);

            System.out.println();

            System.out.println(
                    "========================================");

            System.out.println(
                    "       IMPORT COMPLETED");

            System.out.println(
                    "========================================");

            System.out.println();

            System.out.println(
                    "Total rows imported: " +
                    totalRows);

        } catch (IOException e) {

            System.out.println(
                    "Error reading CSV:");

            e.printStackTrace();

        } catch (Exception e) {

            System.out.println(
                    "Error processing data:");

            e.printStackTrace();
        }
    }
}

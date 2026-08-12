public class CSVImporterTest {

    public static void main(String[] args)
            throws Exception {

        System.out.println();
        System.out.println("========================================");
        System.out.println("          CSV IMPORT TEST");
        System.out.println("========================================");
        System.out.println();

        String databasePath =
                "data/maintenance.db";

       String csvPath = "data/new_records.csv";

        CSVImporter importer =
                new CSVImporter(databasePath);

        System.out.println(
                "Database: " +
                databasePath
        );

        System.out.println(
                "CSV: " +
                csvPath
        );

        System.out.println();

        int inserted =
                importer.importCSV(csvPath);

        System.out.println();

        System.out.println(
                "New records imported: " +
                inserted
        );

        System.out.println();

        System.out.println(
                "CSV import test completed."
        );
    }
}

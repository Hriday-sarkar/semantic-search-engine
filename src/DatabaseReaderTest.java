import java.util.List;

public class DatabaseReaderTest {

    public static void main(String[] args) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       DATABASE READER TEST");
        System.out.println("========================================");
        System.out.println();

        try {

            DatabaseReader reader =
                    new DatabaseReader(
                            "data/maintenance.db"
                    );

            int total =
                    reader.getTotalRecords();

            System.out.println(
                    "Total records: " + total
            );

            System.out.println();

            List<DatabaseReader.MaintenanceRecord>
                    records =
                    reader.readBatch(0, 5);

            System.out.println(
                    "Records loaded: "
                    + records.size()
            );

            System.out.println();

            for (DatabaseReader.MaintenanceRecord record
                    : records) {

                System.out.println(
                        "ID: " + record.id
                );

                System.out.println(
                        "Search text:"
                );

                System.out.println(
                        record.toSearchText()
                );

                System.out.println("----------------------------------------");
            }

            System.out.println();
            System.out.println(
                    "Database reader test completed."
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

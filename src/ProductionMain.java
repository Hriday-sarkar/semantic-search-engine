public class ProductionMain {

    public static void main(String[] args) {

        try {

            System.out.println();
            System.out.println("========================================");
            System.out.println("       MAINTENANCE SEARCH ENGINE");
            System.out.println("========================================");
            System.out.println();

            /*
             * Create required directories.
             */
            AppPaths.initialize();

            System.out.println(
                    "Application directory: "
                    + AppPaths.getAppDirectory()
            );

            System.out.println(
                    "Database: "
                    + AppPaths.getDatabasePath()
            );

            System.out.println(
                    "Model: "
                    + AppPaths.getModelPath()
            );

            System.out.println();

            /*
             * Start the GUI.
             */
            MaintenanceGUI.main(args);

        } catch (Exception e) {

            System.err.println();
            System.err.println(
                    "Application failed to start."
            );

            e.printStackTrace();

        }
    }
}


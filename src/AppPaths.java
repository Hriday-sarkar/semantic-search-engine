import java.io.File;

public class AppPaths {

    private static final String APP_DIRECTORY =
            System.getProperty("user.dir");

    public static String getAppDirectory() {
        return APP_DIRECTORY;
    }

    public static String getDataDirectory() {
        return APP_DIRECTORY + File.separator + "data";
    }

    public static String getModelDirectory() {
        return APP_DIRECTORY + File.separator + "model";
    }

    public static String getLibraryDirectory() {
        return APP_DIRECTORY + File.separator + "lib";
    }

    public static String getDatabasePath() {
        return getDataDirectory()
                + File.separator
                + "maintenance.db";
    }

    public static String getModelPath() {
        return getModelDirectory()
                + File.separator
                + "model.onnx";
    }

    public static String getVocabularyPath() {
        return getModelDirectory()
                + File.separator
                + "vocab.txt";
    }

    public static void initialize() {

        File dataDirectory =
                new File(getDataDirectory());

        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }

        File modelDirectory =
                new File(getModelDirectory());

        if (!modelDirectory.exists()) {
            modelDirectory.mkdirs();
        }
    }
}


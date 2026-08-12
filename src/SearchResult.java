public class SearchResult {

    private final DatabaseReader.MaintenanceRecord record;
    private final double similarity;

    public SearchResult(
            DatabaseReader.MaintenanceRecord record,
            double similarity) {

        this.record = record;
        this.similarity = similarity;
    }

    public DatabaseReader.MaintenanceRecord getRecord() {
        return record;
    }

    public double getSimilarity() {
        return similarity;
    }
}

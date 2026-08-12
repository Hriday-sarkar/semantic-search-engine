import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DatabaseReader {

    private final String databaseUrl;

    public DatabaseReader(String databasePath) {
        this.databaseUrl = "jdbc:sqlite:" + databasePath;
    }

    public List<MaintenanceRecord> readBatch(
            int offset,
            int limit) throws Exception {

        List<MaintenanceRecord> records =
                new ArrayList<MaintenanceRecord>();

        String sql =
                "SELECT id, date, shift, area, line, station, " +
                "problem_description, root_cause, " +
                "corrective_action, attended_by, status " +
                "FROM maintenance_data " +
                "ORDER BY id " +
                "LIMIT ? OFFSET ?";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    MaintenanceRecord record =
                            new MaintenanceRecord();

                    record.id =
                            resultSet.getInt("id");

                    record.date =
                            resultSet.getString("date");

                    record.shift =
                            resultSet.getString("shift");

                    record.area =
                            resultSet.getString("area");

                    record.line =
                            resultSet.getString("line");

                    record.station =
                            resultSet.getString("station");

                    record.problemDescription =
                            resultSet.getString(
                                    "problem_description");

                    record.rootCause =
                            resultSet.getString(
                                    "root_cause");

                    record.correctiveAction =
                            resultSet.getString(
                                    "corrective_action");

                    record.attendedBy =
                            resultSet.getString(
                                    "attended_by");

                    record.status =
                            resultSet.getString("status");

                    records.add(record);
                }
            }
        }

        return records;
    }

    public MaintenanceRecord getRecordById(
            int recordId) throws Exception {

        String sql =
                "SELECT id, date, shift, area, line, station, " +
                "problem_description, root_cause, " +
                "corrective_action, attended_by, status " +
                "FROM maintenance_data " +
                "WHERE id = ?";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recordId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    MaintenanceRecord record =
                            new MaintenanceRecord();

                    record.id =
                            resultSet.getInt("id");

                    record.date =
                            resultSet.getString("date");

                    record.shift =
                            resultSet.getString("shift");

                    record.area =
                            resultSet.getString("area");

                    record.line =
                            resultSet.getString("line");

                    record.station =
                            resultSet.getString("station");

                    record.problemDescription =
                            resultSet.getString(
                                    "problem_description");

                    record.rootCause =
                            resultSet.getString(
                                    "root_cause");

                    record.correctiveAction =
                            resultSet.getString(
                                    "corrective_action");

                    record.attendedBy =
                            resultSet.getString(
                                    "attended_by");

                    record.status =
                            resultSet.getString("status");

                    return record;
                }
            }
        }

        return null;
    }

    public int getTotalRecords() throws Exception {

        String sql =
                "SELECT COUNT(*) FROM maintenance_data";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public static class MaintenanceRecord {

        public int id;

        public String date;
        public String shift;
        public String area;
        public String line;
        public String station;

        public String problemDescription;
        public String rootCause;
        public String correctiveAction;

        public String attendedBy;
        public String status;

        public String toSearchText() {

            return "Problem: "
                    + safe(problemDescription)

                    + ". Root cause: "
                    + safe(rootCause)

                    + ". Corrective action: "
                    + safe(correctiveAction)

                    + ". Area: "
                    + safe(area)

                    + ". Line: "
                    + safe(line)

                    + ". Station: "
                    + safe(station);
        }

        private String safe(String value) {

            if (value == null) {
                return "";
            }

            return value;
        }
    }
}

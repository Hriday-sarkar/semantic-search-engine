import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DatabaseManager {

    private static final String DATABASE_URL =
            "jdbc:sqlite:data/maintenance.db";

    private static final String TABLE_NAME =
            "maintenance_data";

    private static final int BATCH_SIZE = 1000;

    public DatabaseManager()
            throws ClassNotFoundException {

        Class.forName("org.sqlite.JDBC");
    }

    public void createTable(
            List<String> columns)
            throws SQLException {

        Connection connection = null;
        Statement statement = null;

        try {

            connection =
                    DriverManager.getConnection(
                            DATABASE_URL);

            statement =
                    connection.createStatement();

            StringBuilder sql =
                    new StringBuilder();

            sql.append(
                    "CREATE TABLE IF NOT EXISTS ");

            sql.append(TABLE_NAME);
            sql.append(" (");

            sql.append(
                    "id INTEGER PRIMARY KEY AUTOINCREMENT");

            for (String column : columns) {

                sql.append(", ");
                sql.append("\"");
                sql.append(
                        sanitizeColumnName(column));
                sql.append("\" TEXT");
            }

            sql.append(")");

            statement.executeUpdate(
                    sql.toString());

        } finally {

            if (statement != null) {
                statement.close();
            }

            if (connection != null) {
                connection.close();
            }
        }
    }

    public int insertRows(
            List<String> columns,
            CSVReader csvReader)
            throws SQLException, Exception {

        Connection connection = null;
        PreparedStatement statement = null;

        int totalRows = 0;
        int batchCount = 0;

        try {

            connection =
                    DriverManager.getConnection(
                            DATABASE_URL);

            connection.setAutoCommit(false);

            String sql =
                    buildInsertSQL(columns);

            statement =
                    connection.prepareStatement(sql);

            csvReader.open();

            String[] row;

            while ((row =
                    csvReader.readNextRow()) != null) {

                if (row.length != columns.size()) {

                    System.out.println(
                            "Skipping row " +
                            (totalRows + 1) +
                            ": expected " +
                            columns.size() +
                            " columns, found " +
                            row.length);

                    continue;
                }

                for (int i = 0;
                     i < row.length;
                     i++) {

                    statement.setString(
                            i + 1,
                            row[i]);
                }

                statement.addBatch();

                totalRows++;
                batchCount++;

                if (batchCount >= BATCH_SIZE) {

                    statement.executeBatch();

                    connection.commit();

                    batchCount = 0;

                    System.out.println(
                            "Imported " +
                            totalRows +
                            " rows...");
                }
            }

            if (batchCount > 0) {

                statement.executeBatch();

                connection.commit();
            }

            return totalRows;

        } catch (Exception e) {

            if (connection != null) {
                connection.rollback();
            }

            throw e;

        } finally {

            csvReader.close();

            if (statement != null) {
                statement.close();
            }

            if (connection != null) {
                connection.close();
            }
        }
    }

    private String buildInsertSQL(
            List<String> columns) {

        StringBuilder sql =
                new StringBuilder();

        sql.append("INSERT INTO ");
        sql.append(TABLE_NAME);
        sql.append(" (");

        for (int i = 0;
             i < columns.size();
             i++) {

            if (i > 0) {
                sql.append(", ");
            }

            sql.append("\"");
            sql.append(
                    sanitizeColumnName(
                            columns.get(i)));
            sql.append("\"");
        }

        sql.append(") VALUES (");

        for (int i = 0;
             i < columns.size();
             i++) {

            if (i > 0) {
                sql.append(", ");
            }

            sql.append("?");
        }

        sql.append(")");

        return sql.toString();
    }

    private String sanitizeColumnName(
            String columnName) {

        return columnName
                .trim()
                .replace("\"", "\"\"");
    }
}

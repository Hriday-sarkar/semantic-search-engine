import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class VectorStore {

    private final String databaseUrl;

    public VectorStore(String databasePath) {
        this.databaseUrl = "jdbc:sqlite:" + databasePath;
    }

    public void initialize() throws Exception {

        String sql =
                "CREATE TABLE IF NOT EXISTS embeddings (" +
                "record_id INTEGER PRIMARY KEY, " +
                "embedding BLOB NOT NULL" +
                ")";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.executeUpdate();
        }
    }

    public void saveEmbedding(
            int recordId,
            float[] embedding) throws Exception {

        String sql =
                "INSERT OR REPLACE INTO embeddings " +
                "(record_id, embedding) VALUES (?, ?)";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recordId);
            statement.setBytes(2, floatArrayToBytes(embedding));

            statement.executeUpdate();
        }
    }

public void saveBatch(
        List<Integer> recordIds,
        float[][] embeddings) throws Exception {

    if (recordIds.size() != embeddings.length) {
        throw new IllegalArgumentException(
                "Record ID count does not match embedding count."
        );
    }

    String sql =
            "INSERT OR REPLACE INTO embeddings " +
            "(record_id, embedding) VALUES (?, ?)";

    try (Connection connection =
                 DriverManager.getConnection(databaseUrl);
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        connection.setAutoCommit(false);

        try {
            for (int i = 0; i < recordIds.size(); i++) {

                statement.setInt(
                        1,
                        recordIds.get(i)
                );

                statement.setBytes(
                        2,
                        floatArrayToBytes(embeddings[i])
                );

                statement.addBatch();
            }

            statement.executeBatch();
            connection.commit();

        } catch (Exception e) {

            connection.rollback();
            throw e;
        }
    }
}
    public float[] getEmbedding(
            int recordId) throws Exception {

        String sql =
                "SELECT embedding FROM embeddings " +
                "WHERE record_id = ?";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recordId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    byte[] data =
                            resultSet.getBytes("embedding");

                    return bytesToFloatArray(data);
                }
            }
        }

        return null;
    }

    /*
     * Checks whether an embedding already exists
     * for the given maintenance record.
     */
    public boolean hasEmbedding(
            int recordId) throws Exception {

        String sql =
                "SELECT 1 FROM embeddings " +
                "WHERE record_id = ? " +
                "LIMIT 1";

        try (Connection connection =
                     DriverManager.getConnection(databaseUrl);
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recordId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                return resultSet.next();
            }
        }
    }

    public int getEmbeddingCount() throws Exception {

        String sql =
                "SELECT COUNT(*) FROM embeddings";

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

    private byte[] floatArrayToBytes(
            float[] values) {

        ByteBuffer buffer =
                ByteBuffer.allocate(
                        values.length * 4
                ).order(
                        ByteOrder.LITTLE_ENDIAN
                );

        for (float value : values) {
            buffer.putFloat(value);
        }

        return buffer.array();
    }

    private float[] bytesToFloatArray(
            byte[] data) {

        ByteBuffer buffer =
                ByteBuffer.wrap(data)
                        .order(
                                ByteOrder.LITTLE_ENDIAN
                        );

        float[] values =
                new float[data.length / 4];

        for (int i = 0;
             i < values.length;
             i++) {

            values[i] = buffer.getFloat();
        }

        return values;
    }
}

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

public class MaintenanceGUI extends JFrame {

    private static final String DATABASE_PATH =
            AppPaths.getDatabasePath();

    private static final String MODEL_PATH =
            AppPaths.getModelPath();

    private static final String VOCAB_PATH =
            AppPaths.getVocabularyPath();

    private JTextField csvPathField;
    private JTextArea queryArea;
    private JTextArea resultArea;

    private JButton browseButton;
    private JButton importButton;
    private JButton updateButton;
    private JButton searchButton;

    private DatabaseReader databaseReader;
    private EmbeddingModel embeddingModel;
    private VectorStore vectorStore;
    private EmbeddingProcessor embeddingProcessor;
    private VectorSearch vectorSearch;

    
    

    public MaintenanceGUI() {

        setTitle("Maintenance Semantic Search Engine");

        setSize(900, 700);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLocationRelativeTo(null);

        initializeEngine();

        buildInterface();
    }

    /*
     * ============================================================
     * ENGINE INITIALIZATION
     * ============================================================
     */

    private void initializeEngine() {

        try {

            System.out.println(
                    "Loading database..."
            );

            databaseReader =
                    new DatabaseReader(
                            DATABASE_PATH
                    );

            System.out.println(
                    "Loading embedding model..."
            );

            embeddingModel =
                    new EmbeddingModel(
                            MODEL_PATH,
                            VOCAB_PATH
                    );

            System.out.println(
                    "Opening vector store..."
            );

            vectorStore =
                    new VectorStore(
                            DATABASE_PATH
                    );

            vectorStore.initialize();

            embeddingProcessor =
                    new EmbeddingProcessor(
                            databaseReader,
                            embeddingModel,
                            vectorStore
                    );

            vectorSearch =
                    new VectorSearch(
                            vectorStore
                    );

            System.out.println();
            System.out.println(
                    "Engine initialized."
            );

            System.out.println(
                    "Maintenance records: "
                            + databaseReader.getTotalRecords()
            );

            System.out.println(
                    "Stored embeddings: "
                            + vectorStore.getEmbeddingCount()
            );

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to initialize engine:\n\n"
                            + e.getMessage(),
                    "Initialization Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /*
     * ============================================================
     * GUI
     * ============================================================
     */

    private void buildInterface() {

        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        /*
         * ========================================================
         * TITLE
         * ========================================================
         */

        JLabel titleLabel =
                new JLabel(
                        "Maintenance Semantic Search Engine"
                );

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        22
                )
        );

        mainPanel.add(
                titleLabel,
                BorderLayout.NORTH
        );

        /*
         * ========================================================
         * CENTER
         * ========================================================
         */

        JPanel centerPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        /*
         * ========================================================
         * CSV PANEL
         * ========================================================
         */

        JPanel csvPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );

        JLabel csvLabel =
                new JLabel(
                        "CSV File:"
                );

        csvPathField =
                new JTextField();

        browseButton =
                new JButton(
                        "Browse"
                );

        browseButton.addActionListener(
                this::browseCSV
        );

        csvPanel.add(
                csvLabel,
                BorderLayout.WEST
        );

        csvPanel.add(
                csvPathField,
                BorderLayout.CENTER
        );

        csvPanel.add(
                browseButton,
                BorderLayout.EAST
        );

        /*
         * ========================================================
         * BUTTON PANEL
         * ========================================================
         */

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        importButton =
                new JButton(
                        "Import CSV"
                );

        updateButton =
                new JButton(
                        "Update Embeddings"
                );

        importButton.addActionListener(
                this::importCSV
        );

        updateButton.addActionListener(
                this::updateEmbeddings
        );

        buttonPanel.add(
                importButton
        );

        buttonPanel.add(
                updateButton
        );

        /*
         * ========================================================
         * QUERY PANEL
         * ========================================================
         */

        JPanel queryPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );

        JLabel queryLabel =
                new JLabel(
                        "Maintenance Problem:"
                );

        queryArea =
                new JTextArea(
                        4,
                        50
                );

        queryArea.setLineWrap(true);

        queryArea.setWrapStyleWord(true);

        JScrollPane queryScrollPane =
                new JScrollPane(
                        queryArea
                );

        searchButton =
                new JButton(
                        "SEARCH"
                );

        searchButton.addActionListener(
                this::search
        );

        queryPanel.add(
                queryLabel,
                BorderLayout.NORTH
        );

        queryPanel.add(
                queryScrollPane,
                BorderLayout.CENTER
        );

        queryPanel.add(
                searchButton,
                BorderLayout.SOUTH
        );

        /*
         * ========================================================
         * TOP SECTION
         * ========================================================
         */

        JPanel topSection =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        topSection.add(
                csvPanel,
                BorderLayout.NORTH
        );

        topSection.add(
                buttonPanel,
                BorderLayout.CENTER
        );

        topSection.add(
                queryPanel,
                BorderLayout.SOUTH
        );

        centerPanel.add(
                topSection,
                BorderLayout.NORTH
        );

        /*
         * ========================================================
         * RESULT AREA
         * ========================================================
         */

        JLabel resultLabel =
                new JLabel(
                        "Search Results:"
                );

        resultArea =
                new JTextArea();

        resultArea.setEditable(
                false
        );

        resultArea.setLineWrap(
                true
        );

        resultArea.setWrapStyleWord(
                true
        );

        resultArea.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.PLAIN,
                        13
                )
        );

        JScrollPane resultScrollPane =
                new JScrollPane(
                        resultArea
                );

        JPanel resultPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );

        resultPanel.add(
                resultLabel,
                BorderLayout.NORTH
        );

        resultPanel.add(
                resultScrollPane,
                BorderLayout.CENTER
        );

        centerPanel.add(
                resultPanel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER
        );

        add(
                mainPanel,
                BorderLayout.CENTER
        );
    }

    /*
     * ============================================================
     * BROWSE CSV
     * ============================================================
     */

    private void browseCSV(
            ActionEvent event) {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setDialogTitle(
                "Select Maintenance CSV"
        );

        int result =
                chooser.showOpenDialog(
                        this
                );

        if (
                result ==
                        JFileChooser.APPROVE_OPTION
        ) {

            File file =
                    chooser.getSelectedFile();

            csvPathField.setText(
                    file.getAbsolutePath()
            );
        }
    }

    /*
     * ============================================================
     * IMPORT CSV
     * ============================================================
     */

    private void importCSV(
            ActionEvent event) {

        String csvPath =
                csvPathField
                        .getText()
                        .trim();

        if (
                csvPath.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a CSV file first.",
                    "CSV File",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        File csvFile =
                new File(
                        csvPath
                );

        if (
                !csvFile.exists()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "CSV file does not exist.",
                    "CSV File",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        importButton.setEnabled(
                false
        );

        browseButton.setEnabled(
                false
        );

        new Thread(
                () -> {

                    try {

                        SwingUtilities.invokeLater(
                                () ->
                                        resultArea.setText(
                                                "Importing CSV...\n\n"
                                        )
                        );

                        CSVImporter importer =
                                new CSVImporter(
                                        DATABASE_PATH
                                );

                        int imported =
                                importer.importCSV(
                                        csvPath
                                );

                        int totalRecords =
                                databaseReader
                                        .getTotalRecords();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            "CSV import completed.\n\n"
                                                    + "New records imported: "
                                                    + imported
                                                    + "\n\n"
                                                    + "Total maintenance records: "
                                                    + totalRecords
                                    );

                                    importButton
                                            .setEnabled(true);

                                    browseButton
                                            .setEnabled(true);
                                }
                        );

                    } catch (
                            Exception e
                    ) {

                        e.printStackTrace();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            "CSV import failed:\n\n"
                                                    + e.getMessage()
                                    );

                                    importButton
                                            .setEnabled(true);

                                    browseButton
                                            .setEnabled(true);
                                }
                        );
                    }

                }
        ).start();
    }

    /*
     * ============================================================
     * UPDATE EMBEDDINGS
     * ============================================================
     */

    private void updateEmbeddings(
            ActionEvent event) {

        updateButton.setEnabled(
                false
        );

        importButton.setEnabled(
                false
        );

        searchButton.setEnabled(
                false
        );

        new Thread(
                () -> {

                    try {

                        SwingUtilities.invokeLater(
                                () ->
                                        resultArea.setText(
                                                "Updating search index...\n\n"
                                                        + "Please wait..."
                                        )
                        );

                        embeddingProcessor.processAll(
                                100
                        );

                        /*
                         * IMPORTANT:
                         *
                         * These methods throw Exception.
                         * Therefore they are called here,
                         * inside the try block, rather than
                         * inside invokeLater().
                         */

                        int totalRecords =
                                databaseReader
                                        .getTotalRecords();

                        int totalEmbeddings =
                                vectorStore
                                        .getEmbeddingCount();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            "Search index updated successfully.\n\n"
                                                    + "Maintenance records: "
                                                    + totalRecords
                                                    + "\n"
                                                    + "Stored embeddings: "
                                                    + totalEmbeddings
                                                    + "\n\n"
                                                    + "Only new records were embedded."
                                    );

                                    updateButton
                                            .setEnabled(true);

                                    importButton
                                            .setEnabled(true);

                                    searchButton
                                            .setEnabled(true);
                                }
                        );

                    } catch (
                            Exception e
                    ) {

                        e.printStackTrace();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            "Embedding update failed:\n\n"
                                                    + e.getMessage()
                                    );

                                    updateButton
                                            .setEnabled(true);

                                    importButton
                                            .setEnabled(true);

                                    searchButton
                                            .setEnabled(true);
                                }
                        );
                    }

                }
        ).start();
    }

    /*
     * ============================================================
     * SEARCH
     * ============================================================
     */

    private void search(
            ActionEvent event) {

        String query =
                queryArea
                        .getText()
                        .trim();

        if (
                query.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a maintenance problem.",
                    "Search",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        searchButton.setEnabled(
                false
        );

        new Thread(
                () -> {

                    try {

                        SwingUtilities.invokeLater(
                                () ->
                                        resultArea.setText(
                                                "Searching...\n\n"
                                        )
                        );

                        /*
                         * ========================================
                         * QUERY EMBEDDING
                         * ========================================
                         */

                        long embeddingStart =
                                System.nanoTime();

                        float[] queryEmbedding =
                                embeddingModel.embed(
                                        query
                                );

                        long embeddingEnd =
                                System.nanoTime();

                        double embeddingTime =
                                (
                                        embeddingEnd
                                                - embeddingStart
                                )
                                        / 1_000_000.0;

                        /*
                         * ========================================
                         * VECTOR SEARCH
                         * ========================================
                         */

                        long searchStart =
                                System.nanoTime();

                        List<VectorSearch.SearchResult>
                                results =
                                vectorSearch.search(
                                        queryEmbedding,
                                        5
                                );

                        long searchEnd =
                                System.nanoTime();

                        double searchTime =
                                (
                                        searchEnd
                                                - searchStart
                                )
                                        / 1_000_000.0;

                        /*
                         * ========================================
                         * BUILD RESULTS
                         * ========================================
                         */

                        StringBuilder output =
                                new StringBuilder();

                        output.append(
                                "QUERY\n"
                        );

                        output.append(
                                "========================================\n"
                        );

                        output.append(
                                query
                        );

                        output.append(
                                "\n\n"
                        );

                        output.append(
                                String.format(
                                        "Embedding time: %.2f ms%n",
                                        embeddingTime
                                )
                        );

                        output.append(
                                String.format(
                                        "Search time: %.2f ms%n",
                                        searchTime
                                )
                        );

                        output.append(
                                "\n"
                        );

                        output.append(
                                "TOP RESULTS\n"
                        );

                        output.append(
                                "========================================\n\n"
                        );

                        if (
                                results.isEmpty()
                        ) {

                            output.append(
                                    "No results found."
                            );

                        } else {

                            for (
                                    int i = 0;
                                    i < results.size();
                                    i++
                            ) {

                                VectorSearch.SearchResult
                                        result =
                                        results.get(i);

                                DatabaseReader.MaintenanceRecord
                                        record =
                                        databaseReader
                                                .getRecordById(
                                                        result.recordId
                                                );

                                output.append(
                                        "RESULT "
                                );

                                output.append(
                                        i + 1
                                );

                                output.append(
                                        "\n"
                                );

                                output.append(
                                        "----------------------------------------\n"
                                );

                                output.append(
                                        String.format(
                                                "Similarity: %.4f%n",
                                                result.similarity
                                        )
                                );

                                output.append(
                                        "Record ID: "
                                );

                                output.append(
                                        result.recordId
                                );

                                output.append(
                                        "\n"
                                );

                                if (
                                        record != null
                                ) {

                                    output.append(
                                            "Problem: "
                                    );

                                    output.append(
                                            record.problemDescription
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Root Cause: "
                                    );

                                    output.append(
                                            record.rootCause
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Corrective Action: "
                                    );

                                    output.append(
                                            record.correctiveAction
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Area: "
                                    );

                                    output.append(
                                            record.area
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Line: "
                                    );

                                    output.append(
                                            record.line
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Station: "
                                    );

                                    output.append(
                                            record.station
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Shift: "
                                    );

                                    output.append(
                                            record.shift
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Attended By: "
                                    );

                                    output.append(
                                            record.attendedBy
                                    );

                                    output.append(
                                            "\n"
                                    );

                                    output.append(
                                            "Status: "
                                    );

                                    output.append(
                                            record.status
                                    );

                                    output.append(
                                            "\n"
                                    );
                                }

                                output.append(
                                        "\n"
                                );
                            }
                        }

                        String finalOutput =
                                output.toString();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            finalOutput
                                    );

                                    searchButton
                                            .setEnabled(true);
                                }
                        );

                    } catch (
                            Exception e
                    ) {

                        e.printStackTrace();

                        SwingUtilities.invokeLater(
                                () -> {

                                    resultArea.setText(
                                            "Search failed:\n\n"
                                                    + e.getMessage()
                                    );

                                    searchButton
                                            .setEnabled(true);
                                }
                        );
                    }

                }
        ).start();
    }

    /*
     * ============================================================
     * MAIN
     * ============================================================
     */

    public static void main(
            String[] args) {

        SwingUtilities.invokeLater(
                () -> {

                    MaintenanceGUI gui =
                            new MaintenanceGUI();

                    gui.setVisible(
                            true
                    );
                }
        );
    }
}


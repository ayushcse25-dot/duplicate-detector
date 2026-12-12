package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;

import core.FileScanner;
import core.DuplicateFinder;
import model.FileInfo;
import model.DuplicateGroup;

public class MainFrame extends JFrame {

    private JTextField directoryField;
    private JButton browseButton;
    private JButton scanButton;
    private JLabel statusLabel;
    private JLabel summaryLabel;

    private DefaultTableModel tableModel;

    public MainFrame() {

        setTitle("Duplicate Detective");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 550));

        createInterface();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);

        JLabel title = new JLabel("Duplicate Detective");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "Find duplicate files and reclaim your storage space."
        );
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(subtitle);

        // Folder selection
        JPanel folderPanel = new JPanel(new BorderLayout(10, 10));
        folderPanel.setOpaque(false);
        folderPanel.setBorder(
            BorderFactory.createTitledBorder("Select Directory")
        );

        directoryField = new JTextField();
        directoryField.setEditable(false);

        browseButton = new JButton("Browse Folder");
        browseButton.addActionListener(e -> chooseDirectory());

        folderPanel.add(directoryField, BorderLayout.CENTER);
        folderPanel.add(browseButton, BorderLayout.EAST);

        // Scan button
        scanButton = new JButton("Scan for Duplicates");
        scanButton.addActionListener(e -> startScan());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setOpaque(false);
        actionPanel.add(scanButton);

        // Top section
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        topPanel.add(header);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(folderPanel);
        topPanel.add(actionPanel);

        // Results table
        String[] columns = {
            "Group",
            "File Name",
            "Size",
            "File Location"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(28);
        resultsTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Duplicate Files")
        );

        // Bottom section
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        summaryLabel = new JLabel(
            "Files scanned: 0 | Duplicate groups: 0 | Potential savings: 0 B"
        );

        statusLabel = new JLabel("Select a folder to begin.");

        bottomPanel.add(summaryLabel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        // Main layout
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void chooseDirectory() {

        JFileChooser chooser = new JFileChooser();

        chooser.setFileSelectionMode(
            JFileChooser.DIRECTORIES_ONLY
        );

        if (chooser.showOpenDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            File directory = chooser.getSelectedFile();

            directoryField.setText(directory.getAbsolutePath());
            statusLabel.setText("Directory selected successfully.");
            tableModel.setRowCount(0);
            summaryLabel.setText(
                "Files scanned: 0 | Duplicate groups: 0 | Potential savings: 0 B"
            );
        }
    }

    private void startScan() {

        String path = directoryField.getText();

        if (path.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a directory first.",
                "No Directory Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        scanButton.setEnabled(false);
        browseButton.setEnabled(false);

        statusLabel.setText("Scanning files. Please wait...");
        tableModel.setRowCount(0);

        SwingWorker<ScanResult, Void> worker =
            new SwingWorker<ScanResult, Void>() {

            @Override
            protected ScanResult doInBackground() throws Exception {

                FileScanner scanner = new FileScanner();
                DuplicateFinder finder = new DuplicateFinder();

                List<FileInfo> files =
                    scanner.scan(new File(path));

                List<DuplicateGroup> duplicates =
                    finder.findDuplicates(files);

                return new ScanResult(files.size(), duplicates);
            }

            @Override
            protected void done() {

                try {

                    ScanResult result = get();

                    int groupNumber = 1;
                    long savedSpace = 0;

                    for (DuplicateGroup group : result.groups) {

                        savedSpace += group.getRecoverableSpace();

                        for (FileInfo file : group.getFiles()) {

                            tableModel.addRow(new Object[] {
                                groupNumber,
                                file.getFileName(),
                                formatSize(file.getFileSize()),
                                file.getFilePath().toString()
                            });
                        }

                        groupNumber++;
                    }

                    int duplicateFiles = 0;
                    int redundantCopies = 0;

                    for (DuplicateGroup group : result.groups) {
                        duplicateFiles += group.getFiles().size();
                        redundantCopies += group.getFiles().size() - 1;
                    }

                    summaryLabel.setText(
                        "Files scanned: " + result.totalFiles
                        + " | Duplicate groups: " + result.groups.size()
                        + " | Duplicate files: " + duplicateFiles
                        + " | Redundant copies: " + redundantCopies
                        + " | Potential savings: " + formatSize(savedSpace)
                    );

                    statusLabel.setText(
                        result.groups.isEmpty()
                        ? "Scan completed. No duplicates found."
                        : "Scan completed successfully."
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    statusLabel.setText("Scan was interrupted.");

                } catch (ExecutionException e) {

                    statusLabel.setText("Scanning failed.");

                    JOptionPane.showMessageDialog(
                        MainFrame.this,
                        "Error: " + e.getCause().getMessage(),
                        "Scanning Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    scanButton.setEnabled(true);
                    browseButton.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private String formatSize(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        }

        if (bytes < 1024L * 1024 * 1024) {
            return String.format(
                "%.2f MB",
                bytes / (1024.0 * 1024)
            );
        }

        return String.format(
            "%.2f GB",
            bytes / (1024.0 * 1024 * 1024)
        );
    }

    // Stores the result of one scanning operation
    private static class ScanResult {

        private int totalFiles;
        private List<DuplicateGroup> groups;

        public ScanResult(int totalFiles, List<DuplicateGroup> groups) {
            this.totalFiles = totalFiles;
            this.groups = groups;
        }
    }
}

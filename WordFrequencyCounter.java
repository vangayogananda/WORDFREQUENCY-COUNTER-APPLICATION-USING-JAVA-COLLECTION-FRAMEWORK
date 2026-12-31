import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.regex.*;

public class WordFrequencyCounter extends JFrame {

    JTextArea inputArea;
    JTable resultTable;
    JLabel totalLabel, uniqueLabel;

    WordFrequencyCounter() {

        setTitle("Word Frequency Counter");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel heading = new JLabel(
            "WORD FREQUENCY COUNTER",
            JLabel.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(30, 80, 160));

        inputArea = new JTextArea(8, 30);
        inputArea.setFont(new Font("Arial", Font.PLAIN, 16));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);

        JScrollPane inputScroll = new JScrollPane(inputArea);

        JButton analyzeButton = new JButton("Analyze Text");
        JButton clearButton = new JButton("Clear");
        JButton sortButton = new JButton("Sort A-Z");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(analyzeButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(clearButton);

        String[] columns = {"Word", "Frequency"};

        DefaultTableModel model =
            new DefaultTableModel(columns, 0);

        resultTable = new JTable(model);
        resultTable.setFont(new Font("Arial", Font.PLAIN, 15));
        resultTable.setRowHeight(25);

        JScrollPane tableScroll = new JScrollPane(resultTable);

        totalLabel = new JLabel("Total Words: 0");
        uniqueLabel = new JLabel("Unique Words: 0");

        JPanel infoPanel = new JPanel();
        infoPanel.add(totalLabel);
        infoPanel.add(uniqueLabel);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(new JLabel("Enter your text below:"),
                     BorderLayout.CENTER);
        topPanel.add(inputScroll, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(tableScroll, BorderLayout.CENTER);
        bottomPanel.add(infoPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(bottomPanel, BorderLayout.CENTER);

        add(mainPanel);

        analyzeButton.addActionListener(e -> analyzeText());

        sortButton.addActionListener(e -> sortWords());

        clearButton.addActionListener(e -> clearData());

        setVisible(true);
    }

    void analyzeText() {

        String text = inputArea.getText().toLowerCase();

        if (text.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter some text!"
            );
            return;
        }

        HashMap<String, Integer> frequency = new HashMap<>();

        String[] words = text.split("[^\\p{L}\\p{N}]+");

        int totalWords = 0;

        for (String word : words) {

            if (!word.isEmpty()) {

                frequency.put(
                    word,
                    frequency.getOrDefault(word, 0) + 1
                );

                totalWords++;
            }
        }

        displayResults(frequency);

        totalLabel.setText("Total Words: " + totalWords);

        uniqueLabel.setText(
            "Unique Words: " + frequency.size()
        );
    }

    void displayResults(HashMap<String, Integer> frequency) {

        DefaultTableModel model =
            (DefaultTableModel) resultTable.getModel();

        model.setRowCount(0);

        for (Map.Entry<String, Integer> entry :
             frequency.entrySet()) {

            model.addRow(new Object[]{
                entry.getKey(),
                entry.getValue()
            });
        }
    }

    void sortWords() {

        DefaultTableModel model =
            (DefaultTableModel) resultTable.getModel();

        int rows = model.getRowCount();

        ArrayList<String> words = new ArrayList<>();

        HashMap<String, Integer> frequency = new HashMap<>();

        for (int i = 0; i < rows; i++) {

            String word = model.getValueAt(i, 0).toString();

            int count = Integer.parseInt(
                model.getValueAt(i, 1).toString()
            );

            words.add(word);
            frequency.put(word, count);
        }

        Collections.sort(words);

        model.setRowCount(0);

        for (String word : words) {

            model.addRow(new Object[]{
                word,
                frequency.get(word)
            });
        }
    }

    void clearData() {

        inputArea.setText("");

        DefaultTableModel model =
            (DefaultTableModel) resultTable.getModel();

        model.setRowCount(0);

        totalLabel.setText("Total Words: 0");
        uniqueLabel.setText("Unique Words: 0");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new WordFrequencyCounter()
        );
    }
}
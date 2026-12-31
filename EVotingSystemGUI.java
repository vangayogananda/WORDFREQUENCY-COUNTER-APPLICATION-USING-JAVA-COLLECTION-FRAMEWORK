import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import javax.crypto.Cipher;
import java.util.*;
import java.util.List;
import java.util.Base64;

public class EVotingSystemGUI extends JFrame {

    Color bg = new Color(13, 15, 23);
    Color card = new Color(27, 30, 43);
    Color blue = new Color(55, 120, 220);
    Color gold = new Color(255, 190, 65);
    Color white = Color.WHITE;

    HashMap<String, String> voters = new HashMap<>();
    HashMap<String, String> encryptedVotes = new HashMap<>();
    HashSet<String> votersWhoVoted = new HashSet<>();
    ArrayList<String> auditTrail = new ArrayList<>();
    LinkedList<String> pendingVotes = new LinkedList<>();
    TreeMap<String, Integer> voteCounts = new TreeMap<>();
    PriorityQueue<CandidateScore> leaderboard =
            new PriorityQueue<>((a, b) -> b.votes - a.votes);

    DefaultTableModel resultModel;
    DefaultTableModel auditModel;
    JTable resultTable;
    JTable auditTable;
    JComboBox<String> voterBox;
    JComboBox<String> candidateBox;
    JLabel statusLabel;

    KeyPair rsaKeyPair;
    String[] candidates = {"Alice", "Bob", "Charlie"};

    class CandidateScore {
        String name;
        int votes;
        CandidateScore(String name, int votes) {
            this.name = name;
            this.votes = votes;
        }
    }

    EVotingSystemGUI() {
        voters.put("V101", "Yogananda");
        voters.put("V102", "Rahul");
        voters.put("V103", "Priya");
        voters.put("V104", "Ananya");

        for (String candidate : candidates) {
            voteCounts.put(candidate, 0);
        }

        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            rsaKeyPair = generator.generateKeyPair();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not initialize RSA encryption: " + ex.getMessage());
        }

        setTitle("E-VOTE | Online Voting System");
        setSize(1050, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(header(), BorderLayout.NORTH);
        add(mainPage(), BorderLayout.CENTER);
        refreshTables();
        setVisible(true);
    }

    JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bg);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel logo = new JLabel("E-VOTE");
        logo.setForeground(blue);
        logo.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel subtitle = new JLabel("  Secure Digital Election System");
        subtitle.setForeground(gold);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(logo, BorderLayout.WEST);
        panel.add(subtitle, BorderLayout.EAST);
        return panel;
    }

    JPanel mainPage() {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(bg);
        page.setBorder(new EmptyBorder(15, 25, 20, 25));

        JLabel heading = new JLabel("E-VOTING SYSTEM MANAGEMENT");
        heading.setForeground(white);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        page.add(heading, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(card);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel voterHeading = new JLabel("VOTER LOGIN");
        voterHeading.setForeground(gold);
        voterHeading.setFont(new Font("Arial", Font.BOLD, 19));

        JLabel voterLabel = new JLabel("Select registered voter:");
        voterLabel.setForeground(white);
        voterBox = new JComboBox<>();
        for (Map.Entry<String, String> entry : voters.entrySet()) {
            voterBox.addItem(entry.getKey() + " - " + entry.getValue());
        }

        JLabel candidateLabel = new JLabel("Select candidate:");
        candidateLabel.setForeground(white);
        candidateBox = new JComboBox<>(candidates);

        JButton castButton = new JButton("CAST VOTE");
        castButton.setBackground(blue);
        castButton.setForeground(white);
        castButton.setFocusPainted(false);
        castButton.addActionListener(e -> castVote());

        JButton registerButton = new JButton("REGISTER NEW VOTER");
        registerButton.addActionListener(e -> registerVoter());

        statusLabel = new JLabel("One voter can cast only one vote.");
        statusLabel.setForeground(gold);

        leftPanel.add(voterHeading);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(voterLabel);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(voterBox);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(candidateLabel);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(candidateBox);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(castButton);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(registerButton);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(statusLabel);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(bg);

        JLabel resultHeading = new JLabel("LIVE ELECTION RESULTS");
        resultHeading.setForeground(gold);
        resultHeading.setFont(new Font("Arial", Font.BOLD, 19));

        String[] columns = {"Candidate", "Votes"};
        resultModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resultTable = new JTable(resultModel);
        styleTable(resultTable);

        JPanel results = new JPanel(new BorderLayout(8, 8));
        results.setBackground(card);
        results.setBorder(new EmptyBorder(12, 12, 12, 12));
        results.add(resultHeading, BorderLayout.NORTH);
        results.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        JLabel auditHeading = new JLabel("VOTING AUDIT TRAIL");
        auditHeading.setForeground(gold);
        auditHeading.setFont(new Font("Arial", Font.BOLD, 17));

        auditModel = new DefaultTableModel(new String[]{"Activity"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        auditTable = new JTable(auditModel);
        styleTable(auditTable);

        JPanel audit = new JPanel(new BorderLayout(8, 8));
        audit.setBackground(card);
        audit.setBorder(new EmptyBorder(12, 12, 12, 12));
        audit.add(auditHeading, BorderLayout.NORTH);
        audit.add(new JScrollPane(auditTable), BorderLayout.CENTER);

        rightPanel.add(results, BorderLayout.CENTER);
        rightPanel.add(audit, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setBackground(bg);
        center.add(leftPanel);
        center.add(rightPanel);

        JButton leaderboardButton = new JButton("SHOW LEADERBOARD");
        leaderboardButton.addActionListener(e -> showLeaderboard());

        JButton pendingButton = new JButton("PENDING VOTES");
        pendingButton.addActionListener(e -> showPendingVotes());

        JButton exitButton = new JButton("EXIT");
        exitButton.addActionListener(e -> dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottom.setBackground(bg);
        bottom.add(leaderboardButton);
        bottom.add(pendingButton);
        bottom.add(exitButton);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(bg);
        content.add(center, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setBackground(card);
        table.setForeground(white);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setBackground(blue);
        table.getTableHeader().setForeground(white);
    }

    void castVote() {
        String selected = (String) voterBox.getSelectedItem();
        if (selected == null) return;

        String voterId = selected.split(" - ")[0];
        String voterName = voters.get(voterId);

        if (votersWhoVoted.contains(voterId)) {
            JOptionPane.showMessageDialog(this,
                    voterName + " has already voted!",
                    "Duplicate Vote", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String candidate = (String) candidateBox.getSelectedItem();
        if (candidate == null) return;

        pendingVotes.add(voterId);
        try {
            String encrypted = encryptVote(candidate);
            encryptedVotes.put(voterId, encrypted);
            votersWhoVoted.add(voterId);

            // Process the pending vote in FIFO order.
            String processedVoter = pendingVotes.removeFirst();
            String decryptedCandidate = decryptVote(encryptedVotes.get(processedVoter));
            voteCounts.put(decryptedCandidate, voteCounts.get(decryptedCandidate) + 1);

            auditTrail.add("Vote recorded for " + voterName
                    + " (" + voterId + ") at " + new Date());
            statusLabel.setText("Vote successfully recorded for " + voterName + ".");
            refreshTables();

            JOptionPane.showMessageDialog(this,
                    "Your vote has been cast successfully!\n"
                    + "Your vote is stored in encrypted form.",
                    "Vote Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            votersWhoVoted.remove(voterId);
            encryptedVotes.remove(voterId);
            pendingVotes.remove(voterId);
            JOptionPane.showMessageDialog(this,
                    "Unable to process vote: " + ex.getMessage());
        }
    }

    String encryptVote(String vote) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, rsaKeyPair.getPublic());
        byte[] encrypted = cipher.doFinal(vote.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    String decryptVote(String encryptedVote) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, rsaKeyPair.getPrivate());
        byte[] decoded = Base64.getDecoder().decode(encryptedVote);
        return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
    }

    void registerVoter() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        Object[] fields = {
            "Voter ID:", idField,
            "Voter Name:", nameField
        };

        int choice = JOptionPane.showConfirmDialog(this, fields,
                "VOTER REGISTRATION", JOptionPane.OK_CANCEL_OPTION);

        if (choice != JOptionPane.OK_OPTION) return;

        String id = idField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both voter ID and name.");
            return;
        }
        if (voters.containsKey(id)) {
            JOptionPane.showMessageDialog(this, "This voter ID already exists.");
            return;
        }

        voters.put(id, name);
        voterBox.addItem(id + " - " + name);
        auditTrail.add("New voter registered: " + name + " (" + id + ")");
        refreshTables();
        JOptionPane.showMessageDialog(this, "Voter registered successfully!");
    }

    void refreshTables() {
        if (resultModel == null || auditModel == null) return;

        resultModel.setRowCount(0);
        for (Map.Entry<String, Integer> entry : voteCounts.entrySet()) {
            resultModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        auditModel.setRowCount(0);
        for (String activity : auditTrail) {
            auditModel.addRow(new Object[]{activity});
        }
    }

    void showLeaderboard() {
        PriorityQueue<CandidateScore> ranking = new PriorityQueue<>(
                (a, b) -> b.votes - a.votes);
        for (Map.Entry<String, Integer> entry : voteCounts.entrySet()) {
            ranking.add(new CandidateScore(entry.getKey(), entry.getValue()));
        }

        StringBuilder output = new StringBuilder("ELECTION LEADERBOARD\n\n");
        int rank = 1;
        int highest = -1;
        List<String> winners = new ArrayList<>();

        while (!ranking.isEmpty()) {
            CandidateScore score = ranking.poll();
            output.append(rank++).append(". ").append(score.name)
                    .append(" - ").append(score.votes).append(" vote(s)\n");
            if (score.votes > highest) {
                highest = score.votes;
                winners.clear();
                winners.add(score.name);
            } else if (score.votes == highest) {
                winners.add(score.name);
            }
        }

        if (highest == 0) {
            output.append("\nNo votes have been cast yet.");
        } else if (winners.size() == 1) {
            output.append("\nLeading candidate: ").append(winners.get(0));
        } else {
            output.append("\nTie between: ").append(String.join(", ", winners));
        }

        JOptionPane.showMessageDialog(this, output.toString(),
                "LEADERBOARD", JOptionPane.INFORMATION_MESSAGE);
    }

    void showPendingVotes() {
        String message = pendingVotes.isEmpty()
                ? "There are no pending votes."
                : "Pending voter IDs: " + pendingVotes;
        JOptionPane.showMessageDialog(this, message, "PENDING VOTES",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EVotingSystemGUI());
    }
}
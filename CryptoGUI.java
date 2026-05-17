package INFO.capolavoro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class CryptoGUI extends JFrame {

    private JTextField inputField;
    private JTextField outputField;
    private JPasswordField passwordField;
    private JTextArea hashArea;

    public CryptoGUI() {

        setTitle("CryptoFile AES");
        setSize(800, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // DARK BACKGROUND
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        Font font = new Font("Segoe UI", Font.PLAIN, 15);

        // TITLE
        JLabel title = new JLabel("CRYPTOFILE AES", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        panel.add(title, gbc);
        gbc.gridwidth = 1;

        // INPUT
        addLabel(panel, gbc, "Input File:", 1, font);

        inputField = new JTextField();
        style(inputField, font);

        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(inputField, gbc);

        JButton browseInput = button("Browse");
        gbc.gridx = 2;
        panel.add(browseInput, gbc);

        // OUTPUT
        addLabel(panel, gbc, "Output File:", 2, font);

        outputField = new JTextField();
        style(outputField, font);

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(outputField, gbc);

        JButton browseOutput = button("Browse");
        gbc.gridx = 2;
        panel.add(browseOutput, gbc);

        // PASSWORD
        addLabel(panel, gbc, "Password:", 3, font);

        passwordField = new JPasswordField();
        style(passwordField, font);

        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(passwordField, gbc);

        // SHA
        addLabel(panel, gbc, "SHA-256:", 4, font);

        hashArea = new JTextArea(3, 20);
        hashArea.setBackground(Color.BLACK);
        hashArea.setForeground(Color.GREEN);
        hashArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        hashArea.setEditable(false);

        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(new JScrollPane(hashArea), gbc);
        gbc.gridwidth = 1;

        // BUTTONS
        JButton encryptButton = button("Encrypt");
        JButton decryptButton = button("Decrypt");

        gbc.gridx = 1; gbc.gridy = 5;
        panel.add(encryptButton, gbc);

        gbc.gridx = 2;
        panel.add(decryptButton, gbc);

        // EVENTS
        browseInput.addActionListener(e -> choose(inputField));
        browseOutput.addActionListener(e -> save(outputField));

        encryptButton.addActionListener(e -> encrypt());
        decryptButton.addActionListener(e -> decrypt());

        add(panel);
        setVisible(true);
    }

    // ===== UTILS UI =====

    private void addLabel(JPanel panel, GridBagConstraints gbc,
                          String text, int y, Font font) {

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(font);

        gbc.gridx = 0;
        gbc.gridy = y;

        panel.add(label, gbc);
    }

    private void style(JComponent c, Font font) {
        c.setFont(font);
        c.setPreferredSize(new Dimension(250, 30));
    }

    private JButton button(String text) {

        JButton b = new JButton(text);
        b.setBackground(new Color(70, 130, 180));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));

        return b;
    }

    private void choose(JTextField field) {

        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(null)
                == JFileChooser.APPROVE_OPTION) {

            field.setText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        }
    }

    private void save(JTextField field) {

        JFileChooser chooser = new JFileChooser();

        if (chooser.showSaveDialog(null)
                == JFileChooser.APPROVE_OPTION) {

            field.setText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        }
    }

    // ===== LOGICA =====

    private void encrypt() {

        try {

            String input = inputField.getText();
            String output = outputField.getText();
            String password = new String(passwordField.getPassword());

            String hash = HashUtils.calculateSHA256(input);
            hashArea.setText(hash);

            CryptoUtils.encryptFile(input, output, password);

            JOptionPane.showMessageDialog(this, "Encrypted!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void decrypt() {

        try {

            String input = inputField.getText();
            String output = outputField.getText();
            String password = new String(passwordField.getPassword());

            CryptoUtils.decryptFile(input, output, password);

            JOptionPane.showMessageDialog(this, "Decrypted!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
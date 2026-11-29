package src.presentation;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/** Small shared helpers so every view looks and behaves the same. */
final class Ui {
    private Ui() {}

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Flight Reservation System", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Title on the left, Logout button on the right. */
    static JPanel header(String text, Runnable onLogout) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> onLogout.run());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, UIManager.getColor("Separator.foreground")),
                new EmptyBorder(8, 12, 8, 12)));
        bar.add(label, BorderLayout.WEST);
        bar.add(logout, BorderLayout.EAST);
        return bar;
    }

    /** Adds a "Label: [field]" row to a GridBagLayout form. */
    static void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }

    static JPanel titled(String title, JPanel inner) {
        inner.setBorder(new CompoundBorder(new TitledBorder(title), new EmptyBorder(4, 4, 4, 4)));
        return inner;
    }
}

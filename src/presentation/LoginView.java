package src.presentation;

import java.awt.*;
import java.util.function.Consumer; //interface for something that takes one value and does something with it, returning nothing
import javax.swing.*;

import src.business.Authenticate;
import src.business.User;

public class LoginView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Consumer<User> onSuccess;
    private final Authenticate authenticate = new Authenticate();
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JButton loginButton = new JButton("Login");
    private final JLabel statusLabel = new JLabel(" ");

    public LoginView(Consumer<User> onSuccess) {
        this.onSuccess = onSuccess;
        setLayout(new GridBagLayout());

        JLabel title = new JLabel("Flight Reservation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel("Please sign in");
        statusLabel.setForeground(new Color(0xB00020));

        JPanel form = new JPanel(new GridBagLayout());
        Ui.addRow(form, 0, "Username:", usernameField);
        Ui.addRow(form, 1, "Password:", passwordField);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{title, subtitle, form, loginButton, statusLabel}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(c);
            box.add(Box.createVerticalStrut(12));
        }
        add(box);

        loginButton.addActionListener(e -> attemptLogin());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(loginButton);   // Enter key logs in
        }
    }

    private void attemptLogin() {
        try {
            User user = authenticate.login(usernameField.getText(), new String(passwordField.getPassword()));
            statusLabel.setText(" ");
            onSuccess.accept(user);
        } catch (IllegalArgumentException ex) {          // blank field or wrong credentials
            statusLabel.setText(ex.getMessage());
            passwordField.setText("");
        } catch (RuntimeException ex) {                  // database problem
            Ui.error(this, ex.getMessage());
        }
    }

    public void clear() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
        usernameField.requestFocusInWindow();
    }
}
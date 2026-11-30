package src.presentation;

import java.awt.*;
import java.util.function.Consumer; //interface for something that takes one value and does something with it, returning nothing
import javax.swing.*;
import src.business.Authenticate;
import src.business.Customer;
import src.business.FlightAgent;
import src.business.SystemAdministrator;
import src.business.User;

public class LoginView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Consumer<User> onSuccess;
    private final Authenticate authenticate = new Authenticate();
    private Class<? extends User> selectedRole;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JButton loginButton = new JButton("Login");
    private final JButton backButton = new JButton("Back");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel subtitle = new JLabel("Please sign in");

    public LoginView(Consumer<User> onSuccess, Runnable onBack) {
        this.onSuccess = onSuccess;
        setLayout(new GridBagLayout());

        JLabel title = new JLabel("Flight Reservation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        statusLabel.setForeground(new Color(0xB00020));

        JPanel form = new JPanel(new GridBagLayout());
        Ui.addRow(form, 0, "Username:", usernameField);
        Ui.addRow(form, 1, "Password:", passwordField);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(backButton);
        buttons.add(loginButton);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{title, subtitle, form, buttons, statusLabel}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(c);
            box.add(Box.createVerticalStrut(12));
        }
        add(box);

        loginButton.addActionListener(e -> attemptLogin());
        backButton.addActionListener(e -> onBack.run());
    }

    public void setRole(Class<? extends User> role) {
        selectedRole = role;
        if(role == Customer.class) {
            subtitle.setText("Customer Login");
        } else if (role == FlightAgent.class) {
            subtitle.setText("Flight Agent Login");
        } else if (role == SystemAdministrator.class) {
            subtitle.setText("System Administrator Login");
        }
        clear();
    }

    public void focusLogin() {
        if(getRootPane() != null) {
            getRootPane().setDefaultButton(loginButton);
        }
        usernameField.requestFocusInWindow();
    }

    private void attemptLogin() {
        try {
            User user = authenticate.login(usernameField.getText(), new String(passwordField.getPassword()));
            if (selectedRole == null || !selectedRole.isInstance(user)) {
                throw new IllegalArgumentException("This account does not match the selected user type.");
            }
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
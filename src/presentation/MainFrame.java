package src.presentation;

import java.awt.CardLayout;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import src.business.Customer;
import src.business.FlightAgent;
import src.business.SystemAdministrator;
import src.business.SystemTimer;
import src.business.User;

/** Application window. Swaps between the login screen and the view for the user's role. */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String ROLE_SELECTION = "roleSelection";
    private static final String LOGIN = "login";
    private static final String HOME = "home";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginView loginView;
    private final Session session = new Session();
    private final SystemTimer systemTimer = new SystemTimer();
    private JPanel homeView;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainFrame().setVisible(true);
        });
    }

    public MainFrame() {
        setTitle("Flight Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        loginView = new LoginView(this::onLogin, this::showRoleSelection);
        RoleSelectionView roleSelectionView = new RoleSelectionView(this::showLogin);
        root.add(roleSelectionView, ROLE_SELECTION);
        root.add(loginView, LOGIN);
        setContentPane(root);
        showRoleSelection();

        systemTimer.start();
    }

    private void showLogin(Class<? extends User> role) {
        loginView.setRole(role);
        cards.show(root, LOGIN);
        loginView.focusLogin();
    }

    private void showRoleSelection() {
        loginView.clear();
        cards.show(root, ROLE_SELECTION);
        getRootPane().setDefaultButton(null);
    }

    private void onLogin(User user) {
        session.setCurrentUser(user);

        if (user instanceof SystemAdministrator) {
            homeView = new AdminView((SystemAdministrator) user, this::logout);
        } else if (user instanceof FlightAgent) {
            homeView = new AgentView((FlightAgent) user, session, this::logout);
        } else if (user instanceof Customer) {
            homeView = new CustomerView((Customer) user, session, this::logout);
        } else {
            Ui.error(this, "Unsupported account type.");
            return;
        }

        root.add(homeView, HOME);
        cards.show(root, HOME);
        getRootPane().setDefaultButton(null);
    }

    private void logout() {
        session.getCurrentUser().logout();
        session.setCurrentUser(null);
        showRoleSelection();
        if (homeView != null) {
            root.remove(homeView);
            homeView = null;
        }
        root.revalidate();
        root.repaint();
    }
}

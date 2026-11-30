package src.presentation;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

import src.business.User;
import src.business.Customer;
import src.business.FlightAgent;
import src.business.SystemAdministrator;

public class RoleSelectionView extends JPanel {

    private static long serialVersionUID = 1L;

    public RoleSelectionView(
            Consumer<Class<? extends User>> onRoleSelected) {

        setLayout(new GridBagLayout());

        JLabel title = new JLabel("Flight Reservation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));

        JLabel subtitle = new JLabel("Please select your user type");

        JButton customerButton = new JButton("Customer");
        JButton agentButton = new JButton("Flight Agent");
        JButton adminButton = new JButton("System Administrator");

        customerButton.addActionListener(
            e -> onRoleSelected.accept(Customer.class)
        );

        agentButton.addActionListener(
            e -> onRoleSelected.accept(FlightAgent.class)
        );

        adminButton.addActionListener(
            e -> onRoleSelected.accept(SystemAdministrator.class)
        );

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        for (JComponent c : new JComponent[]{
                title, subtitle, customerButton,
                agentButton, adminButton}) {

            c.setAlignmentX(Component.CENTER_ALIGNMENT);

            if (c instanceof JButton) {
                c.setMaximumSize(new Dimension(220, 40));
                c.setPreferredSize(new Dimension(220, 40));
            }

            box.add(c);
            box.add(Box.createVerticalStrut(12));
        }

        add(box);
    }
}
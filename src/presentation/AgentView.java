package src.presentation;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import src.business.Customer;
import src.business.FlightAgent;

public class AgentView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final FlightAgent agent;

    private final JTextField newName = new JTextField(16);
    private final JPasswordField newPassword = new JPasswordField(16);
    private final JTextField editId = new JTextField(16);
    private final JTextField editName = new JTextField(16);
    private final JPasswordField editPassword = new JPasswordField(16);

    public AgentView(FlightAgent agent, Session session, Runnable onLogout) {
        this.agent = agent;
        setLayout(new BorderLayout());
        add(Ui.header("Flight Agent: " + agent.getName(), onLogout), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Customers", buildCustomerTab());
        tabs.addTab("Flight Schedule", new FlightSearchPanel(null, null));   // browse only
        tabs.addTab("Reservations", new ReservationsPanel(session, true));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildCustomerTab() {
        JPanel addForm = new JPanel(new GridBagLayout());
        Ui.addRow(addForm, 0, "Name:", newName);
        Ui.addRow(addForm, 1, "Password:", newPassword);
        JButton add = new JButton("Add Customer");
        add.addActionListener(e -> addCustomer());
        addForm.add(add, buttonConstraints(2));

        JPanel editForm = new JPanel(new GridBagLayout());
        Ui.addRow(editForm, 0, "Customer ID:", editId);
        Ui.addRow(editForm, 1, "New name:", editName);
        Ui.addRow(editForm, 2, "New password:", editPassword);
        JButton save = new JButton("Save Changes");
        save.addActionListener(e -> modifyCustomer());
        editForm.add(save, buttonConstraints(3));

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(new EmptyBorder(12, 12, 12, 12));
        column.add(Ui.titled("Add new customer", addForm));
        column.add(Box.createVerticalStrut(12));
        column.add(Ui.titled("Edit existing customer", editForm));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(column, BorderLayout.NORTH);
        return wrapper;
    }

    private GridBagConstraints buttonConstraints(int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(6, 6, 6, 6);
        return c;
    }

    private void addCustomer() {
        String name = newName.getText().trim();
        String password = new String(newPassword.getPassword());
        if (name.isEmpty() || password.isEmpty()) {
            Ui.error(this, "Name and password are required.");
            return;
        }
        try {
            agent.addNewCustomer(new Customer(0, name, password));   // id is assigned by the database
            Ui.info(this, "Customer \"" + name + "\" added.");
            newName.setText("");
            newPassword.setText("");
        } catch (RuntimeException ex) {
            Ui.error(this, "Could not add customer: " + ex.getMessage());
        }
    }

    private void modifyCustomer() {
        int id;
        try {
            id = Integer.parseInt(editId.getText().trim());
        } catch (NumberFormatException ex) {
            Ui.error(this, "Customer ID must be a number.");
            return;
        }
        String name = editName.getText().trim();
        String password = new String(editPassword.getPassword());
        if (name.isEmpty() || password.isEmpty()) {
            Ui.error(this, "Name and password are required.");
            return;
        }
        try {
            agent.modifyCustomer(new Customer(id, name, password));
            Ui.info(this, "Customer #" + id + " updated.");
            editId.setText("");
            editName.setText("");
            editPassword.setText("");
        } catch (RuntimeException ex) {
            Ui.error(this, "Could not update customer: " + ex.getMessage());
        }
    }
}

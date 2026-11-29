package src.presentation;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import src.business.Flight;
import src.business.Reservation;
import src.business.ReservationObserver;

public class ReservationsPanel extends JPanel implements ReservationObserver {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Res. ID", "Flight #", "Route", "Date", "Price", "Status"};

    private final Session session;
    private final boolean showAll;
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Reservation> rows = new ArrayList<>();

    
    public ReservationsPanel(Session session, boolean showAll) {
        this.session = session;
        this.showAll = showAll;

        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton confirmation = new JButton("View Confirmation");
        JButton modify = new JButton("Modify");
        JButton cancel = new JButton("Cancel Reservation");
        confirmation.addActionListener(e -> showConfirmation());
        modify.addActionListener(e -> modifySelected());
        cancel.addActionListener(e -> cancelSelected());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(confirmation);
        buttons.add(modify);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        session.getReservationController().addObserver(this);
        refresh();
    }

    @Override
    public void update(String message, Reservation reservation) {
        refresh();
    }

    @Override
    public void removeNotify() {
        session.getReservationController().removeObserver(this);
        super.removeNotify();
    }

    public void refresh() {
        rows = showAll ? session.getAllReservations() : session.getMyReservations();
        model.setRowCount(0);
        for (Reservation r : rows) {
            Flight f = session.getFlight(r);
            model.addRow(new Object[]{
                    r.getReservationId(),
                    f == null ? "?" : f.getFlightNumber(),
                    f == null ? "?" : f.getOrigin() + " \u2192 " + f.getDestination(),
                    r.getReservationDate(),
                    String.format("$%.2f", r.getPrice()),
                    r.getStatus() ? "Confirmed" : "Cancelled"});
        }
    }

    private Reservation selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Ui.info(this, "Please select a reservation first.");
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void showConfirmation() {
        Reservation r = selected();
        if (r != null) {
            Ui.info(this, r.generateConfirmation());
        }
    }

    private void cancelSelected() {
        Reservation r = selected();
        if (r == null) return;

        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel reservation #" + r.getReservationId() + "?", "Cancel Reservation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            session.cancel(r);     // throws if already cancelled or within 48 hours
            Ui.info(this, "Reservation #" + r.getReservationId() + " has been cancelled.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void modifySelected() {
        Reservation r = selected();
        if (r == null) return;

        Flight[] chosen = new Flight[1];
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Modify Reservation #" + r.getReservationId() + " - choose a new flight",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(new FlightSearchPanel("Select New Flight", flight -> {
            chosen[0] = flight;
            dialog.dispose();
        }));
        dialog.setSize(950, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (chosen[0] == null) return;
        try {
            session.modify(r, chosen[0]);
            Ui.info(this, "Reservation updated.\n\n" + r.generateConfirmation());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}

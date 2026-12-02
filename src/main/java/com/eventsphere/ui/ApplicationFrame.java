package com.eventsphere.ui;

import com.eventsphere.dsa.Queue;
import com.eventsphere.model.Event;
import com.eventsphere.model.*;
import com.eventsphere.repository.*;
import com.eventsphere.service.*;
import com.eventsphere.service.AuthService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Role-specific desktop workspace. Service methods repeat authorization checks server-side. */
public final class ApplicationFrame extends JFrame {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final User user;
    private final AuthService auth;
    private final EventService eventService;
    private final AdminService adminService;
    private final RegistrationService registrationService;
    private final FinanceService financeService;
    private final RequestService requestService;
    private final UserRepository users;
    private final EventRepository eventRepository;
    private final FinanceRepository financeRepository;
    private final RegistrationRepository registrationRepository;

    private final DefaultTableModel eventModel = new DefaultTableModel(
            new Object[]{"ID", "Event", "Starts", "Ends", "Status", "Budget"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable eventTable = new JTable(eventModel);
    private final JTextField search = new JTextField(18);

    public ApplicationFrame(User user, AuthService auth, EventService eventService, AdminService adminService,
                            RegistrationService registrationService, FinanceService financeService,
                            RequestService requestService, UserRepository users,
                            EventRepository eventRepository, FinanceRepository financeRepository,
                            RegistrationRepository registrationRepository) {
        super("EventSphere — " + user.name() + " (" + user.role() + ")");
        this.user = user;
        this.auth = auth;
        this.eventService = eventService;
        this.adminService = adminService;
        this.registrationService = registrationService;
        this.financeService = financeService;
        this.requestService = requestService;
        this.users = users;
        this.eventRepository = eventRepository;
        this.financeRepository = financeRepository;
        this.registrationRepository = registrationRepository;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        add(buildHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events", buildEventsTab());
        if (user.role() == Role.PARTICIPANT) tabs.addTab("My registrations", buildRegistrationsTab());
        if (user.role() == Role.ORGANIZER) {
            tabs.addTab("My requests", buildOrganizerRequestsTab());
            tabs.addTab("Event finances", buildOrganizerFinanceTab());
        }
        if (user.role() == Role.ADMIN) {
            tabs.addTab("Pending requests", buildAdminRequestsTab());
            tabs.addTab("Organizers", buildOrganizersTab());
            tabs.addTab("Financial reports", buildFinanceTab());
        }
        add(tabs, BorderLayout.CENTER);
        refreshEvents();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        header.add(new JLabel("EventSphere  |  " + user.name() + "  |  " + user.role()), BorderLayout.WEST);
        JButton logout = new JButton("Sign out");
        logout.addActionListener(event -> {
            dispose();
            new LoginFrame(auth, this::openWorkspace).setVisible(true);
        });
        header.add(logout, BorderLayout.EAST);
        return header;
    }

    private JPanel buildEventsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refreshEvents());
        JButton searchButton = new JButton("Search & sort by date");
        searchButton.addActionListener(event -> searchEvents());
        actions.add(new JLabel("Title"));
        actions.add(search);
        actions.add(searchButton);
        actions.add(refresh);
        if (user.role() == Role.ADMIN) {
            JButton create = new JButton("Create event");
            create.addActionListener(event -> createEvent());
            JButton assign = new JButton("Assign organizer");
            assign.addActionListener(event -> assignOrganizer());
            JButton publish = new JButton("Publish");
            publish.addActionListener(event -> publishEvent());
            actions.add(create); actions.add(assign); actions.add(publish);
        } else if (user.role() == Role.PARTICIPANT) {
            JButton register = new JButton("Register for selected event");
            register.addActionListener(event -> registerForEvent());
            actions.add(register);
        } else {
            JButton request = new JButton("Request item");
            request.addActionListener(event -> submitRequest());
            JButton expense = new JButton("Record expense");
            expense.addActionListener(event -> recordExpense());
            actions.add(request); actions.add(expense);
        }
        panel.add(actions, BorderLayout.NORTH);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRegistrationsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Registration", "Event ID", "Status", "Registered"}, 0);
        JTable table = new JTable(model);
        JButton refresh = new JButton("Refresh");
        JButton cancel = new JButton("Cancel selected registration");
        refresh.addActionListener(e -> loadRegistrations(model));
        cancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { info("Select a registration first"); return; }
            try {
                int eventId = (int) model.getValueAt(row, 1);
                if (!registrationService.cancel(user, eventId)) info("Registration was already cancelled");
                loadRegistrations(model);
            } catch (Exception ex) { error(ex); }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(refresh); top.add(cancel);
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        loadRegistrations(model);
        return panel;
    }

    private JPanel buildOrganizerRequestsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Event", "Item", "Quantity", "Status", "Created"}, 0);
        JTable table = new JTable(model);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            try {
                model.setRowCount(0);
                for (ItemRequest r : requestService.forOrganizer(user))
                    model.addRow(new Object[]{r.id(), r.eventId(), r.itemName(), r.quantity(), r.status(), r.createdAt()});
            } catch (Exception ex) { error(ex); }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(refresh);
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        refresh.doClick();
        return panel;
    }

    private JPanel buildAdminRequestsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Event", "Organizer", "Item", "Quantity", "Status"}, 0);
        JTable table = new JTable(model);
        Runnable load = () -> {
            try {
                model.setRowCount(0);
                Queue<ItemRequest> queue = requestService.pendingAsQueue(user);
                while (!queue.isEmpty()) {
                    ItemRequest r = queue.dequeue();
                    model.addRow(new Object[]{r.id(), r.eventId(), r.organizerId(), r.itemName(), r.quantity(), r.status()});
                }
            } catch (Exception ex) { error(ex); }
        };
        JButton approve = new JButton("Approve");
        JButton reject = new JButton("Reject");
        approve.addActionListener(e -> updateRequest(table, model, "APPROVED", load));
        reject.addActionListener(e -> updateRequest(table, model, "REJECTED", load));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(approve); top.add(reject);
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        load.run();
        return panel;
    }

    private JPanel buildOrganizerFinanceTab() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Event", "Budget", "Spent", "Remaining"}, 0);
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            try {
                model.setRowCount(0);
                for (Event event : eventService.list(user)) {
                    BigDecimal spent = financeRepository.spent(event.id());
                    model.addRow(new Object[]{event.title(), event.budget(), spent, event.budget().subtract(spent)});
                }
            } catch (Exception ex) { error(ex); }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(refresh);
        panel.add(top, BorderLayout.NORTH); refresh.doClick();
        return panel;
    }

    private JPanel buildFinanceTab() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Event", "Budget", "Spent", "Remaining"}, 0);
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            try {
                model.setRowCount(0);
                for (Event event : eventService.list(user)) {
                    BigDecimal spent = financeRepository.spent(event.id());
                    model.addRow(new Object[]{event.title(), event.budget(), spent, event.budget().subtract(spent)});
                }
            } catch (Exception ex) { error(ex); }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(refresh);
        panel.add(top, BorderLayout.NORTH); refresh.doClick();
        return panel;
    }

    private JPanel buildOrganizersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Name", "Email"}, 0);
        JTable table = new JTable(model);
        Runnable load = () -> {
            try {
                model.setRowCount(0);
                for (User organizer : users.findByRole(Role.ORGANIZER))
                    model.addRow(new Object[]{organizer.id(), organizer.name(), organizer.email()});
            } catch (Exception ex) { error(ex); }
        };
        JButton create = new JButton("Create organizer account");
        create.addActionListener(e -> createOrganizer(load));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING)); top.add(create);
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        load.run();
        return panel;
    }

    private void refreshEvents() {
        try {
            eventModel.setRowCount(0);
            for (Event event : eventService.list(user))
                eventModel.addRow(new Object[]{event.id(), event.title(), event.startsAt(), event.endsAt(),
                        event.status(), event.budget()});
        } catch (Exception ex) { error(ex); }
    }

    private void searchEvents() {
        try {
            eventModel.setRowCount(0);
            for (Event event : eventService.searchAndSort(user, search.getText()))
                eventModel.addRow(new Object[]{event.id(), event.title(), event.startsAt(), event.endsAt(),
                        event.status(), event.budget()});
        } catch (Exception ex) { error(ex); }
    }

    private void createEvent() {
        JTextField title = new JTextField();
        JTextField description = new JTextField();
        JTextField starts = new JTextField("2026-12-10 09:00");
        JTextField ends = new JTextField("2026-12-10 17:00");
        JTextField budget = new JTextField("0.00");
        JPanel form = form("Title", title, "Description", description, "Start (yyyy-MM-dd HH:mm)", starts,
                "End (yyyy-MM-dd HH:mm)", ends, "Budget", budget);
        if (JOptionPane.showConfirmDialog(this, form, "Create event",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            eventService.create(user, title.getText(), description.getText(),
                    LocalDateTime.parse(starts.getText(), DATE), LocalDateTime.parse(ends.getText(), DATE),
                    new BigDecimal(budget.getText()));
            refreshEvents();
        } catch (Exception ex) { error(ex); }
    }

    private void assignOrganizer() {
        int eventId = selectedEventId();
        if (eventId < 0) return;
        try {
            List<User> organizers = users.findByRole(Role.ORGANIZER);
            if (organizers.isEmpty()) { info("Create an organizer account first"); return; }
            User selected = (User) JOptionPane.showInputDialog(this, "Choose organizer", "Assign organizer",
                    JOptionPane.PLAIN_MESSAGE, null, organizers.toArray(), organizers.get(0));
            if (selected != null) {
                adminService.assignOrganizer(user, eventId, selected.id());
                info("Organizer assigned");
            }
        } catch (Exception ex) { error(ex); }
    }

    private void publishEvent() {
        int eventId = selectedEventId();
        if (eventId < 0) return;
        try {
            eventService.publish(user, eventId);
            refreshEvents();
        } catch (Exception ex) { error(ex); }
    }

    private void registerForEvent() {
        int eventId = selectedEventId();
        if (eventId < 0) return;
        try { registrationService.register(user, eventId); info("Registration confirmed"); }
        catch (Exception ex) { error(ex); }
    }

    private void submitRequest() {
        int eventId = selectedEventId();
        if (eventId < 0) return;
        JTextField item = new JTextField();
        JTextField quantity = new JTextField("1");
        JPanel form = form("Item", item, "Quantity", quantity);
        if (JOptionPane.showConfirmDialog(this, form, "Request event item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            requestService.submit(user, eventId, item.getText(), Integer.parseInt(quantity.getText()));
            info("Request submitted");
        } catch (Exception ex) { error(ex); }
    }

    private void recordExpense() {
        int eventId = selectedEventId();
        if (eventId < 0) return;
        JTextField description = new JTextField();
        JTextField amount = new JTextField("0.00");
        JPanel form = form("Description", description, "Amount", amount);
        if (JOptionPane.showConfirmDialog(this, form, "Record event expense",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            financeService.recordExpense(user, eventId, description.getText(), new BigDecimal(amount.getText()));
            info("Expense recorded");
        } catch (Exception ex) { error(ex); }
    }

    private void createOrganizer(Runnable refresh) {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JPanel form = form("Name", name, "Email", email, "Temporary password (10+ characters)", password);
        if (JOptionPane.showConfirmDialog(this, form, "New organizer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            adminService.createOrganizer(user, name.getText(), email.getText(), new String(password.getPassword()));
            refresh.run();
        } catch (Exception ex) { error(ex); }
    }

    private void loadRegistrations(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            for (Registration r : registrationService.mine(user))
                model.addRow(new Object[]{r.id(), r.eventId(), r.status(), r.registeredAt()});
        } catch (Exception ex) { error(ex); }
    }

    private void updateRequest(JTable table, DefaultTableModel model, String status, Runnable reload) {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a request first"); return; }
        try { requestService.updateStatus(user, (int) model.getValueAt(row, 0), status); reload.run(); }
        catch (Exception ex) { error(ex); }
    }

    private int selectedEventId() {
        int row = eventTable.getSelectedRow();
        if (row < 0) { info("Select an event first"); return -1; }
        return (int) eventModel.getValueAt(row, 0);
    }

    private JPanel form(Object... fields) {
        JPanel panel = new JPanel(new GridLayout(fields.length / 2, 2, 6, 6));
        for (int i = 0; i < fields.length; i += 2) {
            panel.add(new JLabel(fields[i].toString()));
            panel.add((Component) fields[i + 1]);
        }
        return panel;
    }

    private void info(String message) { JOptionPane.showMessageDialog(this, message); }
    private void error(Exception ex) {
        String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    private void openWorkspace(User nextUser) {
        new ApplicationFrame(nextUser, auth, eventService, adminService, registrationService,
                financeService, requestService, users, eventRepository, financeRepository,
                registrationRepository).setVisible(true);
    }
}

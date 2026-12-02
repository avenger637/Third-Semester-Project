package com.eventsphere;

import com.eventsphere.db.Database;
import com.eventsphere.db.Schema;
import com.eventsphere.model.Role;
import com.eventsphere.repository.*;
import com.eventsphere.security.PasswordHasher;
import com.eventsphere.service.*;
import com.eventsphere.ui.ApplicationFrame;
import com.eventsphere.ui.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public final class App {
    private App() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { start(); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "EventSphere startup failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void start() throws Exception {
        Database database = new Database();
        Schema.initialize(database);
        PasswordHasher hasher = new PasswordHasher();
        UserRepository users = new UserRepository(database);
        seedFirstAdmin(users, hasher);

        EventRepository events = new EventRepository(database);
        RegistrationRepository registrations = new RegistrationRepository(database);
        FinanceRepository finance = new FinanceRepository(database);
        RequestRepository requests = new RequestRepository(database);
        AuthService auth = new AuthService(users, hasher);
        EventService eventService = new EventService(events);
        AdminService adminService = new AdminService(events, users, hasher);
        RegistrationService registrationService = new RegistrationService(events, registrations);
        FinanceService financeService = new FinanceService(events, finance);
        RequestService requestService = new RequestService(events, requests);

        showLogin(auth, user -> showApplication(user, auth, eventService, adminService, registrationService,
                financeService, requestService, users, events, finance, registrations));
    }

    private static void seedFirstAdmin(UserRepository users, PasswordHasher hasher) throws SQLException {
        if (users.countAdmins() > 0) return;
        String email = System.getenv("ADMIN_EMAIL");
        String password = System.getenv("ADMIN_PASSWORD");
        if (email == null || password == null || password.length() < 10)
            throw new IllegalStateException("No admin exists. Set ADMIN_EMAIL and ADMIN_PASSWORD (10+ characters) to create the first admin.");
        users.create("System Administrator", email, hasher.hash(password), Role.ADMIN);
    }

    private static void showLogin(AuthService auth, java.util.function.Consumer<com.eventsphere.model.User> onLogin) {
        LoginFrame frame = new LoginFrame(auth, onLogin);
        frame.setVisible(true);
    }

    private static void showApplication(com.eventsphere.model.User user, AuthService auth, EventService eventService,
                                        AdminService adminService, RegistrationService registrationService,
                                        FinanceService financeService, RequestService requestService,
                                        UserRepository users, EventRepository events, FinanceRepository finance,
                                        RegistrationRepository registrations) {
        ApplicationFrame frame = new ApplicationFrame(user, auth, eventService, adminService, registrationService,
                financeService, requestService, users, events, finance, registrations);
        frame.setVisible(true);
    }
}

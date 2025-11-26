package com.example.controller;

import com.example.util.ApplicationContext;
import com.safenest.dao.DeviceDAO;
import com.safenest.dao.HomeDAO;
import com.safenest.dao.UserDAO;
import com.safenest.model.Device;
import com.safenest.model.Home;
import com.safenest.model.User;
import com.safenest.model.enums.AccountStatus;
import com.safenest.model.enums.UserRole;
import com.safenest.util.PasswordHasher;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminUsersController implements Initializable {

    // Sidebar include (from fx:include)
    @FXML
    private SidebarController sidebarController;

    // Users table
    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, String> nameColumn;
    @FXML
    private TableColumn<User, String> emailColumn;
    @FXML
    private TableColumn<User, String> roleColumn;
    @FXML
    private TableColumn<User, String> statusColumn;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    // Detail labels
    @FXML
    private Label detailNameLabel;
    @FXML
    private Label detailEmailLabel;
    @FXML
    private Label detailRoleLabel;
    @FXML
    private Label detailStatusLabel;
    @FXML
    private Label detailHomeAddressLabel;
    @FXML
    private Label detailDevicesCountLabel;

    // Devices table for selected user
    @FXML
    private TableView<Device> devicesTable;
    @FXML
    private TableColumn<Device, String> deviceNameColumn;
    @FXML
    private TableColumn<Device, String> deviceTypeColumn;
    @FXML
    private TableColumn<Device, String> deviceLocationColumn;
    @FXML
    private TableColumn<Device, String> deviceStatusColumn;

    private final ObservableList<Device> devices = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Highlight correct nav item
        if (sidebarController != null) {
            sidebarController.setActivePage("users");
        }

        // Users table columns
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(u ->
                new SimpleStringProperty(u.getValue().getRole() != null
                        ? u.getValue().getRole().name()
                        : "")
        );
        statusColumn.setCellValueFactory(u ->
                new SimpleStringProperty(u.getValue().getStatus() != null
                        ? u.getValue().getStatus().name()
                        : "")
        );
        usersTable.setItems(users);

        // Devices table columns
        deviceNameColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getName()));
        deviceTypeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getDeviceType() != null ? d.getValue().getDeviceType().name() : "")
        );
        deviceLocationColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getLocation()));
        deviceStatusColumn.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getStatus() != null ? d.getValue().getStatus().name() : "")
        );
        devicesTable.setItems(devices);

        // When a user is selected, load their details
        usersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldUser, newUser) -> {
                    if (newUser != null) {
                        loadUserDetails(newUser);
                    } else {
                        clearDetails();
                    }
                });

        clearDetails();
        loadUsers();
    }

    private void clearDetails() {
        if (detailNameLabel != null) detailNameLabel.setText("-");
        if (detailEmailLabel != null) detailEmailLabel.setText("-");
        if (detailRoleLabel != null) detailRoleLabel.setText("-");
        if (detailStatusLabel != null) detailStatusLabel.setText("-");
        if (detailHomeAddressLabel != null) detailHomeAddressLabel.setText("-");
        if (detailDevicesCountLabel != null) detailDevicesCountLabel.setText("(0)");
        devices.clear();
    }

    private void loadUsers() {
        Task<List<User>> task = new Task<>() {
            @Override
            protected List<User> call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    UserDAO userDAO = ctx.getUserDAO();
                    return userDAO.findAll();
                } catch (Exception e) {
                    e.printStackTrace();
                    return List.of();
                }
            }
        };

        task.setOnSucceeded(e -> users.setAll(task.getValue()));
        new Thread(task, "load-users-task").start();
    }

    /** Load selected user's profile, homes and devices */
    private void loadUserDetails(User user) {
        clearDetails();

        Task<Void> task = new Task<>() {
            private List<Home> homes = List.of();
            private List<Device> deviceList = List.of();

            @Override
            protected Void call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    HomeDAO homeDAO = ctx.getHomeDAO();
                    DeviceDAO deviceDAO = ctx.getDeviceDAO();

                    // user can technically have multiple homes
                    homes = homeDAO.findByUserId(user.getUserId());

                    List<Device> allDevices = new ArrayList<>();
                    if (homes != null) {
                        for (Home h : homes) {
                            List<Device> forHome = deviceDAO.findByHomeId(h.getHomeId());
                            if (forHome != null) {
                                allDevices.addAll(forHome);
                            }
                        }
                    }
                    deviceList = allDevices;
                } catch (Exception e) {
                    e.printStackTrace();
                    homes = List.of();
                    deviceList = List.of();
                }
                return null;
            }

            @Override
            protected void succeeded() {
                // Profile
                if (detailNameLabel != null) detailNameLabel.setText(user.getName());
                if (detailEmailLabel != null) detailEmailLabel.setText(user.getEmail());
                if (detailRoleLabel != null && user.getRole() != null)
                    detailRoleLabel.setText(user.getRole().name());
                if (detailStatusLabel != null && user.getStatus() != null)
                    detailStatusLabel.setText(user.getStatus().name());

                // Home(s) address
                if (detailHomeAddressLabel != null) {
                    if (homes == null || homes.isEmpty()) {
                        detailHomeAddressLabel.setText("-");
                    } else if (homes.size() == 1) {
                        detailHomeAddressLabel.setText(homes.get(0).getAddress());
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < homes.size(); i++) {
                            if (i > 0) sb.append(" | ");
                            sb.append(homes.get(i).getAddress());
                        }
                        detailHomeAddressLabel.setText(sb.toString());
                    }
                }

                // Devices
                devices.setAll(deviceList);
                if (detailDevicesCountLabel != null) {
                    detailDevicesCountLabel.setText("(" + devices.size() + ")");
                }
            }
        };

        new Thread(task, "load-user-details-task").start();
    }

    // ---------- Create user ----------

    @FXML
    private void handleCreateUser() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Create User");
        dialog.setHeaderText("Register a new user account");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone (optional)");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Temporary password");

        ComboBox<UserRole> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(UserRole.ADMIN, UserRole.USER, UserRole.GUEST);
        roleBox.setValue(UserRole.USER);

        grid.add(new Label("Full name"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Phone"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Role"), 0, 3);
        grid.add(roleBox, 1, 3);
        grid.add(new Label("Password"), 0, 4);
        grid.add(passwordField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Node createButton = dialog.getDialogPane().lookupButton(createButtonType);
        createButton.setDisable(true);

        Runnable validator = () -> {
            boolean valid = !nameField.getText().trim().isEmpty()
                    && !emailField.getText().trim().isEmpty()
                    && emailField.getText().contains("@")
                    && !passwordField.getText().trim().isEmpty();
            createButton.setDisable(!valid);
        };

        nameField.textProperty().addListener((obs, o, n) -> validator.run());
        emailField.textProperty().addListener((obs, o, n) -> validator.run());
        passwordField.textProperty().addListener((obs, o, n) -> validator.run());

        dialog.setResultConverter(buttonType -> {
            if (buttonType == createButtonType) {
                User u = new User();
                u.setName(nameField.getText().trim());
                u.setEmail(emailField.getText().trim());
                u.setLoginId(emailField.getText().trim());
                u.setPhone(phoneField.getText().trim());
                u.setRole(roleBox.getValue());
                u.setStatus(AccountStatus.ACTIVE);
                u.setCreatedAt(new Timestamp(System.currentTimeMillis()));

                String plainPassword = passwordField.getText();
                String hash = PasswordHasher.hashPassword(plainPassword);
                u.setPasswordHash(hash);
                u.setPin("0000");
                return u;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newUser -> {
            Task<User> createTask = new Task<>() {
                @Override
                protected User call() {
                    try {
                        ApplicationContext ctx = ApplicationContext.getInstance();
                        UserDAO userDAO = ctx.getUserDAO();
                        return userDAO.create(newUser);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                }
            };

            createTask.setOnSucceeded(ev -> {
                User created = createTask.getValue();
                if (created != null) {
                    users.add(created);
                    showInfo("User created", "Account for " + created.getEmail() + " created successfully.");
                } else {
                    showError("Failed to create user", "An error occurred while creating the user.");
                }
            });

            new Thread(createTask, "create-user-task").start();
        });
    }

    // ---------- Reset password ----------

    @FXML
    private void handleResetPassword() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No user selected", "Please select a user first.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset password");
        dialog.setHeaderText("Reset password for " + selected.getEmail());
        dialog.setContentText("Enter new temporary password:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty() || result.get().isBlank()) {
            return;
        }

        String newPassword = result.get();

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    String hash = PasswordHasher.hashPassword(newPassword);
                    selected.setPasswordHash(hash);
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    UserDAO userDAO = ctx.getUserDAO();
                    return userDAO.update(selected);
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                showInfo("Password reset", "Password reset successfully.");
            } else {
                showError("Failed to reset password", "Could not update the password.");
            }
        });

        new Thread(task, "reset-password-task").start();
    }

    // ---------- Delete user ----------

    @FXML
    private void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No user selected", "Please select a user first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete user");
        confirm.setHeaderText("Delete " + selected.getEmail() + "?");
        confirm.setContentText("This will permanently remove the user account.");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                Task<Boolean> task = new Task<>() {
                    @Override
                    protected Boolean call() {
                        try {
                            ApplicationContext ctx = ApplicationContext.getInstance();
                            UserDAO userDAO = ctx.getUserDAO();
                            return userDAO.delete(selected.getUserId());
                        } catch (Exception e) {
                            e.printStackTrace();
                            return false;
                        }
                    }
                };

                task.setOnSucceeded(e -> {
                    if (task.getValue()) {
                        users.remove(selected);
                        clearDetails();
                    } else {
                        showError("Failed to delete user", "Could not delete the selected user.");
                    }
                });

                new Thread(task, "delete-user-task").start();
            }
        });
    }

    // ---------- Helpers ----------

    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}

package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField usernameField;   // email

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    // Lab3: manager for attempts & blocking
    private LoginCheck loginCheck;

    private final UserService userService = new UserService();

    // ===== Lab3: limits received from Main (n and t) =====
    private int MaxAtmpt;   // n = maximal number of failed attempts
    private int BlockTime;  // t = blocking time in seconds

    // ===== Lab3: Main calls this to give n and t to the controller =====
    public void SetLimit(int MaxAtmpt, int BlockTime) {
        this.MaxAtmpt = MaxAtmpt;
        this.BlockTime = BlockTime;
        System.out.println("Login limits: n = " + MaxAtmpt + ", t = " + BlockTime + " seconds.");

        loginCheck = new LoginCheck(MaxAtmpt, BlockTime);
    }

    @FXML
    private void initialize() {
        if (messageLabel != null) {
            messageLabel.setText("");
            messageLabel.setVisible(false);
        }
    }

    // ===== Lab3: login with blocking logic =====
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // basic empty check
        if (username == null || username.isEmpty() ||
                password == null || password.isEmpty()) {
            showError("Please enter email and password.");
            return;
        }

        // 1) check if user is currently blocked
        if (loginCheck != null && loginCheck.isBlocked(username)) {
            long remaining = loginCheck.GetTime(username);
            showError("User is blocked. Try again in " + remaining + " seconds.");
            return;
        }

        // 2) user is not blocked → try to authenticate
        boolean ok = userService.authenticate(username, password);

        if (ok) {
            // success: clear GUI error and reset attempts for this user
            clearError();
            if (loginCheck != null) {
                loginCheck.resetUser(username);
            }
            openWelcomeWindow(username);
        } else {
            // failed login
            showError("Invalid email / password or user not registered.");

            if (loginCheck != null) {
                // update attempts in a separate thread
                loginCheck.FailedAtmpt(username);

                // if this failure caused a block, show block message
                if (loginCheck.isBlocked(username)) {
                    long remaining = loginCheck.GetTime(username);
                    showError("User is blocked for " + remaining + " seconds.");
                }
            }
        }
    }

    private void showError(String msg) {
        if (messageLabel != null) {
            messageLabel.setText(msg);
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setVisible(true);
        }
    }

    private void clearError() {
        if (messageLabel != null) {
            messageLabel.setText("");
            messageLabel.setVisible(false);
        }
    }

    private void openWelcomeWindow(String username) {
        Label greeting = new Label("Welcome, " + username + "!");
        greeting.setStyle("-fx-font-size: 20px;");

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e ->
                ((Stage) closeButton.getScene().getWindow()).close()
        );

        VBox root = new VBox(15, greeting, closeButton);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 20;");

        Stage stage = new Stage();
        stage.setTitle("Welcome");
        stage.setScene(new Scene(root, 320, 160));
        stage.show();
    }
}

package com.arena.ui;

import com.arena.model.User;
import com.arena.service.AuthService;

import java.io.UncheckedIOException;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Login and register screen. */
public class LoginView extends VBox {
    private final AuthService auth;
    private final Consumer<User> onLogin; // what to do after a successful login

    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label message = new Label();

    public LoginView(AuthService auth, Consumer<User> onLogin) {
        super(12); // 12 px between rows
        this.auth = auth;
        this.onLogin = onLogin;

        Label title = new Label("RPG Battle Arena");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        usernameField.setMaxWidth(240);
        passwordField.setMaxWidth(240);
        message.setWrapText(true);

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true); // Enter key logs in
        loginButton.setOnAction(e -> handleLogin());

        Button registerButton = new Button("Register");
        registerButton.setOnAction(e -> handleRegister());

        HBox buttons = new HBox(10, loginButton, registerButton);
        buttons.setAlignment(Pos.CENTER);

        setAlignment(Pos.CENTER);
        getChildren().addAll(title, usernameField, passwordField, buttons, message);\
        setScaleX(1.4);
        setScaleY(1.4);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        AuthService.Result result = auth.login(username, passwordField.getText());
        passwordField.clear();

        switch (result) {
            case SUCCESS -> onLogin.accept(auth.getUser(username));
            case LOCKED -> showError("Too many failed attempts. This account is locked.");
            default -> showError("Wrong username or password. Attempts left: "
                    + auth.getRemainingAttempts(username));
        }
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        try {
            AuthService.Result result = auth.register(username, passwordField.getText());
            switch (result) {
                case SUCCESS -> {
                    passwordField.clear();
                    show("Account created. You can log in now.", Color.GREEN);
                }
                case USERNAME_TAKEN -> showError("That username is taken.");
                case INVALID_USERNAME ->
                    showError("Username: 3-20 letters, digits or _");
                case WEAK_PASSWORD -> showError("Password needs at least 6 characters.");
                default -> showError("Could not register.");
            }
        } catch (UncheckedIOException e) {
            showError("Could not save the account.");
        }
    }

    private void showError(String text) {
        show(text, Color.RED);
    }

    private void show(String text, Color color) {
        message.setTextFill(color);
        message.setText(text);
    }
}
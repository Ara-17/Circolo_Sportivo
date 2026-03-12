package com.mycompany.sportsclub;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class SportsClubApp extends Application {

    private ClubManager manager = new ClubManager();
    private Stage window;

    // --- PALETTE COLORI MODERN ---
    private final String COL_PRIMARY = "#2563EB";   // Blu Acceso
    private final String COL_SEC = "#1E40AF";       // Blu Scuro (Hover)
    private final String COL_BG = "#F3F4F6";        // Grigio Chiaro Sfondo
    private final String COL_WHITE = "#FFFFFF";
    private final String COL_SUCCESS = "#10B981";   // Verde
    private final String COL_DANGER = "#EF4444";    // Rosso

    @Override
    public void start(Stage primaryStage) {
        this.window = primaryStage;
        window.setTitle("Sports Club Manager v2.0");
        showLoginScreen();
        window.show();
    }

    // =============================================================
    // 1. LOGIN SCREEN (RESTYLING)
    // =============================================================
    private void showLoginScreen() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + COL_BG + ";");

        // Card container
        VBox card = new VBox(15);
        card.setMaxWidth(400);
        card.setPadding(new Insets(40));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-background-insets: 0;");
        card.setEffect(new DropShadow(20, Color.rgb(0,0,0,0.1)));

        Label title = new Label("Benvenuto");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#1F2937"));

        Label subTitle = new Label("Accedi al Circolo Sportivo");
        subTitle.setTextFill(Color.web("#6B7280"));

        TextField emailInput = styledTextField("Email (es. admin@club.it)");
        PasswordField passInput = styledPasswordField("Password");

        Button btnLogin = styledButton("ACCEDI", COL_PRIMARY);
        btnLogin.setPrefWidth(320);
        btnLogin.setDefaultButton(true);

        Button btnRegister = styledButton("CREA ACCOUNT", "#6B7280");
        btnRegister.setPrefWidth(320);

        Separator sep = new Separator();

        Button btnDemo = new Button("⚡ Lancia Demo Automatica");
        btnDemo.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563EB; -fx-cursor: hand; -fx-underline: true;");

        TextArea demoOutput = new TextArea();
        demoOutput.setMaxSize(320, 100);
        demoOutput.setVisible(false);
        demoOutput.setStyle("-fx-control-inner-background: #F9FAFB; -fx-font-family: 'Consolas';");

        // Azioni
        btnLogin.setOnAction(e -> handleLogin(emailInput.getText(), passInput.getText()));
        btnRegister.setOnAction(e -> showRegistrationScreen());
        btnDemo.setOnAction(e -> {
            demoOutput.setVisible(true);
            demoOutput.setText(manager.runAutoDemo());
        });

        card.getChildren().addAll(title, subTitle, new Region(), emailInput, passInput, new Region(), btnLogin, btnRegister, sep, btnDemo, demoOutput);
        layout.getChildren().add(card);

        window.setScene(new Scene(layout, 900, 700));
    }

    private void handleLogin(String email, String pass) {
        if(email.isEmpty() || pass.isEmpty()) {
            showCustomAlert(Alert.AlertType.WARNING, "Attenzione", "Inserisci tutti i campi!");
            return;
        }
        Person user = manager.login(email, pass);
        if (user == null) {
            showCustomAlert(Alert.AlertType.ERROR, "Login Fallito", "Credenziali non valide.");
        } else if (user instanceof Admin) {
            showAdminDashboard();
        } else {
            showMemberDashboard();
        }
    }

    // =============================================================
    // 2. REGISTRATION SCREEN
    // =============================================================
    private void showRegistrationScreen() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + COL_BG + ";");

        VBox card = new VBox(15);
        card.setMaxWidth(400);
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        card.setEffect(new DropShadow(15, Color.rgb(0,0,0,0.1)));

        Label title = new Label("Nuovo Socio");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        TextField nameField = styledTextField("Nome");
        TextField surnameField = styledTextField("Cognome");
        TextField emailField = styledTextField("Email");
        PasswordField passField = styledPasswordField("Password (min 4 caratteri)");

        Button btnConfirm = styledButton("REGISTRATI", COL_SUCCESS);
        btnConfirm.setPrefWidth(320);

        Button btnBack = styledButton("TORNA AL LOGIN", "#9CA3AF");
        btnBack.setPrefWidth(320);

        btnConfirm.setOnAction(e -> {
            String result = manager.registerPerson(nameField.getText(), surnameField.getText(), emailField.getText(), passField.getText());
            if (result.equals("Successo")) {
                showSuccessDialog("Registrazione Completata", "Benvenuto nel club! Ora puoi accedere.");
                showLoginScreen();
            } else {
                showCustomAlert(Alert.AlertType.ERROR, "Errore", result);
            }
        });

        btnBack.setOnAction(e -> showLoginScreen());

        card.getChildren().addAll(title, nameField, surnameField, emailField, passField, new Region(), btnConfirm, btnBack);
        layout.getChildren().add(card);
        window.setScene(new Scene(layout, 900, 700));
    }

    // =============================================================
    // 3. MEMBER DASHBOARD
    // =============================================================
    private void showMemberDashboard() {
        BorderPane root = new BorderPane();
        Member currentUser = (Member) manager.getCurrentUser();

        // Header
        HBox header = createHeader("Area Soci", currentUser.getName());

        // Center Content
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: " + COL_BG + ";");

        Label lblTitle = new Label("Attività Disponibili");
        lblTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        ListView<Activity> listActivities = styledListView();
        listActivities.getItems().addAll(manager.getActivities());
        VBox.setVgrow(listActivities, Priority.ALWAYS);

        // Buttons Bar
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button btnSubscribe = styledButton("✔ ISCRIVITI", COL_SUCCESS);
        Button btnUnsubscribe = styledButton("✘ DISISCRIVITI", COL_DANGER);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #4B5563; -fx-font-style: italic;");

        // ================= ISCRIZIONE =================
        btnSubscribe.setOnAction(e -> {
            Activity sel = listActivities.getSelectionModel().getSelectedItem();

            if (sel == null) {
                showErrorDialog("Errore", "Seleziona un'attività dalla lista.");
                return;
            }

            String result = manager.subscribeUserToActivity(currentUser, sel);

            if (result.toLowerCase().contains("successo")) {
                showSuccessDialog("Iscrizione Confermata", "Ti sei iscritto a: " + sel.getName());
                statusLabel.setText("");
            } else {
                showErrorDialog("Operazione non riuscita", result);
            }

            listActivities.refresh();
        });

        // ================= DISISCRIZIONE =================
        btnUnsubscribe.setOnAction(e -> {
            Activity sel = listActivities.getSelectionModel().getSelectedItem();
            if (sel != null) {
                String result = manager.unsubscribeUserFromActivity(currentUser, sel);

                if (result.toLowerCase().contains("completata")) {
                    showSuccessDialog("Disiscrizione", "Hai lasciato l'attività: " + sel.getName());
                } else {
                    showCustomAlert(Alert.AlertType.ERROR, "Errore", result);
                }

                listActivities.refresh();
            }
        });

        actions.getChildren().addAll(btnSubscribe, btnUnsubscribe, statusLabel);
        content.getChildren().addAll(lblTitle, listActivities, actions);

        root.setTop(header);
        root.setCenter(content);
        window.setScene(new Scene(root, 1000, 700));
    }

    // =============================================================
    // 4. ADMIN DASHBOARD
    // =============================================================
    private void showAdminDashboard() {
        BorderPane root = new BorderPane();
        Admin currentAdmin = (Admin) manager.getCurrentUser();

        // Header Rosso per Admin
        HBox header = createHeader("Pannello Admin", currentAdmin.getEmail());
        header.setStyle("-fx-background-color: #BE123C; -fx-padding: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");

        // Split Pane
        SplitPane split = new SplitPane();
        split.setStyle("-fx-background-color: " + COL_BG + ";");

        // --- SINISTRA: GESTIONE ATTIVITÀ ---
        VBox leftPane = new VBox(15);
        leftPane.setPadding(new Insets(20));

        Label lblActs = new Label("Gestione Attività");
        lblActs.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        ListView<Activity> listActivities = styledListView();
        listActivities.getItems().addAll(manager.getActivities());
        VBox.setVgrow(listActivities, Priority.ALWAYS);

        TextField newActName = styledTextField("Nome Nuova Attività");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("GARA", "CORSO");
        typeBox.getSelectionModel().selectFirst();
        typeBox.setStyle("-fx-font-size: 14px; -fx-background-color: white; -fx-border-color: #D1D5DB; -fx-border-radius: 5;");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        Button btnAddAct = styledButton("CREA", COL_SUCCESS);
        btnAddAct.setMaxWidth(Double.MAX_VALUE);
        Button btnDelAct = styledButton("ELIMINA SELEZIONATA", COL_DANGER);
        btnDelAct.setMaxWidth(Double.MAX_VALUE);

        leftPane.getChildren().addAll(lblActs, listActivities, newActName, typeBox, btnAddAct, btnDelAct);

        // --- DESTRA: GESTIONE PARTECIPANTI ---
        VBox rightPane = new VBox(15);
        rightPane.setPadding(new Insets(20));

        Label lblPart = new Label("Partecipanti Attività");
        lblPart.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        ListView<Member> listParticipants = styledListView(); // Riutilizziamo lo stile
        listParticipants.setPlaceholder(new Label("Seleziona un'attività a sinistra"));
        VBox.setVgrow(listParticipants, Priority.ALWAYS);

        ComboBox<Person> comboAllUsers = new ComboBox<>();
        comboAllUsers.setStyle("-fx-font-size: 14px; -fx-background-color: white; -fx-border-color: #D1D5DB; -fx-border-radius: 5;");
        comboAllUsers.setMaxWidth(Double.MAX_VALUE);
        comboAllUsers.setPromptText("Seleziona utente da aggiungere...");

        Button btnAddUser = styledButton("ISCRIVI UTENTE MANUALMENTE", COL_PRIMARY);
        btnAddUser.setMaxWidth(Double.MAX_VALUE);
        Button btnRemUser = styledButton("RIMUOVI UTENTE", "#F59E0B"); // Arancione
        btnRemUser.setMaxWidth(Double.MAX_VALUE);

        // Logica interfaccia
        listActivities.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                listParticipants.getItems().setAll(newVal.getParticipants());
            } else {
                listParticipants.getItems().clear();
            }
        });

        btnAddAct.setOnAction(e -> {
            if(!newActName.getText().isEmpty()) {
                Activity newAct = typeBox.getValue().equals("GARA") ? new Race(newActName.getText()) : new Course(newActName.getText());
                manager.addActivity(newAct);
                listActivities.getItems().setAll(manager.getActivities());
                newActName.clear();
                showSuccessDialog("Creazione", "Attività creata con successo.");
            }
        });

        btnDelAct.setOnAction(e -> {
            Activity sel = listActivities.getSelectionModel().getSelectedItem();
            if(sel != null) {
                manager.removeActivity(sel);
                listActivities.getItems().setAll(manager.getActivities());
                listParticipants.getItems().clear();
            }
        });

        comboAllUsers.setOnShowing(e -> comboAllUsers.getItems().setAll(manager.getUsers()));

        btnAddUser.setOnAction(e -> {
            Activity selAct = listActivities.getSelectionModel().getSelectedItem();
            Person selPerson = comboAllUsers.getValue();

            if (selAct == null || !(selPerson instanceof Member)) {
                showErrorDialog("Errore", "Seleziona un'attività e un socio valido.");
                return;
            }

            String res = manager.subscribeUserToActivity((Member) selPerson, selAct);
            listParticipants.getItems().setAll(selAct.getParticipants());

            if (res.toLowerCase().contains("successo")) {
                showSuccessDialog("Iscrizione completata", res);
            } else {
                showErrorDialog("Operazione non riuscita", res);
            }
        });

        btnRemUser.setOnAction(e -> {
            Activity selAct = listActivities.getSelectionModel().getSelectedItem();
            Member selMem = listParticipants.getSelectionModel().getSelectedItem();
            if(selAct != null && selMem != null) {
                manager.unsubscribeUserFromActivity(selMem, selAct);
                listParticipants.getItems().setAll(selAct.getParticipants());
            }
        });

        rightPane.getChildren().addAll(lblPart, listParticipants, btnRemUser, new Separator(), new Label("Aggiungi forzatamente:"), comboAllUsers, btnAddUser);

        split.getItems().addAll(leftPane, rightPane);
        split.setDividerPositions(0.4);

        root.setTop(header);
        root.setCenter(split);
        window.setScene(new Scene(root, 1000, 700));
    }

    // =============================================================
    // HELPER GRAFICI & UI COMPONENTS
    // =============================================================

    // Alert personalizzato con SPUNTA VERDE (Richiesta utente)
    private void showSuccessDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        // Custom Graphic: Spunta Verde usando Unicode
        Label icon = new Label("✔");
        icon.setStyle("-fx-text-fill: " + COL_SUCCESS + "; -fx-font-size: 50px; -fx-font-weight: bold;");
        alert.setGraphic(icon);

        // Stile del dialog
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;");
        dialogPane.getStylesheets().add("data:text/css,.label{ -fx-font-size: 14px; }");

        alert.showAndWait();
    }

    private void showErrorDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        Label icon = new Label("✖");
        icon.setStyle("-fx-text-fill: " + COL_DANGER + "; -fx-font-size: 50px; -fx-font-weight: bold;");
        alert.setGraphic(icon);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;");
        dialogPane.getStylesheets().add("data:text/css,.label{ -fx-font-size: 14px; }");

        alert.showAndWait();
    }

    private void showCustomAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Metodo per creare header coerenti
    private HBox createHeader(String titleText, String userName) {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: " + COL_PRIMARY + "; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");

        Label appName = new Label("SPORTS CLUB");
        appName.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-weight: bold; -fx-font-size: 12px;");

        VBox titleBox = new VBox(0, appName, new Label(titleText));
        ((Label)titleBox.getChildren().get(1)).setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 20px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLbl = new Label("Utente: " + userName);
        userLbl.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Button btnLogout = new Button("Esci");
        btnLogout.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;");
        btnLogout.setOnAction(e -> { manager.logout(); showLoginScreen(); });

        header.getChildren().addAll(titleBox, spacer, userLbl, btnLogout);
        return header;
    }

    // Stili CSS comuni
    private TextField styledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-padding: 10; -fx-background-radius: 5; -fx-border-color: #D1D5DB; -fx-border-radius: 5; -fx-background-color: white;");
        return tf;
    }

    private PasswordField styledPasswordField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle("-fx-padding: 10; -fx-background-radius: 5; -fx-border-color: #D1D5DB; -fx-border-radius: 5; -fx-background-color: white;");
        return pf;
    }

    private Button styledButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        // Hover effect semplice
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + colorHex + ", -10%); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        return btn;
    }

    private <T> ListView<T> styledListView() {
        ListView<T> lv = new ListView<>();
        lv.setStyle("-fx-background-insets: 0; -fx-padding: 5; -fx-background-color: white; -fx-border-color: #E5E7EB; -fx-border-radius: 5;");
        return lv;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
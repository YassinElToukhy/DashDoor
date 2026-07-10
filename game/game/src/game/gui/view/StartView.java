package game.gui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import game.engine.Role;
import game.gui.controller.GameController;

public class StartView {

    private final Stage stage;
    private Role selectedRole = null;

    public StartView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("DoorDasH: Scare vs Laugh Touchdown");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1a0a2e, #16213e, #0f3460);");

        // Title
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(40, 20, 20, 20));

        Label title = new Label("DoorDasH");
        title.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 52));
        title.setTextFill(Color.web("#FFD700"));
        title.setEffect(new DropShadow(20, Color.web("#FF6B00")));

        Label subtitle = new Label("Scare vs Laugh Touchdown");
        subtitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        subtitle.setTextFill(Color.web("#E0E0E0"));

        Label tagline = new Label("Choose your side. Reach the finish. Win the energy war.");
        tagline.setFont(Font.font("Arial", FontStyle.ITALIC, 14));
        tagline.setTextFill(Color.web("#A0A0A0"));

        titleBox.getChildren().addAll(title, subtitle, tagline);

        // Center content
        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(20, 60, 20, 60));

        // Role selection
        Label chooseLabel = new Label("Choose Your Side");
        chooseLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        chooseLabel.setTextFill(Color.WHITE);

        HBox roleBox = new HBox(40);
        roleBox.setAlignment(Pos.CENTER);

        VBox scarerCard = createRoleCard("SCARER", "👻",
                "Scare monsters gain energy from SCARER doors.\nPowerups: Freeze opponents & Chain Attacks.",
                "#8B0000", "#FF4444", Role.SCARER, roleBox);

        VBox laugherCard = createRoleCard("LAUGHER", "😂",
                "Laugh monsters gain energy from LAUGHER doors.\nPowerups: Speed Rush & Focus Mode.",
                "#003B6F", "#4488FF", Role.LAUGHER, roleBox);

        roleBox.getChildren().addAll(scarerCard, laugherCard);

        // Instructions accordion
        TitledPane instructions = createInstructions();
        instructions.setMaxWidth(700);
        instructions.setStyle("-fx-background-color: rgba(255,255,255,0.05);");

        // Start button
        Button startBtn = new Button("▶  START GAME");
        startBtn.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        startBtn.setPrefWidth(200);
        startBtn.setPrefHeight(50);
        startBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #FFD700, #FF8C00);" +
            "-fx-text-fill: #1a0a2e;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );
        startBtn.setDisable(true);

        startBtn.setOnAction(e -> {
            if (selectedRole != null) {
                try {
                    GameController controller = new GameController(selectedRole);
                    GameView gameView = new GameView(stage, controller);
                    gameView.show();
                } catch (Exception ex) {
                    showError("Failed to start game: " + ex.getMessage());
                }
            }
        });

        // Store reference to start button for role card activation
        startBtn.setUserData("startBtn");

        centerBox.getChildren().addAll(chooseLabel, roleBox, instructions, startBtn);

        // Listen to role selection via tag on roleBox
        roleBox.setUserData(startBtn);

        root.setTop(titleBox);
        root.setCenter(centerBox);

        // Footer
        Label footer = new Label("German University in Cairo  ·  CSEN 401  ·  Spring 2024");
        footer.setFont(Font.font("Arial", 11));
        footer.setTextFill(Color.web("#606060"));
        BorderPane.setAlignment(footer, Pos.CENTER);
        BorderPane.setMargin(footer, new Insets(10));
        root.setBottom(footer);

        Scene scene = new Scene(root, 900, 720);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private VBox createRoleCard(String roleName, String emoji, String desc,
                                 String darkColor, String lightColor, Role role,
                                 HBox roleBox) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(250);
        card.setPrefHeight(200);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom, " + darkColor + ", rgba(0,0,0,0.6));" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + lightColor + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 15;" +
            "-fx-cursor: hand;"
        );

        Label emojiLabel = new Label(emoji);
        emojiLabel.setFont(Font.font(40));

        Label nameLabel = new Label(roleName);
        nameLabel.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 20));
        nameLabel.setTextFill(Color.web(lightColor));

        Label descLabel = new Label(desc);
        descLabel.setFont(Font.font("Arial", 12));
        descLabel.setTextFill(Color.LIGHTGRAY);
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(emojiLabel, nameLabel, descLabel);

        card.setOnMouseClicked(e -> {
            // Deselect all cards
            for (javafx.scene.Node node : roleBox.getChildren()) {
                node.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " + 
                    (node == card ? darkColor : "#1a1a2e") + 
                    ", rgba(0,0,0,0.6));" +
                    "-fx-background-radius: 15;" +
                    "-fx-border-color: " + (node == card ? lightColor : "#555555") + ";" +
                    "-fx-border-width: " + (node == card ? "3" : "1") + ";" +
                    "-fx-border-radius: 15;" +
                    "-fx-cursor: hand;"
                );
            }
            // Select this card
            card.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + darkColor + ", rgba(0,0,0,0.6));" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: #FFD700;" +
                "-fx-border-width: 3;" +
                "-fx-border-radius: 15;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, " + lightColor + ", 15, 0.5, 0, 0);"
            );

            selectedRole = role;

            // Enable start button
            if (roleBox.getUserData() instanceof Button) {
                ((Button) roleBox.getUserData()).setDisable(false);
            }
        });

        return card;
    }

    private TitledPane createInstructions() {
        TitledPane pane = new TitledPane();
        pane.setText("📖  Game Instructions");
        pane.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        pane.setExpanded(false);

        TextArea text = new TextArea(
            "🎯 OBJECTIVE\n" +
            "Reach cell 99 (the final door) with at least 1000 energy to WIN!\n\n" +
            "🎲 HOW TO PLAY\n" +
            "• Each turn: optionally use your powerup, then roll the dice to move.\n" +
            "• Monsters start at cell 0 and move forward across 100 cells.\n\n" +
            "🏠 CELL TYPES\n" +
            "• SCARER Doors (odd cells): Give energy to SCARER monsters, take from LAUGHER.\n" +
            "• LAUGHER Doors (odd cells): Give energy to LAUGHER monsters, take from SCARER.\n" +
            "• Card Cells: Draw a random card with special effects.\n" +
            "• Monster Cells: Interact with stationed monsters (ally = powerup, enemy = energy swap).\n" +
            "• Conveyor Belts: Teleport you forward.\n" +
            "• Contamination Socks: Send you backward AND drain 100 energy!\n\n" +
            "⚡ MONSTER TYPES\n" +
            "• Dasher: Moves x2 speed. Powerup: Momentum Rush (x3 for 3 turns).\n" +
            "• Dynamo: Gains double energy. Powerup: Freeze the opponent for 1 turn.\n" +
            "• MultiTasker: Gains +200 bonus energy each gain. Powerup: Focus Mode (normal speed for 2 turns).\n" +
            "• Schemer: Gains +10 bonus energy per gain. Powerup: Chain Attack (steal 10 from all enemies).\n\n" +
            "🃏 CARD EFFECTS\n" +
            "• Position Swap: Switch places with opponent (if you're behind).\n" +
            "• Shield: Block the next negative effect on you.\n" +
            "• Energy Steal: Steal energy from your opponent.\n" +
            "• Start Over: Send a monster back to cell 0.\n" +
            "• Confusion: Swap roles for both monsters for 2-3 turns.\n\n" +
            "💡 POWERUP COST: 500 energy. Use wisely!"
        );
        text.setEditable(false);
        text.setWrapText(true);
        text.setPrefHeight(200);
        text.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #CCCCCC;" +
            "-fx-font-size: 13px;"
        );

        pane.setContent(text);
        pane.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        return pane;
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setTitle("Error");
        alert.showAndWait();
    }
}

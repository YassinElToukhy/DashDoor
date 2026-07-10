package game.gui.view;

import game.engine.Constants;
import game.engine.Role;
import game.engine.monsters.Monster;
import game.gui.controller.GameController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WinView {

    private final Stage   stage;
    private final Monster winner;
    private final Monster player;
    private final Monster opponent;

    public WinView(Stage stage, Monster winner, Monster player, Monster opponent) {
        this.stage    = stage;
        this.winner   = winner;
        this.player   = player;
        this.opponent = opponent;
    }

    public void show() {
        boolean playerWon = winner == player;
        String accent = playerWon ? "#FFD700" : "#FF4466";
        String bg     = playerWon ? "#0a1a00" : "#1a0005";

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, " + bg + ", #0d0d1f);");

        VBox content = new VBox(22);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(50));

        // Big outcome text
        String headline = playerWon ? "🏆  YOU WIN!" : "💀  GAME OVER";
        Label headlineLabel = new Label(headline);
        headlineLabel.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 54));
        headlineLabel.setTextFill(Color.web(accent));
        headlineLabel.setEffect(new DropShadow(30, Color.web(accent)));

        // Pulse animation
        ScaleTransition pulse = new ScaleTransition(Duration.millis(800), headlineLabel);
        pulse.setFromX(0.95); pulse.setToX(1.05);
        pulse.setFromY(0.95); pulse.setToY(1.05);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        // Winner announcement
        String winnerRole = winner.getRole().name();
        Label winnerLabel = new Label("Winner: " + winner.getName() + "  |  Role: " + winnerRole);
        winnerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        winnerLabel.setTextFill(Color.WHITE);

        String typeStr = GameController.monsterTypeName(winner);
        Label typeLabel = new Label("Type: " + typeStr);
        typeLabel.setFont(Font.font("Arial", FontStyle.ITALIC, 16));
        typeLabel.setTextFill(Color.LIGHTGRAY);

        // Separator
        Separator sep = new Separator();
        sep.setMaxWidth(500);

        // Final energies card
        HBox energyBox = new HBox(40);
        energyBox.setAlignment(Pos.CENTER);

        energyBox.getChildren().addAll(
            buildFinalEnergyCard(player,   player   == winner, "#00FF88"),
            buildFinalEnergyCard(opponent, opponent == winner, "#FF4466")
        );

        // Return button
        Button returnBtn = new Button("↩  Return to Start");
        returnBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        returnBtn.setPrefWidth(220);
        returnBtn.setPrefHeight(48);
        returnBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #FFD700, #FF8C00);" +
            "-fx-text-fill: #1a0a2e;" +
            "-fx-background-radius: 24;" +
            "-fx-cursor: hand;"
        );
        returnBtn.setOnAction(e -> {
            StartView start = new StartView(stage);
            start.show();
        });

        content.getChildren().addAll(
            headlineLabel, winnerLabel, typeLabel, sep,
            energyBox, returnBtn
        );

        root.getChildren().add(content);
        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
    }

    private VBox buildFinalEnergyCard(Monster m, boolean isWinner, String accent) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 30, 20, 30));
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.06);" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: " + (isWinner ? "#FFD700" : "#555555") + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 14;"
        );

        Label nameLbl = new Label((isWinner ? "🏆 " : "") + m.getName());
        nameLbl.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 15));
        nameLbl.setTextFill(Color.web(isWinner ? "#FFD700" : "#CCCCCC"));

        Label roleLbl = new Label(m.getOriginalRole().name() + "  •  " + GameController.monsterTypeName(m));
        roleLbl.setFont(Font.font("Arial", 12));
        roleLbl.setTextFill(Color.GRAY);

        Label energyLbl = new Label("⚡ Final Energy: " + m.getEnergy());
        energyLbl.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        energyLbl.setTextFill(Color.web(accent));

        Label posLbl = new Label("📍 Final Cell: " + m.getPosition());
        posLbl.setFont(Font.font("Arial", 12));
        posLbl.setTextFill(Color.LIGHTGRAY);

        card.getChildren().addAll(nameLbl, roleLbl, energyLbl, posLbl);
        return card;
    }
}

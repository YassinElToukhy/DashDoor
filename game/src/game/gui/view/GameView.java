package game.gui.view;

import game.engine.*;
import game.engine.cells.*;
import game.engine.cells.Cell;
import game.engine.monsters.*;
import game.gui.controller.GameController;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameView {

    private static final int CELL_SIZE    = 54;
    private static final int BOARD_COLS   = 10;
    private static final int BOARD_ROWS   = 10;

    private final Stage stage;
    private final GameController ctrl;

    private StackPane[][] cellNodes;
    private Label turnLabel;
    private Label currentPlayerLabel;
    private Label diceResultLabel;
    private Label messageLabel;
    private Label errorLabel;
    private VBox  playerPanel;
    private VBox  opponentPanel;
    private Button rollBtn;
    private Button powerupBtn;
    private int    turnCounter = 1;

    private static final int[] CARD_INDICES = Constants.CARD_CELL_INDICES;

    public GameView(Stage stage, GameController ctrl) {
        this.stage = stage;
        this.ctrl  = ctrl;
    }

    public void show() {
        stage.setTitle("DoorDasH – In Game");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d0d1f;");

        root.setTop(buildTopBar());

        VBox boardWrapper = new VBox(0);
        boardWrapper.setAlignment(Pos.CENTER);
        boardWrapper.setPadding(new Insets(10, 10, 5, 10));
        boardWrapper.getChildren().add(buildBoard());
        root.setCenter(boardWrapper);

        root.setLeft(buildMonsterPanel(ctrl.getPlayer(), true));

        root.setRight(buildMonsterPanel(ctrl.getOpponent(), false));

        root.setBottom(buildActionBar());

        Scene scene = new Scene(root, 1200, 760);
        stage.setScene(scene);
        stage.setResizable(false);

        refreshBoard();
        refreshMonsterPanels();
        updateTurnIndicator();
        setControlsEnabled(true);
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(30);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(8, 20, 8, 20));
        bar.setStyle("-fx-background-color: #1a0a2e;");

        turnLabel = new Label("Turn 1");
        turnLabel.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 16));
        turnLabel.setTextFill(Color.web("#FFD700"));

        currentPlayerLabel = new Label();
        currentPlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        currentPlayerLabel.setTextFill(Color.WHITE);

        diceResultLabel = new Label("🎲  –");
        diceResultLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        diceResultLabel.setTextFill(Color.web("#88FFAA"));

        Separator sep1 = new Separator(Orientation.VERTICAL);
        Separator sep2 = new Separator(Orientation.VERTICAL);

        Region spacer1 = new Region(); HBox.setHgrow(spacer1, Priority.ALWAYS);
        Region spacer2 = new Region(); HBox.setHgrow(spacer2, Priority.ALWAYS);

        bar.getChildren().addAll(turnLabel, sep1, currentPlayerLabel, spacer1,
                                 diceResultLabel, spacer2, sep2);
        return bar;
    }

    private GridPane buildBoard() {
        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setPadding(new Insets(4));
        grid.setStyle("-fx-background-color: #111130; -fx-background-radius: 8;");

        cellNodes = new StackPane[BOARD_ROWS][BOARD_COLS];

        for (int r = 0; r < BOARD_ROWS; r++) {
            for (int c = 0; c < BOARD_COLS; c++) {
                int cellIndex = rowColToIndex(r, c);
                StackPane cell = buildCell(cellIndex);
                cellNodes[r][c] = cell;

                grid.add(cell, c, BOARD_ROWS - 1 - r);
            }
        }
        return grid;
    }

    
    private int rowColToIndex(int row, int col) {
        int c = (row % 2 == 1) ? (BOARD_COLS - 1 - col) : col;
        return row * BOARD_COLS + c;
    }

    private StackPane buildCell(int index) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_SIZE, CELL_SIZE);
        cell.setMinSize(CELL_SIZE, CELL_SIZE);
        cell.setMaxSize(CELL_SIZE, CELL_SIZE);

        Label idxLbl = new Label(String.valueOf(index));
        idxLbl.setFont(Font.font("Arial", 8));
        idxLbl.setTextFill(Color.web("#888888"));
        StackPane.setAlignment(idxLbl, Pos.BOTTOM_LEFT);
        StackPane.setMargin(idxLbl, new Insets(0, 0, 1, 2));

        cell.getChildren().add(idxLbl);
        return cell;
    }

    private void refreshBoard() {
        Board board = ctrl.getBoard();
        Cell[][] cells = board.getBoardCells();
        Monster player   = ctrl.getPlayer();
        Monster opponent = ctrl.getOpponent();

        for (int r = 0; r < BOARD_ROWS; r++) {
            for (int c = 0; c < BOARD_COLS; c++) {
                StackPane pane = cellNodes[r][c];
                int index = rowColToIndex(r, c);
                Cell cell = cells[r][c];
                if (cell == null) continue;

                pane.getChildren().clear();

                pane.setStyle(
                    "-fx-background-color: " + cellBackground(cell, index) + ";" +
                    "-fx-border-color: " + cellBorder(cell) + ";" +
                    "-fx-border-width: 1.5;" +
                    "-fx-background-radius: 4;" +
                    "-fx-border-radius: 4;"
                );

                Label idxLbl = new Label(String.valueOf(index));
                idxLbl.setFont(Font.font("Arial", 8));
                idxLbl.setTextFill(Color.web("#888888"));
                StackPane.setAlignment(idxLbl, Pos.BOTTOM_LEFT);
                StackPane.setMargin(idxLbl, new Insets(0, 0, 1, 2));

                Label iconLbl = cellIcon(cell, player, opponent, index);
                iconLbl.setFont(Font.font("Arial", 11));
                iconLbl.setWrapText(true);
                iconLbl.setTextAlignment(TextAlignment.CENTER);
                iconLbl.setMaxWidth(CELL_SIZE - 4);
                StackPane.setAlignment(iconLbl, Pos.CENTER);

                pane.getChildren().addAll(iconLbl, idxLbl);

                if (player.getPosition() == index) {
                    pane.getChildren().add(makeMonsterToken(player, true));
                }
                if (opponent.getPosition() == index) {
                    pane.getChildren().add(makeMonsterToken(opponent, false));
                }
            }
        }
    }

    private String cellBackground(Cell cell, int idx) {
        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            if (d.isActivated()) return "linear-gradient(#3a3a3a, #222222)";
            return d.getRole() == Role.SCARER
                    ? "linear-gradient(#5a0000, #330000)"
                    : "linear-gradient(#00205a, #001840)";
        }
        if (cell instanceof CardCell)          return "linear-gradient(#4a3800, #2a2000)";
        if (cell instanceof MonsterCell)       return "linear-gradient(#2a004a, #1a0030)";
        if (cell instanceof ContaminationSock) return "linear-gradient(#004000, #002500)";
        if (cell instanceof ConveyorBelt)      return "linear-gradient(#3a3000, #252000)";

        return (idx % 2 == 0) ? "#181828" : "#1e1e30";
    }

    private String cellBorder(Cell cell) {
        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            if (d.isActivated()) return "#555555";
            return d.getRole() == Role.SCARER ? "#FF4444" : "#4488FF";
        }
        if (cell instanceof CardCell)          return "#FFD700";
        if (cell instanceof MonsterCell)       return "#AA44FF";
        if (cell instanceof ContaminationSock) return "#44FF44";
        if (cell instanceof ConveyorBelt)      return "#FFAA00";
        return "#2a2a45";
    }

    private Label cellIcon(Cell cell, Monster player, Monster opponent, int idx) {
        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            String role  = d.getRole() == Role.SCARER ? "👻" : "😂";
            String state = d.isActivated() ? "✓" : String.valueOf(d.getEnergy());
            Label l = new Label(role + "\n" + state);
            l.setTextFill(d.isActivated() ? Color.GRAY
                    : (d.getRole() == Role.SCARER ? Color.web("#FF7777") : Color.web("#7799FF")));
            l.setTextAlignment(TextAlignment.CENTER);
            l.setFont(Font.font("Arial", 10));
            return l;
        }
        if (cell instanceof CardCell)          return styledLabel("🃏", "#FFD700");
        if (cell instanceof ContaminationSock) { ContaminationSock s = (ContaminationSock)cell; return styledLabel("🧦\n"+s.getEffect(), "#66FF66"); }
        if (cell instanceof ConveyorBelt)      { ConveyorBelt cb = (ConveyorBelt)cell; return styledLabel("➡\n"+cb.getEffect(), "#FFCC44"); }
        if (cell instanceof MonsterCell) {
            MonsterCell mc = (MonsterCell) cell;
            Monster m = mc.getCellMonster();
            String icon = m.getRole() == Role.SCARER ? "👹" : "🤡";
            Label l = new Label(icon + "\n" + abbreviate(m.getName(), 5));
            l.setTextFill(Color.web("#CC88FF"));
            l.setFont(Font.font("Arial", 9));
            l.setTextAlignment(TextAlignment.CENTER);
            return l;
        }
        if (idx == 0)  return styledLabel("START", "#AAFFAA");
        if (idx == 99) return styledLabel("🏁", "#FFD700");
        return styledLabel("", "#888888");
    }

    private Label styledLabel(String text, String color) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Arial", 11));
        l.setTextAlignment(TextAlignment.CENTER);
        return l;
    }

    private StackPane makeMonsterToken(Monster m, boolean isPlayer) {
        Circle circle = new Circle(10);
        circle.setFill(isPlayer ? Color.web("#00FF88") : Color.web("#FF4466"));
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(1.5);
        circle.setEffect(new DropShadow(6, isPlayer ? Color.LIME : Color.RED));

        Label initial = new Label(m.getName().substring(0, 1).toUpperCase());
        initial.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 9));
        initial.setTextFill(Color.web("#0d0d1f"));

        StackPane token = new StackPane(circle, initial);
        StackPane.setAlignment(token, isPlayer ? Pos.TOP_LEFT : Pos.TOP_RIGHT);
        StackPane.setMargin(token, new Insets(2));
        return token;
    }

    private VBox buildMonsterPanel(Monster m, boolean isPlayer) {
        VBox panel = new VBox(8);
        panel.setPrefWidth(180);
        panel.setPadding(new Insets(14, 10, 14, 10));
        panel.setAlignment(Pos.TOP_CENTER);
        String accent = isPlayer ? "#00FF88" : "#FF4466";
        panel.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #120a20, #0d0d1f);" +
            "-fx-border-color: " + accent + ";" +
            "-fx-border-width: 2 0 0 0;"
        );

        Label roleLabel = new Label(isPlayer ? "▶ YOUR MONSTER" : "⚔ OPPONENT");
        roleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        roleLabel.setTextFill(Color.web(accent));

        if (isPlayer) playerPanel  = panel;
        else          opponentPanel = panel;

        panel.getChildren().add(roleLabel);
        fillMonsterPanel(panel, m, isPlayer, accent);
        return panel;
    }

    private void fillMonsterPanel(VBox panel, Monster m, boolean isPlayer, String accent) {

        Label name = new Label(m.getName());
        name.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 13));
        name.setTextFill(Color.WHITE);
        name.setWrapText(true);

        Label type = new Label("Type: " + GameController.monsterTypeName(m));
        type.setFont(Font.font("Arial", 11));
        type.setTextFill(Color.LIGHTGRAY);

        boolean confused = m.isConfused();
        String origRole = m.getOriginalRole().name();
        String curRole  = m.getRole().name();
        Label roleRow = new Label("Role: " + origRole + (confused ? " → " + curRole + " 🌀" : ""));
        roleRow.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        roleRow.setTextFill(confused ? Color.web("#FF88FF") : Color.web(accent));
        roleRow.setWrapText(true);

        int energy = m.getEnergy();
        int maxEnergy = 2000;
        double pct = Math.min(1.0, energy / (double) maxEnergy);
        ProgressBar energyBar = new ProgressBar(pct);
        energyBar.setPrefWidth(160);
        energyBar.setPrefHeight(16);
        energyBar.setStyle(pct > 0.5 ? "-fx-accent: #00CC66;" :
                           pct > 0.25 ? "-fx-accent: #FFAA00;" :
                                        "-fx-accent: #FF3333;");

        Label energyLabel = new Label("⚡ " + energy + " / " + Constants.WINNING_ENERGY + " (goal)");
        energyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        energyLabel.setTextFill(Color.web("#FFD700"));

        Label posLabel = new Label("📍 Cell: " + m.getPosition());
        posLabel.setFont(Font.font("Arial", 11));
        posLabel.setTextFill(Color.LIGHTGRAY);

        String status = GameController.statusEffects(m);
        Label statusLabel = new Label(status.isEmpty() ? "No effects" : status);
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        statusLabel.setTextFill(status.isEmpty() ? Color.GRAY : Color.web("#FFCC44"));
        statusLabel.setWrapText(true);

        Label pwHint = new Label("🔮 " + GameController.monsterTypeDesc(m));
        pwHint.setFont(Font.font("Arial" , 9));
        pwHint.setTextFill(Color.web("#9988CC"));
        pwHint.setWrapText(true);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #333355;");

        panel.getChildren().addAll(name, type, roleRow, sep,
                                   energyLabel, energyBar, posLabel, statusLabel, pwHint);
    }

    private void refreshMonsterPanels() {
        String playerAccent   = "#00FF88";
        String opponentAccent = "#FF4466";

        playerPanel.getChildren().clear();
        Label pl = new Label("▶ YOUR MONSTER");
        pl.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        pl.setTextFill(Color.web(playerAccent));
        playerPanel.getChildren().add(pl);
        fillMonsterPanel(playerPanel, ctrl.getPlayer(), true, playerAccent);

        opponentPanel.getChildren().clear();
        Label ol = new Label("⚔ OPPONENT");
        ol.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        ol.setTextFill(Color.web(opponentAccent));
        opponentPanel.getChildren().add(ol);
        fillMonsterPanel(opponentPanel, ctrl.getOpponent(), false, opponentAccent);
    }

    private VBox buildActionBar() {
        VBox bar = new VBox(6);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(8, 20, 10, 20));
        bar.setStyle("-fx-background-color: #130e22; -fx-border-color: #2a1a5a; -fx-border-width: 1 0 0 0;");

        messageLabel = new Label("");
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        messageLabel.setTextFill(Color.web("#88FFBB"));
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(860);

        errorLabel = new Label("");
        errorLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        errorLabel.setTextFill(Color.web("#FF6655"));
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(860);

        HBox btnRow = new HBox(20);
        btnRow.setAlignment(Pos.CENTER);

        powerupBtn = new Button("🔮  Use Powerup  (–500 ⚡)");
        powerupBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        powerupBtn.setPrefHeight(40);
        powerupBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #6a00aa, #3a0066);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        );
        powerupBtn.setOnAction(e -> handlePowerup());

        rollBtn = new Button("🎲  Roll Dice");
        rollBtn.setFont(Font.font("Arial Black", FontWeight.EXTRA_BOLD, 15));
        rollBtn.setPrefWidth(160);
        rollBtn.setPrefHeight(44);
        rollBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #FFD700, #FF8C00);" +
            "-fx-text-fill: #1a0a2e;" +
            "-fx-background-radius: 22;" +
            "-fx-cursor: hand;"
        );
        rollBtn.setOnAction(e -> handleRoll());

        HBox legend = buildLegend();

        btnRow.getChildren().addAll(powerupBtn, rollBtn);
        bar.getChildren().addAll(messageLabel, errorLabel, btnRow, legend);
        return bar;
    }

    private HBox buildLegend() {
        HBox legend = new HBox(16);
        legend.setAlignment(Pos.CENTER);
        legend.getChildren().addAll(
            legendItem("👻 SCARER Door", "#FF7777"),
            legendItem("😂 LAUGHER Door", "#7799FF"),
            legendItem("🃏 Card Cell", "#FFD700"),
            legendItem("👹/🤡 Monster Cell", "#CC88FF"),
            legendItem("➡ Conveyor Belt", "#FFCC44"),
            legendItem("🧦 Contam. Sock", "#66FF66"),
            legendItem("🟢 You  🔴 Opponent", "#CCCCCC")
        );
        return legend;
    }

    private Label legendItem(String text, String color) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", 10));
        l.setTextFill(Color.web(color));
        return l;
    }

    private void handlePowerup() {
        clearMessages();

        if (ctrl.getCurrent() != ctrl.getPlayer()) {
            showError("It's not your turn!");
            return;
        }
        boolean ok = ctrl.usePowerup();
        if (ok) {
            messageLabel.setText("✅ " + ctrl.getLastMessage());
            refreshMonsterPanels();

            powerupBtn.setDisable(true);
        } else {
            showError(ctrl.getLastError());
        }
    }

    private void handleRoll() {
        clearMessages();

        if (ctrl.getCurrent() != ctrl.getPlayer()) {
            showError("It's not your turn yet!");
            return;
        }

        setControlsEnabled(false);
        updateTurnIndicator();

        animateDiceRoll(true, () -> {
            playOneTurn(true);

            if (handleWinCheck()) return;

            if (ctrl.getCurrent() == ctrl.getOpponent()) {
                // Give the player a beat to read their own result before the opponent goes
                PauseTransition beforeOpponent = new PauseTransition(Duration.millis(900));
                beforeOpponent.setOnFinished(ev -> startOpponentTurn());
                beforeOpponent.play();
            } else {
                finishTurnCycle();
            }
        });
    }

    /** Kicks off the opponent's turn: shows "Opponent's turn" first, then rolls & moves. */
    private void startOpponentTurn() {
        updateTurnIndicator();
        messageLabel.setText("🤖 " + ctrl.getOpponent().getName() + " is rolling the dice…");
        errorLabel.setText("");

        animateDiceRoll(false, () -> {
            playOneTurn(false);

            if (handleWinCheck()) return;

            // Pause so the player can actually see what the opponent did
            PauseTransition afterOpponent = new PauseTransition(Duration.millis(1300));
            afterOpponent.setOnFinished(ev -> finishTurnCycle());
            afterOpponent.play();
        });
    }

    /** Quickly cycles the dice label through random values, like a rolling die, then calls onDone. */
    private void animateDiceRoll(boolean isPlayer, Runnable onDone) {
        diceResultLabel.setTextFill(isPlayer ? Color.web("#88FFAA") : Color.web("#FF8888"));

        Timeline spin = new Timeline();
        int frames = 8;
        java.util.Random rnd = new java.util.Random();
        for (int i = 0; i < frames; i++) {
            KeyFrame kf = new KeyFrame(Duration.millis(60 * (i + 1)),
                    e -> diceResultLabel.setText("🎲  " + (rnd.nextInt(6) + 1)));
            spin.getKeyFrames().add(kf);
        }
        spin.setOnFinished(e -> onDone.run());
        spin.play();
    }

    private void playOneTurn(boolean isPlayer) {
        Monster before = ctrl.getCurrent();
        ctrl.playTurn();
        int roll = ctrl.getLastDiceRoll();

        String who = isPlayer ? "You" : before.getName();

        if (ctrl.wasTurnSkipped()) {
            messageLabel.setText("❄ " + who + " is FROZEN! Turn skipped.");
            animateFrozen();
        } else {
            diceResultLabel.setText("🎲  " + roll);
            String msg = ctrl.getLastMessage();
            messageLabel.setText((isPlayer ? "▶ " : "🤖 ") + (msg.isEmpty() ? who + " moved." : msg));
        }

        refreshBoard();

        if (ctrl.wasLandedOnOpponent()) {
            animateBump(isPlayer);
        }

        if (!ctrl.getLastError().isEmpty()) {
            showError(ctrl.getLastError());
        }
    }

    /** Flashes the board briefly to call out a landing-on-opponent "bump". */
    private void animateBump(boolean attackerIsPlayer) {
        String flashColor = attackerIsPlayer ? "#00FF88" : "#FF4466";
        String prevStyle = messageLabel.getStyle();
        messageLabel.setStyle("-fx-text-fill: " + flashColor + ";");

        ScaleTransition pulse = new ScaleTransition(Duration.millis(150), messageLabel);
        pulse.setFromX(1.0); pulse.setFromY(1.0);
        pulse.setToX(1.15);  pulse.setToY(1.15);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
        pulse.setOnFinished(e -> messageLabel.setStyle(prevStyle));
        pulse.play();
    }

    private boolean handleWinCheck() {
        Monster winner = ctrl.getWinner();
        if (winner != null) {
            WinView winView = new WinView(stage, winner, ctrl.getPlayer(), ctrl.getOpponent());
            winView.show();
            return true;
        }
        return false;
    }

    /** Called once a full turn cycle (player, and opponent if applicable) has finished. */
    private void finishTurnCycle() {
        turnCounter++;
        turnLabel.setText("Turn " + turnCounter);
        updateTurnIndicator();
        refreshMonsterPanels();
        setControlsEnabled(ctrl.getCurrent() == ctrl.getPlayer());
    }

    /** Enables/disables the action buttons, e.g. while an animation or the opponent's turn is playing. */
    private void setControlsEnabled(boolean enabled) {
        boolean isPlayerTurn = ctrl.getCurrent() == ctrl.getPlayer();
        rollBtn.setDisable(!(enabled && isPlayerTurn));
        powerupBtn.setDisable(!(enabled && isPlayerTurn));
    }

    private void updateTurnIndicator() {
        Monster cur = ctrl.getCurrent();
        boolean isPlayer = cur == ctrl.getPlayer();
        currentPlayerLabel.setText(isPlayer
                ? "🟢  YOUR TURN  (" + cur.getName() + ")"
                : "🔴  OPPONENT'S TURN  (" + cur.getName() + ")");
        currentPlayerLabel.setTextFill(isPlayer ? Color.web("#00FF88") : Color.web("#FF6677"));
    }

    private void clearMessages() {
        messageLabel.setText("");
        errorLabel.setText("");
    }

    private void showError(String msg) {
        errorLabel.setText("⚠ " + msg);

        TranslateTransition shake = new TranslateTransition(Duration.millis(60), errorLabel);
        shake.setFromX(-5); shake.setToX(5); shake.setCycleCount(4); shake.setAutoReverse(true);
        shake.play();
    }

    private void animateFrozen() {
        FadeTransition ft = new FadeTransition(Duration.millis(300), messageLabel);
        ft.setFromValue(0); ft.setToValue(1); ft.setCycleCount(4); ft.setAutoReverse(true);
        ft.play();
    }

    private String abbreviate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }
}

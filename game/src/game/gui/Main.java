package game.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import game.gui.view.StartView;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        StartView startView = new StartView(primaryStage);
        startView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package main;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.GameWindow;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        GameWindow gameWindow = new GameWindow();
        gameWindow.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
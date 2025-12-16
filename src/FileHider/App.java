package FileHider;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Title
        primaryStage.setTitle("File Hider - Main App");

        // Buttons
        Button hideFileBtn = new Button("Open File Hider");
        Button exitBtn = new Button("Exit");

        // Open FileHideUI window
        hideFileBtn.setOnAction(e -> {
            FileHideUI.showStage();
        });

        // Exit app
        exitBtn.setOnAction(e -> {
            primaryStage.close();
        });

        // Layout
        VBox layout = new VBox(15, hideFileBtn, exitBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #101820, #1e2a38); -fx-font-size: 14px; -fx-text-fill: white;");

        // Scene setup
        Scene scene = new Scene(layout, 400, 250);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Optional main for direct run (if needed)
    public static void main(String[] args) {
        launch(args);
    }
}
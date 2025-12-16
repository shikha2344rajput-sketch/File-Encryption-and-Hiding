package FileHider;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class HomePage extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Unlock Page button
        Button unlockBtn = new Button("Go to Unlock Page");
        unlockBtn.setOnAction(e -> FileHideUI.showStage());

        VBox layout = new VBox(10, unlockBtn);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene scene = new Scene(layout, 300, 200);
        primaryStage.setTitle("Home Page");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // 👇 main method for launching JavaFX
    public static void main(String[] args) {
        Application.launch(args);
    }
}
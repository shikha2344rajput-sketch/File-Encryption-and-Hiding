package FileHider;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class UnlockPage extends Application {

    @Override
    public void start(Stage stage) {
        Label label = new Label("🎉 Welcome! You’ve unlocked the app!");
        StackPane root = new StackPane(label);
        Scene scene = new Scene(root, 400, 250);
        stage.setScene(scene);
        stage.setTitle("Unlock Page");
        stage.show();
    }

    // static method for opening UnlockPage from another class
    public static void showPage() {
        new Thread(() -> Application.launch(UnlockPage.class)).start();
    }
}
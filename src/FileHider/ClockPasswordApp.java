package FileHider;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;

public class ClockPasswordApp extends Application {

    private static final Path PASS_FILE = Paths.get(System.getProperty("user.home"), "password.txt");

    @Override
    public void start(Stage stage) {
        stage.setTitle("Analog Clock + Password Setup");

        // Analog clock canvas
        Canvas clock = new Canvas(240, 240);
        GraphicsContext gc = clock.getGraphicsContext2D();

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> drawClock(gc)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        // Password controls
        PasswordField pf = new PasswordField();
        pf.setPromptText("Enter password");

        Button saveBtn = new Button("Save Password");
        Button checkBtn = new Button("Check Password");
        Label msg = new Label();
        msg.setTextFill(Color.WHITE);

        // Save password logic
        saveBtn.setOnAction(e -> {
            String pass = pf.getText().trim();
            if (pass.isEmpty()) {
                msg.setText("⚠ Please enter a password first");
                return;
            }
            try {
                Files.writeString(PASS_FILE, pass, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                msg.setText("✅ Password saved successfully");
                pf.clear();
            } catch (IOException ex) {
                msg.setText("❌ Failed to save password");
                ex.printStackTrace();
            }
        });

        // Check password + open App.java logic
        checkBtn.setOnAction(e -> {
            String entered = pf.getText().trim();
            if (entered.isEmpty()) {
                msg.setText("⚠ Enter password to check");
                return;
            }
            try {
                if (!Files.exists(PASS_FILE)) {
                    msg.setText("⚠ No password found, save one first!");
                    return;
                }
                String saved = Files.readString(PASS_FILE).trim();
                if (saved.equals(entered)) {
                    msg.setText("✅ Correct Password");

                    // close clock window
                    Stage currentStage = (Stage) pf.getScene().getWindow();
                    currentStage.close();

                    // open main app window
                    Platform.runLater(() -> {
                        try {
                            App mainApp = new App();
                            Stage newStage = new Stage();
                            mainApp.start(newStage);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            msg.setText("❌ Failed to open main app");
                        }
                    });

                } else {
                    msg.setText("❌ Wrong Password");
                }
            } catch (IOException ex) {
                msg.setText("⚠ Error reading password");
                ex.printStackTrace();
            }
        });

        // Layout
        VBox layout = new VBox(15, clock, pf, saveBtn, checkBtn, msg);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #0b1220, #14202a); -fx-font-size: 14px;");

        stage.setScene(new Scene(layout, 360, 500));
        stage.show();
    }

    private void drawClock(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        double cx = w / 2, cy = h / 2;
        double r = Math.min(cx, cy) - 10;

        // Background
        gc.setFill(Color.web("#0b1220"));
        gc.fillRect(0, 0, w, h);

        // Outer circle
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeOval(cx - r, cy - r, r * 2, r * 2);

        // Draw numbers 1-12
        gc.setFill(Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font(18));
        for (int i = 1; i <= 12; i++) {
            double angle = Math.toRadians(i * 30 - 90); // 30 degrees per hour
            double x = cx + Math.cos(angle) * (r - 25);
            double y = cy + Math.sin(angle) * (r - 25) + 6; // adjust vertically
            gc.fillText(String.valueOf(i), x - 6, y); // adjust horizontally
        }

        // Current time
        LocalTime t = LocalTime.now();
        double secondAngle = t.getSecond() * 6;
        double minuteAngle = t.getMinute() * 6 + t.getSecond() * 0.1;
        double hourAngle = (t.getHour() % 12) * 30 + t.getMinute() * 0.5;

        // Draw hands
        drawHand(gc, cx, cy, hourAngle, r * 0.5, 4);
        drawHand(gc, cx, cy, minuteAngle, r * 0.7, 3);
        drawHand(gc, cx, cy, secondAngle, r * 0.9, 1.5);
    }

    private void drawHand(GraphicsContext gc, double cx, double cy, double angle, double len, double width) {
        double rad = Math.toRadians(angle - 90);
        double x = cx + Math.cos(rad) * len;
        double y = cy + Math.sin(rad) * len;
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(width);
        gc.strokeLine(cx, cy, x, y);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
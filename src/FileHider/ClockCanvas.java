package FileHider;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import java.time.LocalTime;

public class ClockCanvas extends Canvas {
    private LocalTime currentTime = LocalTime.of(0, 0);

    public ClockCanvas() {
        super(250, 250);
        draw();
        this.setOnMouseClicked(this::handleClick);
    }
    private void handleClick(MouseEvent e) {
        double x = e.getX() - getWidth()/2;
        double y = getHeight()/2 - e.getY();
        double angle = Math.atan2(y, x);
        int hour = ((int)(12 - Math.round((angle*6)/Math.PI)))%12;
        if (hour==0) hour = 12;
        currentTime = LocalTime.of(hour, currentTime.getMinute());
        draw();
    }
    public LocalTime getCurrentTime() { return currentTime; }
    private void draw() {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0,0,getWidth(),getHeight());
        g.setStroke(Color.BLACK);
        g.strokeOval(20,20,210,210);

        // Draw hour hand
        double angle = Math.toRadians(90 - currentTime.getHour()*30);
        double hx = getWidth()/2 + Math.cos(angle)*55;
        double hy = getHeight()/2 - Math.sin(angle)*55;
        g.setStroke(Color.BLUE);
        g.setLineWidth(5);
        g.strokeLine(getWidth()/2,getHeight()/2, hx, hy);
    }
}
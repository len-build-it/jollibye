package jollibye.ui.common;

import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.input.InputEvent;
import javafx.util.Duration;

/**
 * Kiosk idle timeout (D-02): 60 seconds of inactivity returns to Attract and logs staff out.
 */
public final class IdleTimer {
    public static final int IDLE_SECONDS = 60;

    private final PauseTransition timer;

    public IdleTimer(Scene scene, Runnable onTimeout) {
        this.timer = new PauseTransition(Duration.seconds(IDLE_SECONDS));
        this.timer.setOnFinished(e -> {
            onTimeout.run();
            timer.playFromStart();
        });
        scene.addEventFilter(InputEvent.ANY, e -> restart());
        timer.playFromStart();
    }

    public void restart() {
        timer.playFromStart();
    }

    public void stop() {
        timer.stop();
    }
}

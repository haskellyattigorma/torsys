package view;

import controller.Controller;
import java.util.function.Consumer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Direction;
import model.Model;

public class RendererPrime extends Application implements View {

    private Consumer<Direction> onDirectionInput;
    private Runnable onPauseInput;

    @Override
    public void start(Stage primaryStage) throws Exception {

        var root = new Group(); // new Pane();

        var canvas = new Canvas(600, 700);
        var gc = canvas.getGraphicsContext2D();

        renderWrap(gc, new Palette[][]{
                {Palette.BLOCK2, Palette.BLOCK2, Palette.BLOCK2},
                {Palette.VOID,   Palette.BLOCK2, Palette.VOID},
                {Palette.VOID,   Palette.VOID,   Palette.VOID}},
                67);

        root.getChildren().add(canvas);

        var scene = new Scene(root, 600, 700, Color.WHITESMOKE);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT, A    ->      ncDirection(Direction.LEFT);
                case UP, W      ->      ncDirection(Direction.UP);
                case RIGHT, D   ->      ncDirection(Direction.RIGHT);
                case DOWN, S    ->      ncDirection(Direction.DOWN);
                case ESCAPE     -> {
                    if (onPauseInput != null) onPauseInput.run();
                }
                default -> {}
            }
        });

        Model model = new Model(22, 12, this);
        Controller controller = new Controller(model);

        onDirectionInput = controller::handleInput;
        onPauseInput = controller::togglePause;

        primaryStage.setTitle("torsys");
        primaryStage.setScene(scene);
        primaryStage.show();

        // без утечек
        primaryStage.setOnCloseRequest(event -> controller.close());

        controller.start();
    }

    private void ncDirection(Direction direction) {
        if (onDirectionInput != null) {
            onDirectionInput.accept(direction);
        }
    }

    void renderWrap(GraphicsContext gc, Palette[][] grid, int score) {
        int w = grid.length;
        int h = grid[0].length;

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (grid[x][y] != Palette.VOID) {
                    gc.fillRect(x * 100 + 10, y * 100 + 10, 80, 80);
                }
            }
        }

        gc.fillText("score: " + score, 0, 500);
    }

    @Override
    public void render(Palette[][] grid, int score) {
    }

    public static void main(String[] args) {
        launch(args);
    }
}

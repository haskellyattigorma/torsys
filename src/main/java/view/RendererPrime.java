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

    final private double resolutionX = 600, resolutionY = 700 * 2 - 300;
    final private double scale = 50;


    private Canvas canvas;
    private GraphicsContext gc;

    private Consumer<Direction> onDirectionInput;
    private Runnable onPauseInput;

    @Override
    public void start(Stage primaryStage) throws Exception {

        var root = new Group(); // new Pane();

        canvas = new Canvas(resolutionX, resolutionY);
        gc = canvas.getGraphicsContext2D();

        render(new Palette[][]{
                {Palette.BLOCK2, Palette.BLOCK2, Palette.BLOCK2},
                {Palette.VOID,   Palette.BLOCK2, Palette.VOID},
                {Palette.VOID,   Palette.VOID,   Palette.VOID}},
                67);

        root.getChildren().add(canvas);

        var scene = new Scene(root, resolutionX, resolutionY, Color.WHITESMOKE);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT, A    ->      ncDirection(Direction.LEFT);
                case UP, W      ->      ncDirection(Direction.UP);
                case RIGHT, D   ->      ncDirection(Direction.RIGHT);
                case DOWN, S    ->      ncDirection(Direction.DOWN);
                case ENTER      ->      ncDirection(Direction.ROTATE);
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

    @Override
    public void render(Palette[][] grid, int score) {
        int w = grid.length;
        int h = grid[0].length;

        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                //FIXME the x and y sitatuion
                gc.setFill(switch (grid[x][y]) {
                    case VOID    -> Color.TRANSPARENT;
                    case SPECIAL -> Color.MAGENTA;

                    case BLOCK1  -> Color.INDIANRED;
                    case BLOCK2  -> Color.CORAL;
                    case BLOCK3  -> Color.YELLOWGREEN;
                    case BLOCK4  -> Color.DARKSEAGREEN;
                    case BLOCK5  -> Color.ALICEBLUE;
                    case BLOCK6  -> Color.INDIGO;
                    case BLOCK7  -> Color.DARKVIOLET;
                });

                gc.fillRect((y + 0.1) * scale, (x + 0.1) * scale, 0.8 * scale, 0.8 * scale);
            }
        }

        gc.fillText("score: " + score, scale, scale + 20);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package view;

import java.util.function.Consumer;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Direction;

public class RendererPrime implements View {
    private final Stage stage;
    private final Canvas canvas;
    private final GraphicsContext gc;

    private Consumer<Direction> onDirectionInput;
    private Runnable onPauseInput;

    public RendererPrime(Stage primaryStage) {
        this.stage = primaryStage;

        this.canvas = new Canvas();
        this.gc = canvas.getGraphicsContext2D();

        var root = new Group();
        root.getChildren().add(canvas);

        var scene = new Scene(root);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP,    W   ->      ncDirection(Direction.UP);
                case DOWN,  S   ->      ncDirection(Direction.DOWN);
                case LEFT,  A   ->      ncDirection(Direction.LEFT);
                case RIGHT, D   ->      ncDirection(Direction.RIGHT);
                case ENTER      ->      ncDirection(Direction.ROTATE);
                case ESCAPE     -> {
                    if (onPauseInput != null) onPauseInput.run();
                }
                default -> {}
            }
        });

        primaryStage.setScene(scene);

        primaryStage.setTitle("torsys");
        primaryStage.setResizable(false);
    }

    private void ncDirection(Direction direction) {
        if (onDirectionInput != null) {
            onDirectionInput.accept(direction);
        }
    }

    public void setOnDirectionInput(Consumer<Direction> onDirectionInput) {
        this.onDirectionInput = onDirectionInput;
    }

    public void setOnPauseInput(Runnable onPauseInput) {
        this.onPauseInput = onPauseInput;
    }

    public void show() {
        stage.show();
    }

    @Override
    public void render(Palette[][] grid, int score) {
        double scale = 50;
        double blockPadding = 0.1;

        int h = grid.length;
        int w = grid[0].length;

        // account for     vvv window deco
        stage.setHeight((h + 1) * scale);
        stage.setWidth(w * scale);

        canvas.setHeight(stage.getHeight());
        canvas.setWidth(stage.getWidth());

        gc.setFill(new Color(1, 1, 1, 0.67));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                gc.setFill(switch (grid[y][x]) {
                    case VOID    -> Color.TRANSPARENT;
                    case SPECIAL -> Color.DARKSLATEGRAY;

                    case BLOCK1  -> Color.INDIANRED;
                    case BLOCK2  -> Color.CORAL;
                    case BLOCK3  -> Color.YELLOWGREEN;
                    case BLOCK4  -> Color.INDIGO;

                    default      -> Color.MAGENTA;
                });

                gc.fillRect(
                        (x + blockPadding / 2) * scale,
                        (y + blockPadding / 2) * scale,
                        (1 - blockPadding) * scale,
                        (1 - blockPadding) * scale
                );
            }
        }

        gc.setFont(Font.font(33.5));
        gc.fillText("score: " + score, scale, 1.67 * scale);
    }
}

package view;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class RendererPrime extends Application implements View {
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

        primaryStage.setTitle("torsys");
        primaryStage.setScene(scene);
        primaryStage.show();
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

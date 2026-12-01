package model;

import view.Palette;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

class Polymino {
    private int n;
    private int x, y;
    private Palette[][] shape;

    private static final Polymino[] VARIANTS = {
        new Polymino(0, 0, 2, new Palette[][]{
            {Palette.BLOCK1, Palette.BLOCK1},
            {Palette.BLOCK1, Palette.BLOCK1}
        }),
        new Polymino(0, 0, 3, new Palette[][]{
            {Palette.BLOCK2, Palette.BLOCK2, Palette.BLOCK2},
            {Palette.VOID, Palette.BLOCK2, Palette.VOID},
            {Palette.VOID, Palette.VOID, Palette.VOID}
        }),
        new Polymino(0, 0, 3, new Palette[][]{
            {Palette.BLOCK3, Palette.BLOCK3, Palette.BLOCK3},
            {Palette.VOID, Palette.VOID, Palette.VOID},
            {Palette.VOID, Palette.VOID, Palette.VOID}
        }),
        new Polymino(0, 0, 3, new Palette[][]{
            {Palette.BLOCK4, Palette.BLOCK4, Palette.VOID},
            {Palette.VOID, Palette.BLOCK4, Palette.VOID},
            {Palette.VOID, Palette.BLOCK4, Palette.VOID}
        })
    };

    public Polymino(int x, int y, int n, Palette[][] shape) {
        this.n = n;
        this.x = x;
        this.y = y;
        this.shape = new Palette[n][];

        for (int i = 0; i < n; i++) {
            this.shape[i] = Arrays.copyOf(shape[i], shape[i].length);
        }
    }

    public Polymino(int x, int y) {
        this(x, y, VARIANTS[ThreadLocalRandom.current().nextInt(VARIANTS.length)]);
    }

    private Polymino(int x, int y, Polymino variant) {
        this(x, y, variant.n, variant.shape);
    }

    public int getSize() {
        return n;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Palette[][] getShape() {
        return shape;
    }

    public Polymino move(int dx, int dy) {
        return new Polymino(x + dx, y + dy, this);
    }

    public Polymino rotate() {
        Palette[][] newShape = new Palette[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                newShape[j][n - 1 - i] = shape[i][j];
            }
        }
        return new Polymino(x, y, n, newShape);
    }
}
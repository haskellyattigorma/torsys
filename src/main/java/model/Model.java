package model;
import view.Palette;
import view.View;

public class Model implements ModelController {
    private Polymino polymino;
    private Palette world[][];
    private boolean gameOver = false;
    private View view;
    private int n, m;
    private int score = 0;

    public Model(int n, int m, View view) {
        this.n = n;
        this.m = m;
        this.view = view;
        this.world = new Palette[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m - 1; j++) {
                world[i][j] = Palette.VOID;
            }
        }
        for (int i = 0; i < n; i++) {
            world[i][0] = Palette.SPECIAL;
            world[i][m - 1] = Palette.SPECIAL;
        }

        for (int j = 0; j < m; j++) {
            world[0][j] = Palette.SPECIAL;
            world[n - 1][j] = Palette.SPECIAL;
        }
        Polymino newPolymino = new Polymino(0, 0);
        polymino = newPolymino.move(
            m / 2 - newPolymino.getSize() / 2,
            1
        );

        render();
    }

    @Override
    public void userTick(Direction direction) {
        Polymino nextPolymino;
        if (direction == Direction.ROTATE) 
            nextPolymino = polymino.rotate();
        else 
            nextPolymino = polymino.move(direction.getDx(), direction.getDy());
            
        if (!checkCollision(nextPolymino))
            polymino = nextPolymino;

        render();
    }

    @Override
    public void gravityTick() {
        Polymino nextPolymino = polymino.move(0, 1);
        if (!checkCollision(nextPolymino)) {
            polymino = nextPolymino;
        } else {
            bake(polymino);
            spawnPolymino();
        }

        render();
    }

    @Override
    public void checkLayer() {
        for (int i = n - 2; i >= 1; i--) {
            boolean full = true;

            for (int j = 1; j < m - 1; j++) {
                if (world[i][j] == Palette.VOID) {
                    full = false;
                    break;
                }
            }

            if (full) {
                int width = m - 2;
                for (int k = i; k > 1; k--) {
                    System.arraycopy(world[k - 1], 1, world[k], 1, width);
                }

                for (int j = 1; j < m - 1; j++) {
                    world[1][j] = Palette.VOID;
                }
                score += width;

                break;
            }
        }
    }

    private boolean checkCollision(Polymino newPolymino) {
        for (int i = 0; i < newPolymino.getSize(); i++) {
            for (int j = 0; j < newPolymino.getSize(); j++) {
                if (newPolymino.getShape()[i][j] != Palette.VOID) {
                    int x = newPolymino.getX() + j;
                    int y = newPolymino.getY() + i;
                    if (world[y][x] != Palette.VOID) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void bake(Polymino polymino) {
        for (int i = 0; i < polymino.getSize(); i++) {
            for (int j = 0; j < polymino.getSize(); j++) {
                int x = polymino.getX() + j;
                int y = polymino.getY() + i;
                if (polymino.getShape()[i][j] != Palette.VOID)
                    world[y][x] = polymino.getShape()[i][j];
            }
        }
    }

    private void spawnPolymino() {
        Polymino newPolymino = new Polymino(0, 0);
        newPolymino = newPolymino.move(
            world[0].length / 2 - newPolymino.getSize() / 2,
            1
        );

        if (!checkCollision(newPolymino))
            this.polymino = newPolymino;
        else
            gameOver = true;
    }

    public Palette[][] getWorld() {
        Palette[][] copy = new Palette[world.length][];
        for (int i = 0; i < world.length; i++) {
            copy[i] = world[i].clone();
        }
        return copy;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getActiveX() {
        return polymino.getX();
    }

    public int getActiveY() {
        return polymino.getY();
    }

    private void render() {
        Palette[][] frame = getWorld();

        for (int i = 0; i < polymino.getSize(); i++) {
            for (int j = 0; j < polymino.getSize(); j++) {
                if (polymino.getShape()[i][j] != Palette.VOID) {
                    int x = polymino.getX() + j;
                    int y = polymino.getY() + i;

                    frame[y][x] = polymino.getShape()[i][j];
                }
            }
        }

        view.render(frame, score);
    }
}

import model.Model;
import model.Direction;
import view.Palette;

public class Main {

    private static int passed = 0;
    private static int failed = 0;

    private static void test(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void printWorld(Model model) {
        Palette[][] world = model.getWorld();

        for (Palette[] row : world) {
            for (Palette cell : row) {
                System.out.print(switch (cell) {
                    case VOID -> " . ";
                    case SPECIAL -> " # ";
                    default -> " X ";
                });
            }
            System.out.println();
        }
    }

    private static boolean hasBlocks(Model model) {
        Palette[][] world = model.getWorld();

        for (Palette[] row : world) {
            for (Palette cell : row) {
                if (cell != Palette.VOID &&
                    cell != Palette.SPECIAL) {
                    return true;
                }
            }
        }

        return false;
    }

    public static void main(String[] args) {

        System.out.println("========== MODEL TESTS ==========\n");

        Model model = new Model(20, 10);

        // Initialization

        test("Model initializes", model != null);
        test("Game is not over", !model.isGameOver());

        Palette[][] world = model.getWorld();

        test("World height", world.length == 20);
        test("World width", world[0].length == 10);

        // All four borders

        boolean bordersCorrect = true;

        for (int i = 0; i < world.length; i++) {
            bordersCorrect &= world[i][0] == Palette.SPECIAL;
            bordersCorrect &= world[i][world[i].length - 1] == Palette.SPECIAL;
        }

        for (int j = 0; j < world[0].length; j++) {
            bordersCorrect &= world[0][j] == Palette.SPECIAL;
            bordersCorrect &= world[world.length - 1][j] == Palette.SPECIAL;
        }

        test("World borders initialized", bordersCorrect);

        // Spawn

        int initialX = model.getActiveX();
        int initialY = model.getActiveY();

        test("Polymino spawns below ceiling", initialY >= 1);
        test("Polymino spawns inside world",
            initialX >= 1 && initialX < world[0].length - 1);

        // Horizontal movement

        model.userTick(Direction.RIGHT);

        test("Move right",
            model.getActiveX() == initialX + 1);

        model.userTick(Direction.LEFT);

        test("Move left",
            model.getActiveX() == initialX);

        // Vertical movement

        model.userTick(Direction.DOWN);

        test("Move down",
            model.getActiveY() == initialY + 1);

        // Gravity

        int yBeforeGravity = model.getActiveY();

        model.gravityTick();

        test("Gravity moves down",
            model.getActiveY() == yBeforeGravity + 1);

        // Rotation

        int xBeforeRotation = model.getActiveX();
        int yBeforeRotation = model.getActiveY();

        model.userTick(Direction.ROTATE);

        test("Rotation preserves position",
            model.getActiveX() == xBeforeRotation &&
            model.getActiveY() == yBeforeRotation);

        // Left boundary

        for (int i = 0; i < 30; i++) {
            model.userTick(Direction.LEFT);
        }

        int xAtLeftBoundary = model.getActiveX();

        model.userTick(Direction.LEFT);

        test("Cannot cross left boundary",
            model.getActiveX() == xAtLeftBoundary);

        // Right boundary

        for (int i = 0; i < 30; i++) {
            model.userTick(Direction.RIGHT);
        }

        int xAtRightBoundary = model.getActiveX();

        model.userTick(Direction.RIGHT);

        test("Cannot cross right boundary",
            model.getActiveX() == xAtRightBoundary);

        // Landing and baking

        for (int i = 0; i < 100; i++) {
            model.gravityTick();
        }

        test("Blocks are baked into world", hasBlocks(model));

        test("Game state is valid",
            model.isGameOver() || model.getActiveY() >= 1);

        // Final state

        System.out.println("\n========== RESULT ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        System.out.println("\n========== WORLD ==========");
        printWorld(model);

        if (failed > 0) {
            throw new AssertionError("Some tests failed!");
        }
    }
}

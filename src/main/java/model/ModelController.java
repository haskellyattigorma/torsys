package model;

public interface ModelController {
    void userTick(Direction direction);
    void gravityTick();
    void checkLayer();
}
package model;

public interface ModelController {
    abstract void userTick(Direction direction);
    abstract void gravityTick();
    abstract void checkLayer();
}
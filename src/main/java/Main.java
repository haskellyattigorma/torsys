import controller.Controller;
import javafx.application.Platform;
import javafx.stage.Stage;
import model.Model;
import view.RendererPrime;

public class Main {
    public static void main(String[] args) {
        Platform.startup(() -> {
            Stage primaryStage = new Stage();
            RendererPrime view = new RendererPrime(primaryStage);
            Model model = new Model(19, 12, view);
            Controller controller = new Controller(model);

            view.setOnDirectionInput(controller::handleInput);
            view.setOnPauseInput(controller::togglePause);
            primaryStage.setOnCloseRequest(event -> controller.close());

            view.show();
            controller.start();
        });
    }
}
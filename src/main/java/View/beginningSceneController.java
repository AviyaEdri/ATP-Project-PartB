package View;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class beginningSceneController {

    public Scene scene;
    public Button btn_newGame;
    private MazeDisplayer mazeDisplayer;
    public Stage primaryStage;


    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
        MazeDisplayer.musicChooser(0);
    }

    public void newGameClicked() throws Exception {
        primaryStage.setScene(scene);
    }

}

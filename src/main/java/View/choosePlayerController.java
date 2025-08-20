package View;

import Model.MyModel;
import ViewModel.MyViewModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class choosePlayerController {
    public MyViewController viewController;
    public Stage primaryStage;
    public Scene scene;

    public void init() throws Exception {
        MyModel model = new MyModel();
        model.startServers();
        MyViewModel viewModel = new MyViewModel(model);
        model.addObserver(viewModel);

        FXMLLoader ViewFXML = new FXMLLoader(getClass().getResource("/View/MyView.fxml"));
        Parent play = ViewFXML.load();
        viewController = ViewFXML.getController();
        viewController.setStage(primaryStage);
        scene = new Scene(play,1200,800);
        primaryStage.setScene(scene);

        viewController.setResize(scene);
        viewController.setViewModel(viewModel);
        viewModel.addObserver(viewController);
        primaryStage.show();
    }

    public void F15() throws Exception {
        this.init();
        viewController.setPlayerByUser("F15");
    }
    public void F16() throws Exception {
        this.init();
        viewController.setPlayerByUser("F16");
    }

    public void F35() throws Exception {
        this.init();
        viewController.setPlayerByUser("F35");
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }
}

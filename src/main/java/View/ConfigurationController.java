package View;

import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.stage.Stage;

import Server.Configuration;
import java.io.FileInputStream;
import java.net.URL;
import java.util.Properties;
import java.util.ResourceBundle;

public class ConfigurationController implements Initializable {
    public Stage stage;
    public ChoiceBox<String> generatorType;
    public ChoiceBox<String> searchingAlgorithm;

    public void Update(ActionEvent actionEvent) {
        Configuration cfg = Configuration.getInstance();
        String gen = cfg.getMazeGeneratingAlgorithm();
        String search = cfg.getMazeSearchingAlgorithm();
        int pool = cfg.getThereadPoolSize(); // כן, זה הכתיב ב-JAR

    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        generatorType.getItems().addAll("MyMazeGenerator","EmptyMazeGenerator","SimpleMazeGenerator");
        searchingAlgorithm.getItems().addAll("BestFirstSearch","BreadthFirstSearch", "DepthFirstSearch");
        try{
            Properties properties = new Properties();
            properties.load(new FileInputStream("resources/config.properties"));
            String a1= properties.getProperty("mazeSearchingAlgorithm");
            String a2= properties.getProperty("mazeGeneratingAlgorithm");
            if(a1.equals("BestFirstSearch")){
                searchingAlgorithm.setValue("BestFirstSearch");}
            else if(a1.equals("DepthFirstSearch")){
                searchingAlgorithm.setValue("DepthFirstSearch");}
            else if(a1.equals("BreadthFirstSearch")){
                searchingAlgorithm.setValue("BreadthFirstSearch");}
            if(a2.equals("MyMazeGenerator")){
                generatorType.setValue("MyMazeGenerator");}
            else if(a2.equals("SimpleMazeGenerator")){
                generatorType.setValue("SimpleMazeGenerator");}
            else if(a2.equals("EmptyMazeGenerator")){
                generatorType.setValue("EmptyMazeGenerator");}
        }
        catch (Exception e){}
    }

    public void setStage(Stage stage){
        this.stage = stage;
    }
}

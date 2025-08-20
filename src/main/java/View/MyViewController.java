package View;

import ViewModel.MyViewModel;
import algorithms.search.Solution;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import java.io.File;
import java.util.Observer;
import java.util.Observable;

import java.io.IOException;

public class MyViewController implements Observer, IView{
    public MazeDisplayer mazeDisplayer;
    public TextField txtfld_rowsNum;
    public TextField txtfld_colsNum;
    public Label lbl_playerRow;
    public Label lbl_playerCol;
    public Button btn_generateMaze;
    public Button btn_solveMaze;
    public Pane pane;

    private Stage stage;
    private MyViewModel viewModel;
    public static boolean mute=false;
    public StringProperty playerPosRow = new SimpleStringProperty();
    public StringProperty playerPosCol = new SimpleStringProperty();

    private int displayCount = 0;

    @Override
    public void update(Observable o, Object arg) {
        if (o == viewModel) {
            if (arg.equals("playerMove")) {
                displayMaze(viewModel.getMaze());
            }
            if (arg.equals("generated")) {
                btn_generateMaze.setDisable(false);
                mazeDisplayer.setMaze(viewModel.getGame());
                int playerRowIdx = viewModel.getGame().getStartPosition().getRowIndex();
                int playerColIdx = viewModel.getGame().getStartPosition().getColumnIndex();
                mazeDisplayer.setPlayerStartPosition(playerRowIdx, playerColIdx);
                bindProperties(viewModel);
                displayMaze(viewModel.getMaze());
            }
            if ((arg.equals("solved"))) {
                mazeDisplayer.setSolution(getSolution());
                mazeDisplayer.drawSolution();
            }
            if ((arg.equals("loaded"))) {
                mazeDisplayer.setMaze(viewModel.getGame());
                mazeDisplayer.setMazeMapAndDraw(viewModel.getMaze());
                mazeDisplayer.setPlayerPositionAndDraw(viewModel.getPlayerRow(), viewModel.getPlayerCol());
                bindProperties(viewModel);
                displayMaze(viewModel.getMaze());
            }
        }
    }

    @Override
    public void Save() throws IOException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Maze Files", "*.maze")
        );
        fileChooser.setInitialFileName("MyMaze");
        File saveFile = fileChooser.showSaveDialog(stage);
        if (saveFile != null) {
            viewModel.saveGame(saveFile);
        }
    }


    @Override
    public void New() {
        mazeDisplayer.musicPlayer.stop();
        try {
            int rows = Integer.valueOf(txtfld_rowsNum.getText());
            int columns = Integer.valueOf(txtfld_colsNum.getText());
            if (viewModel.checkRowsAndCols(rows, columns)) {
                btn_solveMaze.setDisable(false);
                btn_generateMaze.setDisable(false);
                viewModel.newGame(rows, columns);
                mazeDisplayer.musicChooser(1);
            } else {
                showAlert("You trying to create an illegal maze");
            }
        } catch (NumberFormatException e) {
            showAlert("You trying to create an illegal maze");
        }
    }

    @Override
    public void displayMaze(int[][] maze) {
        mazeDisplayer.setMazeMapAndDraw(maze);
        int playerPositionRow = viewModel.getPlayerRow();
        int playerPositionColumn = viewModel.getPlayerCol();
        if (displayCount != 1)
            mazeDisplayer.setPlayerPositionAndDraw(playerPositionRow, playerPositionColumn);
        this.playerPosRow.set(playerPositionRow + "");
        this.playerPosCol.set(playerPositionColumn + "");
        displayCount++;
    }

    // connection between viewModel to view according to the player position
    private void bindProperties(MyViewModel viewModel) {
        lbl_playerRow.textProperty().bind(viewModel.spPlayerRow);
        lbl_playerCol.textProperty().bind(viewModel.spPlayerCol);
    }

    public void generateMaze(ActionEvent actionEvent) {
        try {
            int height = Integer.parseInt(txtfld_rowsNum.getText());
            int width = Integer.parseInt(txtfld_colsNum.getText());
            if (viewModel.checkRowsAndCols(height, width)) {
                btn_solveMaze.setDisable(false);
                btn_generateMaze.setDisable(true);
                this.viewModel.generateMaze(width, height);
                mazeDisplayer.musicChooser(1);
            } else {
                showAlert("You trying to create an illegal maze");
            }
        } catch (NumberFormatException e) {
            showAlert("You trying to create an illegal maze");
        }
    }

    public void solveMaze(ActionEvent actionEvent) {
        viewModel.solveMaze();
    }

    public void MuteMaze(ActionEvent actionEvent) {
        if (mute)
            mute = false;
        else
            mute = true;
        MazeDisplayer.stopMusic();
    }

    public Solution getSolution() {
        return viewModel.getSolution();
    }

    public void openConfigurations(ActionEvent actionEvent) throws Exception{
        Stage configStage = new Stage();
        configStage.setTitle("Configuration");
        FXMLLoader configFXML = new FXMLLoader(getClass().getResource("/View/Configuration.fxml"));
        Parent root = configFXML.load();
        ConfigurationController configController = configFXML.getController();
        configController.setStage(configStage);
        Scene scene = new Scene(root, 500, 250);
        configStage.setScene(scene);
        configStage.initModality(Modality.APPLICATION_MODAL);
        configStage.show();
    }

    public void Help(ActionEvent actionEvent) {
        try{
            Stage helpStage = new Stage();
            helpStage.setTitle("Help");
            FXMLLoader helpFXML = new FXMLLoader(getClass().getResource("/View/Help.fxml"));
            Parent root = helpFXML.load();
            Scene scene = new Scene(root, 1000, 500);
            helpStage.setScene(scene);
            helpStage.initModality(Modality.APPLICATION_MODAL);
            helpStage.show();
        }
        catch (Exception e){ }
    }

    public void About(ActionEvent actionEvent) {
        try {
            Stage aboutStage = new Stage();
            aboutStage.setTitle("About");
            FXMLLoader aboutFXML = new FXMLLoader(getClass().getResource("/View/About.fxml"));
            Parent root = aboutFXML.load();
            Scene scene = new Scene(root, 748, 400);
            aboutStage.setScene(scene);
            aboutStage.initModality(Modality.APPLICATION_MODAL);
            aboutStage.show();
        } catch (Exception e) {
        }
    }

    public void Exit(ActionEvent actionEvent) {
        stopServers();
        System.exit(0);
    }

    private void showAlert(String alertMessage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(alertMessage);
        alert.show();
    }

    public void setOnScroll(ScrollEvent scrollEvent) {
        if (scrollEvent.isControlDown()) {
            double zoom_fac = 1.05;
            if (scrollEvent.getDeltaY() < 0) {
                zoom_fac = 2.0 - zoom_fac;
            }
            Scale newScale = new Scale();
            newScale.setPivotX(scrollEvent.getX());
            newScale.setPivotY(scrollEvent.getY());
            newScale.setX(mazeDisplayer.getScaleX() * zoom_fac);
            newScale.setY(mazeDisplayer.getScaleY() * zoom_fac);
            mazeDisplayer.getTransforms().add(newScale);
            scrollEvent.consume();
        }
    }

    public void setStage(Stage stage){
        this.stage = stage;
    }

    // move the player by the mouse
    public void mouseDragged(MouseEvent e) {
        int[][] maze = viewModel.getMaze();
        if (maze == null) return;

        int rows = maze.length, cols = maze[0].length;
        double cellW = mazeDisplayer.getWidth()  / cols;
        double cellH = mazeDisplayer.getHeight() / rows;

        int mouseCol = Math.min(cols - 1, Math.max(0, (int)(e.getX() / cellW)));
        int mouseRow = Math.min(rows - 1, Math.max(0, (int)(e.getY() / cellH)));

        int pr = viewModel.getPlayerRow();
        int pc = viewModel.getPlayerCol();

        String dir = null;
        if (mouseCol == pc && mouseRow < pr)      dir = "UP";
        else if (mouseRow == pr && mouseCol > pc) dir = "RIGHT";
        else if (mouseRow == pr && mouseCol < pc) dir = "LEFT";
        else if (mouseCol == pc && mouseRow > pr) dir = "DOWN";

        if (dir != null) viewModel.movePlayer(dir); // או viewModel.movePlayer(KeyCode.UP) וכו’
    }


    private double mouseDraggedSize(int maxsize, double canvasSize, int mazeSize,double mouseEvent,double temp){
        double cellSize = canvasSize / maxsize;
        double start = (canvasSize / 2 - (cellSize * mazeSize / 2)) / cellSize;
        double mouse = (int) ((mouseEvent) / (temp) - start);
        return mouse;
    }

    public void setResize(Scene scene) {
        mazeDisplayer.widthProperty().bind(pane.widthProperty());
        mazeDisplayer.heightProperty().bind(pane.heightProperty());
        scene.widthProperty().addListener((observable, oldValue, newValue) -> {
            mazeDisplayer.widthProperty().bind(pane.widthProperty());
        });
        scene.heightProperty().addListener((observable, oldValue, newValue) -> {
            mazeDisplayer.heightProperty().bind(pane.heightProperty());
        });
    }

    public void mouseClicked(MouseEvent mouseEvent) {
        mazeDisplayer.requestFocus();
    }

    public void setPlayerByUser(String userPlayer) throws Exception {
        mazeDisplayer.setUserPlayer(userPlayer);
    }

    public void stopServers() {
        viewModel.stopServers();
    }

    public void setViewModel(MyViewModel viewModel) {
        this.viewModel = viewModel;
    }

    public void keyPressed(KeyEvent keyEvent) {
        String dir = null;
        KeyCode code = keyEvent.getCode();

        if (code == KeyCode.UP || code == KeyCode.W || code == KeyCode.NUMPAD8) {
            dir = "UP";
        } else if (code == KeyCode.DOWN || code == KeyCode.S || code == KeyCode.NUMPAD2) {
            dir = "DOWN";
        } else if (code == KeyCode.LEFT || code == KeyCode.A || code == KeyCode.NUMPAD4) {
            dir = "LEFT";
        } else if (code == KeyCode.RIGHT || code == KeyCode.D || code == KeyCode.NUMPAD6) {
            dir = "RIGHT";
        }

        if (dir != null) {
            viewModel.movePlayer(dir);   // כאן נשלחת מחרוזת
            keyEvent.consume();
        }
    }



}
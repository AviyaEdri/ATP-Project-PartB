package View;

import algorithms.mazeGenerators.Position;
import algorithms.search.AState;
import algorithms.search.MazeState;
import algorithms.search.Solution;
import algorithms.mazeGenerators.Maze;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.nio.file.Paths;
import java.util.ArrayList;

public class MazeDisplayer extends Canvas {
    private int playerRow;
    private int playerCol;
    private Solution solution;
    private Maze maze;
    private int[][] map;

    public static MediaPlayer musicPlayer;
    private StringProperty imageFinish = new SimpleStringProperty();
    private StringProperty imageSolution = new SimpleStringProperty();
    private StringProperty imageWall = new SimpleStringProperty();
    private StringProperty imageF15 = new SimpleStringProperty();
    private StringProperty imageF16 = new SimpleStringProperty();
    private StringProperty imageF35 = new SimpleStringProperty();
    private Image playerImage;
    private Image wallImage;
    private Image endImage;
    private Image solutionImage;

    public MazeDisplayer() {
        widthProperty().addListener(e -> draw());
        heightProperty().addListener(e -> draw());
    }

    public static void musicChooser(int musicIndex){
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.pause();
        }
        String path = "";
        if (musicIndex == 0) {
            path = "resources/Sound/openingSound.mp3";
        }
        else if (musicIndex == 1) {
            path = "resources/Sound/mazeSound.mp3";
        }
        else if (musicIndex == 2) {
            path = "resources/Sound/victorySound.mp3";
        }
        Media player = new Media(new File(path).toURI().toString());
        musicPlayer = new MediaPlayer(player);
        musicPlayer.play();
        musicPlayer.setMute(MyViewController.mute);
    }

    public static void stopMusic(){
        musicPlayer.setMute(MyViewController.mute);
    }

    public void setUserPlayer(String s) throws Exception {
        if (s.equals("F15"))
            playerImage = new Image(new FileInputStream(imageF15.get()));
        if (s.equals("F16"))
            playerImage = new Image(new FileInputStream(imageF16.get()));
        if (s.equals("F35"))
            playerImage = new Image(new FileInputStream(imageF35.get()));
    }

    private void userWinningGameStage(String message){
        try{
            Pane pane = new Pane();
            Stage winStage = new Stage();
            String imagePath = "resources/Images/userWinning.jpg";
            Image imageUserWin = new Image(Paths.get(imagePath).toUri().toString());
            ImageView imageViewUserWin = new ImageView(imageUserWin);
            pane.getChildren().add(imageViewUserWin);
            Scene winScene = new Scene(pane);
            winStage.setScene(winScene);
            winStage.show();
            musicChooser(2);
            winStage.setOnCloseRequest(event -> musicPlayer.stop());
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    public void draw(){
        if (map != null){
            double canvasHeight = getHeight();
            double canvasWidth = getWidth();
            double cellHeight = canvasHeight / map.length;
            double cellWidth = canvasWidth / map[0].length;
            try{
                GraphicsContext graphicsContext = getGraphicsContext2D();
                graphicsContext.clearRect(0,0, getWidth(), getHeight());
                wallImage = new Image(new FileInputStream(imageWall.get()));
                for (int i = 0; i < map.length; i++) {
                    for (int j = 0; j < map[i].length; j++) {
                        if (map[i][j] == 1) {
                            graphicsContext.drawImage(wallImage, j * cellWidth, i * cellHeight, cellWidth, cellHeight);
                        }
                    }
                }
                endImage = new Image(new FileInputStream(imageFinish.get()));
                Position goalPosition = maze.getGoalPosition();
                int goalRow = goalPosition.getRowIndex();
                int goalCol = goalPosition.getColumnIndex();
                graphicsContext.drawImage(endImage, goalCol * cellWidth, goalRow * cellHeight, cellWidth, cellHeight);
                graphicsContext.drawImage(playerImage, playerCol * cellWidth, playerRow * cellHeight, cellWidth, cellHeight);
                if (playerRow == goalRow && playerCol == goalCol) {
                    userWinningGameStage("You Win The Game");
                }
            }
            catch (FileNotFoundException e) {
            }
        }
    }

    public void drawSolution(){
        try {
            // get maze view dimensions
            double width = getWidth();
            double height = getHeight();
            // get single cell dimensions
            double cellWidth = width / map[0].length;
            double cellHeight = height / map.length;
            solutionImage = new Image(new FileInputStream(imageSolution.get()));
            wallImage = new Image(new FileInputStream(imageWall.get()));
            int[][] matrix = maze.getMaze();
            GraphicsContext graphicsContext = getGraphicsContext2D();
            // reset the maze view
            graphicsContext.clearRect(0, 0, getWidth(), getHeight());
            // draw walls and goal point
            ArrayList<AState> path = solution.getSolutionPath();
            for (int i = 0; i < matrix.length; i++) {
                for (int j = 0; j < matrix[i].length; j++) {
                    if (matrix[i][j] == 1) {
                        graphicsContext.drawImage(wallImage, j * cellWidth, i * cellHeight, cellWidth, cellHeight);
                    }
                    // check if the state is part of the solution and draw it
                    AState p = new MazeState(i, j);
                    if (path.contains(p)) {
                        graphicsContext.drawImage(solutionImage, j * cellWidth, i * cellHeight, cellWidth, cellHeight);
                    }
                }
            }
            graphicsContext.drawImage(playerImage, playerCol * cellWidth, playerRow * cellHeight, cellWidth, cellHeight);
            endImage = new Image(new FileInputStream(imageFinish.get()));
            // draw the goal image
            Position goalPosition = maze.getGoalPosition();
            int goalRow = goalPosition.getRowIndex();
            int goalCol = goalPosition.getColumnIndex();
            graphicsContext.drawImage(endImage, goalCol * cellWidth, goalRow * cellHeight, cellWidth, cellHeight);

        } catch (Exception e) {
            e.printStackTrace();
        }
        solution = null;
    }

    public void setMazeMapAndDraw(int[][] map) {
        this.map = map;
        draw();
    }

    public void setSolution(Solution solution) {
        this.solution = solution;
    }

    public void setMaze(Maze maze) {
        this.maze = maze;
    }

    public void setPlayerStartPosition(int startRow, int startCol) {
        this.playerRow =  startRow;
        this.playerCol = startCol;
    }

    public void setPlayerPositionAndDraw(int playerRow, int playerCol) {
        this.playerRow = playerRow;
        this.playerCol = playerCol;
        draw();
    }

    // setters for the players
    public void setImageF15(String imageF15){
        this.imageF15.set(imageF15);
    }

    public void setImageF16(String imageF16){
        this.imageF16.set(imageF16);
    }

    public void setImageF35(String imageF35){
        this.imageF35.set(imageF35);
    }

    // setters for the wall, solution and finish
    public void setImageFinish(String imageFinish){
        this.imageFinish.set(imageFinish);
    }

    public void setImageSolution(String imageSolution){
        this.imageSolution.set(imageSolution);
    }

    public void setImageWall(String imageWall){
        this.imageWall.set(imageWall);
    }

    // getters for the wall, solution and finish
    public String getImageWall(){
        return this.imageWall.get();
    }

    public String getImageSolution(){
        return this.imageSolution.get();
    }

    public String getImageFinish(){
        return this.imageFinish.get();
    }

    // getters for the players
    public String getImageF15(){
        return this.imageF15.get();
    }

    public String getImageF16(){
        return this.imageF16.get();
    }

    public String getImageF35(){
        return this.imageF35.get();
    }
}

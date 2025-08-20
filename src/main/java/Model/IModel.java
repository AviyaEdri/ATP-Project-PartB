package Model;
import algorithms.mazeGenerators.Maze;
import algorithms.search.Solution;
import javafx.scene.input.KeyCode;

import java.io.File;

public interface IModel {
    void generateMaze(int row, int col);
    void solveMaze();
    void stopServers();
    Maze getGame();
    int getPlayerRowIndex();
    int getPlayerColIndex();
    void saveMaze(File saveMaze);
    int [][] getMaze();
    Solution getSolution();
    void movePlayer(String direction);
}

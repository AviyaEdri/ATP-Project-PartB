package ViewModel;

import Model.IModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.File;
import java.util.Observable;
import java.util.Observer;

import algorithms.mazeGenerators.Maze;
import algorithms.search.Solution;

public class MyViewModel extends Observable implements Observer{
    private IModel model;
    private int playerRowIndex;
    private int playerColIndex;
    public StringProperty spPlayerRow = new SimpleStringProperty();
    public StringProperty spPlayerCol = new SimpleStringProperty();

    public MyViewModel(IModel imodel){
        this.model = imodel;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (o == model){
            if(arg.equals("playerMove")){
                updateRowsAndCols();
                setChanged();
                notifyObservers("playerMove");
            }

            if(arg.equals("solved")){
                setChanged();
                notifyObservers("solved");
            }

            if (arg.equals("loaded")){
                updateRowsAndCols();
                setChanged();
                notifyObservers("loaded");
            }

            if (arg.equals("generated")){
                updateRowsAndCols();
                setChanged();
                notifyObservers("generated");
            }
        }
    }

    public boolean checkRowsAndCols(int row, int col){
        if(row<= 1 || col<= 1)
            return false;
        return true;
    }

    public void updateRowsAndCols(){
        playerRowIndex = model.getPlayerRowIndex();
        playerColIndex = model.getPlayerColIndex();
        spPlayerRow.set(playerRowIndex+"");
        spPlayerCol.set(playerColIndex+"");
    }

    public void movePlayer(String direction){
        model.movePlayer(direction);
    }

    public int getPlayerRow(){
        return playerRowIndex;
    }

    public int getPlayerCol(){
        return playerColIndex;
    }

    public Maze getGame(){
        return model.getGame();
    }

    public void generateMaze(int row, int col){
        model.generateMaze(row, col);
    }

    public int [][] getMaze(){
        return model.getMaze();
    }

    public void stopServers(){
        model.stopServers();
    }

    public void newGame(int row, int col){
        model.generateMaze(row, col);
    }

    public void solveMaze(){
        model.solveMaze();
    }

    public Solution getSolution(){
        return model.getSolution();
    }


    public void saveGame(File saveMaze){
        model.saveMaze(saveMaze);
    }

}

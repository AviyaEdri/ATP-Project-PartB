package Model;


import Client.Client;
import Server.*;
import algorithms.mazeGenerators.Maze;
import algorithms.search.Solution;
import Client.*;
import IO.MyDecompressorInputStream;
import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Observable;

public class MyModel extends Observable implements IModel {
    private Server generatorServer;
    private Server solverServer;
    private Maze maze ;
    private Solution solution;
    private int playerRowIndex = 0;
    private int playerColIndex = 0;
    private int goalRowIndex = 0;
    private int goalColIndex = 0;
    private int[][] map;
    private boolean mazeExist=false;
    private boolean serversOn = false;

    public MyModel() {
        generatorServer = new Server(5400, 1000, new ServerStrategyGenerateMaze());
        solverServer = new Server(5401, 1000, new ServerStrategySolveSearchProblem());
    }

    public void startServers() {
        serversOn = true;
        generatorServer.start();
        solverServer.start();
    }

    private void mazeGeneratingByServer(int rowsNum, int colsNum) {
        try {
            Client client = new Client(InetAddress.getLocalHost(), 5400, new IClientStrategy() {
                public void clientStrategy(InputStream inFromServer, OutputStream outToServer) {
                    try {
                        ObjectOutputStream toServer = new ObjectOutputStream(outToServer);
                        ObjectInputStream fromServer = new ObjectInputStream(inFromServer);
                        toServer.flush();
                        int[] mazeDimensions = new int[]{rowsNum, colsNum};
                        toServer.writeObject(mazeDimensions);
                        toServer.flush();
                        byte[] compressedMaze = (byte[])fromServer.readObject();
                        InputStream is = new MyDecompressorInputStream(new ByteArrayInputStream(compressedMaze));
                        byte[] decompressedMaze = new byte[1000000];
                        is.read(decompressedMaze);
                        Maze maze = new Maze(decompressedMaze);
                        setMaze(maze);
                    } catch (Exception var10) {
                        Exception e = var10;
                        e.printStackTrace();
                    }

                }
            });
            client.communicateWithServer();
        } catch (UnknownHostException var1) {
            UnknownHostException e = var1;
            e.printStackTrace();
        }
    }

    private void mazeSolvingByServer(){
        try {
            Client client = new Client(InetAddress.getLocalHost(), 5401, new IClientStrategy() {
                @Override
                public void clientStrategy(InputStream inFromServer, OutputStream outToServer) {
                    try {
                        ObjectOutputStream toServer = new ObjectOutputStream(outToServer);
                        ObjectInputStream fromServer = new ObjectInputStream(inFromServer);
                        toServer.flush();
                        toServer.writeObject(maze);
                        toServer.flush();
                        Solution mazeSolution = (Solution)fromServer.readObject();
                        solution = mazeSolution;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            client.communicateWithServer();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void generateMaze(int row, int col) {
        mazeGeneratingByServer(row, col);
        map = maze.getMaze();
        setPlayerRowIndex(maze.getStartPosition().getRowIndex());
        setPlayerColIndex(maze.getStartPosition().getColumnIndex());
        setGoalRowIndex(maze.getGoalPosition().getRowIndex());
        setGoalColIndex(maze.getGoalPosition().getColumnIndex());
        mazeExist = true;
        setChanged();
        notifyObservers("generated");
    }

    @Override
    public void solveMaze(){
        if(mazeExist){
            mazeSolvingByServer();
            setChanged();
            notifyObservers("solved");}
    }

    @Override
    public void stopServers() {
        if(serversOn){
            generatorServer.stop();
            solverServer.stop();
        }
    }

    @Override
    public Maze getGame() {
        return maze;
    }

    @Override
    public int getPlayerRowIndex() {
        return this.playerRowIndex;
    }

    @Override
    public int getPlayerColIndex() {
        return this.playerColIndex;
    }

    @Override
    public void saveMaze(File saveFile) {
        File endFile = new File(saveFile.getPath());
        try {
            endFile.createNewFile();
            StringBuilder builder = new StringBuilder();
            builder.append(playerRowIndex+"\n");
            builder.append(playerColIndex+"\n");
            builder.append(goalRowIndex+"\n");
            builder.append(goalColIndex+"\n");
            builder.append(map.length+"\n");
            builder.append(map[0].length+"\n");

            for(int i = 0; i < map.length; i++)
            {
                for(int j = 0; j < map[0].length; j++)
                {
                    builder.append(map[i][j]+"");
                    if(j < map[0].length - 1)
                        builder.append(",");
                }
                builder.append("\n");
            }
            BufferedWriter writer = new BufferedWriter(new FileWriter(saveFile.getPath()));
            writer.write(builder.toString());
            writer.close();
        }catch (IOException e){
            e.printStackTrace();
        }
    }


    @Override
    public int[][] getMaze() {
        return this.map;
    }

    @Override
    public Solution getSolution() {
        return this.solution;
    }

    @Override
    public void movePlayer(String direction) {
        int[][] matrix = maze.getMaze(); // מקבלת את מבנה המבוך
        switch (direction) {
            case "UP":
                if (playerRowIndex >= 1 && matrix[playerRowIndex - 1][playerColIndex] != 1)
                    playerRowIndex--;
                break;
            case "DOWN":
                if (playerRowIndex + 1 < matrix.length && matrix[playerRowIndex + 1][playerColIndex] != 1)
                    playerRowIndex++;
                break;
            case "RIGHT":
                if (playerColIndex + 1 < matrix[0].length && matrix[playerRowIndex][playerColIndex + 1] != 1)
                    playerColIndex++;
                break;
            case "LEFT":
                if (playerColIndex >= 1 && matrix[playerRowIndex][playerColIndex - 1] != 1)
                    playerColIndex--;
                break;
            case "UP_LEFT":
                if (playerColIndex >= 1 && playerRowIndex >= 1 && matrix[playerRowIndex - 1][playerColIndex - 1] != 1) {
                    if ((matrix[playerRowIndex][playerColIndex - 1] != 1) || (matrix[playerRowIndex - 1][playerColIndex] != 1)) {
                        playerColIndex--;
                        playerRowIndex--;
                    }
                }
                break;
            case "UP_RIGHT":
                if (playerColIndex + 1 < matrix[0].length && playerRowIndex >= 1 && matrix[playerRowIndex - 1][playerColIndex + 1] != 1) {
                    if ((matrix[playerRowIndex][playerColIndex + 1] != 1) || (matrix[playerRowIndex - 1][playerColIndex] != 1)) {
                        playerColIndex++;
                        playerRowIndex--;
                    }
                }
                break;
            case "DOWN_LEFT":
                if (playerColIndex >= 1 && playerRowIndex + 1 < matrix.length && matrix[playerRowIndex + 1][playerColIndex - 1] != 1) {
                    if ((matrix[playerRowIndex][playerColIndex - 1] != 1) || (matrix[playerRowIndex + 1][playerColIndex] != 1)) {
                        playerColIndex--;
                        playerRowIndex++;
                    }
                }
                break;
            case "DOWN_RIGHT":
                if (playerColIndex + 1 < matrix[0].length && playerRowIndex + 1 < matrix.length && matrix[playerRowIndex + 1][playerColIndex + 1] != 1) {
                    if ((matrix[playerRowIndex][playerColIndex + 1] != 1) || (matrix[playerRowIndex + 1][playerColIndex] != 1)) {
                        playerColIndex++;
                        playerRowIndex++;
                    }
                }
                break;
        }

        setChanged();
        notifyObservers("playerMove");
    }

    private void setMaze(Maze maze){
        this.maze = maze;
    }

    public void setPlayerRowIndex(int playerRowIndex) {
        this.playerRowIndex = playerRowIndex;
    }

    public void setPlayerColIndex(int playerColIndex) {
        this.playerColIndex = playerColIndex;
    }

    public void setGoalRowIndex(int goalRowIndex) {
        this.goalRowIndex = goalRowIndex;
    }

    public void setGoalColIndex(int goalColIndex) {
        this.goalColIndex = goalColIndex;
    }
}

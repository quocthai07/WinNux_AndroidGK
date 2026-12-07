package com.example.kiemtra.caro;

public class CaroGame {
    public static final int SIDE = 3;
    private int turn;
    private final int[][] game;

    public CaroGame() {
        game = new int[SIDE][SIDE];
    }
    public void resetGame(){
        for(int row = 0; row < SIDE; row++){
            for(int col = 0; col < SIDE; col++){
                game[row][col] = 0;
            }
        }
        turn = 1;
    }
    public int play(int row, int col){
        int currentTurn = turn;
        if(row >= 0 && col >= 0 && row < SIDE && col < SIDE && game[row][col] == 0){
            game[row][col] = turn;
            if(turn == 1){
                turn = 2;
            }else{
                turn = 1;
            }
            return currentTurn;
        }else{
            return 0;
        }
    }

    public boolean cannotPlay(){
        boolean result = true;
        for(int row = 0; row < SIDE; row++){
            for(int col = 0; col < SIDE; col++){
                if(game[row][col] == 0){
                    return false;
                }
            }
        }
        return result;
    }

    protected int checkRow() {
        for (int row = 0; row < SIDE; row++) {
            if (game[row][0] != 0 && game[row][0] == game[row][1] && game[row][1] == game[row][2]) {
                return game[row][0];
            }
        }
        return 0;
    }

    protected int checkCol() {
        for (int col = 0; col < SIDE; col++) {
            if (game[0][col] != 0 && game[0][col] == game[1][col] && game[1][col] == game[2][col]) {
                return game[0][col];
            }
        }
        return 0;
    }

    protected int checkDiagonal(){
        if (game[0][0] != 0 && game[0][0] == game[1][1] && game[1][1] == game[2][2]) {
            return game[0][0];
        }
        if (game[0][2] != 0 && game[0][2] == game[1][1] && game[1][1] == game[2][0]) {
            return game[0][2];
        }
        return 0;
    }

    public int whoWon(){
        int rows = checkRow();
        if(rows > 0){
            return rows;
        }
        int cols = checkCol();
        if(cols > 0){
            return cols;
        }
        int diagonal = checkDiagonal();
        return Math.max(diagonal, 0);
    }

    public boolean isGameOver(){
        return cannotPlay() || whoWon() > 0;
    }

    public String result(){
        if(whoWon() > 0){
            return "Player " + whoWon() + " won";
        }else if(cannotPlay()){
            return "Tie Game";
        }else{
            return "PLAY!";
        }
    }
}

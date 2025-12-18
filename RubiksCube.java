package rubikscube;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class RubiksCube {
    static final int ROW = 3;
    static final int COLUMNS = 3;

    private char[][] up = new char[ROW][COLUMNS];
    private char[][] left = new char[ROW][COLUMNS];
    private char[][] front = new char[ROW][COLUMNS];
    private char[][] right = new char[ROW][COLUMNS];
    private char[][] back = new char[ROW][COLUMNS];
    private char[][] down = new char[ROW][COLUMNS];

    /**
     * default constructor
     * Creates a Rubik's Cube in an initial state:
     *    OOO
     *    OOO
     *    OOO
     * GGGWWWBBBYYY
     * GGGWWWBBBYYY
     * GGGWWWBBBYYY
     *    RRR
     *    RRR
     *    RRR
     */
    public RubiksCube() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                up[i][j] = 'O';
                left[i][j] = 'G';
                front[i][j] = 'W';
                right[i][j] = 'B';
                back[i][j] = 'Y';
                down[i][j] = 'R';
            }
        }
    }

    /**
     * @param fileName
     * @throws IOException
     * @throws IncorrectFormatException
     * Creates a Rubik's Cube from the description in fileName
     */
    public RubiksCube(String fileName) throws IOException, IncorrectFormatException {
        File myObj = new File(fileName);
        int currentRow = 0;

        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNextLine()) {
                String line = myReader.nextLine();

                if (currentRow <= 2) {  // UP face
                    if (line.length() != 6) {
                        throw new IncorrectFormatException("UP face row length incorrect");
                    }
                    for (int j = 3; j < 6; j++) {
                        up[currentRow][j - 3] = line.charAt(j);
                    }

                } else if (currentRow <= 5) {  // MIDDLE faces
                    if (line.length() != 12) {
                        throw new IncorrectFormatException("Middle row length incorrect");
                    }
                    int row = currentRow - 3;
                    for (int j = 0; j < 3; j++)   left[row][j]  = line.charAt(j);
                    for (int j = 3; j < 6; j++)  front[row][j - 3] = line.charAt(j);
                    for (int j = 6; j < 9; j++)  right[row][j - 6] = line.charAt(j);
                    for (int j = 9; j < 12; j++) back[row][j - 9]  = line.charAt(j);

                } else if (currentRow <= 8) {  // DOWN face
                    if (line.length() != 6) {
                        throw new IncorrectFormatException("DOWN face row length incorrect");
                    }
                    int row = currentRow - 6;
                    for (int j = 3; j < 6; j++) {
                        down[row][j - 3] = line.charAt(j);
                    }

                } else {
                    throw new IncorrectFormatException("File has too many rows");
                }

                currentRow++;
            }
        }

        if (currentRow != 9) {
            throw new IncorrectFormatException("File does not have exactly 9 rows");
        }
    }

    public RubiksCube(RubiksCube other) {
        // Copy UP
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.up[i][j] = other.up[i][j];
            }
        }

        // Copy LEFT
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.left[i][j] = other.left[i][j];
            }
        }

        // Copy FRONT
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.front[i][j] = other.front[i][j];
            }
        }

        // Copy RIGHT
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.right[i][j] = other.right[i][j];
            }
        }

        // Copy BACK
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.back[i][j] = other.back[i][j];
            }
        }

        // Copy DOWN
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.down[i][j] = other.down[i][j];
            }
        }
    }

    public RubiksCube clone() {
        return new RubiksCube(this);
    }

    public String encode() {
        StringBuilder sb = new StringBuilder(54);

        // UP
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(up[i][j]);

        // LEFT
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(left[i][j]);

        // FRONT
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(front[i][j]);

        // RIGHT
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(right[i][j]);

        // BACK
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(back[i][j]);

        // DOWN
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                sb.append(down[i][j]);

        return sb.toString();
    }


    /**
     * @param moves
     * Applies the sequence of moves on the Rubik's Cube
     */
    public void applyMoves(String moves) {
        for(char move : moves.toCharArray()){
            if(move == 'F'){
                char[] temp = up[2].clone();

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    up[2][2-i] = left[i][2];
                    left[i][2] = down[0][i];
                    down[0][i] = right[2-i][0];
                    right[2-i][0] = temp[2-i];
                }
                    // Rotate front face:

                //Create reference of original front face to rotate new one
                char[][] tempFront = new char[3][3];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempFront[i][j] = front[i][j];
                    }
                }

                // Now change front face rotated from tempFront
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        front[i][j] = tempFront[2-j][i];
                    }
                }


            } else if (move == 'B') {

                char[] temp = up[0].clone();

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    up[0][i] = right[i][2];
                    right[i][2] = down[2][2-i];
                    down[2][2-i] = left[2-i][0];
                    left[2-i][0] = temp[i];
                }

                //Create reference of original back face to rotate new one
                char[][] tempBack = new char[3][3];

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempBack[i][j] = back[i][j];
                    }
                }

                // Now change back face rotated from tempBack
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        back[i][j] = tempBack[2-j][i];
                    }
                }


            } else if (move == 'R') {

                char[] temp = new char[3];
                for (int i = 0; i < 3; i++) {
                    temp[i] = up[i][2];
                }

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    up[i][2] = front[i][2];
                    front[i][2] = down[i][2];
                    down[i][2] = back[2-i][0];
                    back[2-i][0] = temp[i];
                }

                //Create reference of original Right face to rotate new one
                char[][] tempRight = new char[3][3];

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempRight[i][j] = right[i][j];
                    }
                }

                // Now change Right face rotated from tempRight
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        right[i][j] = tempRight[2-j][i];
                    }
                }

            } else if (move == 'L') {

                char[] temp = new char[3];
                for (int i = 0; i < 3; i++) {
                    temp[i] = up[i][0];
                }

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    up[i][0] = back[2-i][2];
                    back[2-i][2] = down[i][0];
                    down[i][0] = front[i][0];
                    front[i][0] = temp[i];
                }

                //Create reference of original left face to rotate new one
                char[][] tempLeft = new char[3][3];

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempLeft[i][j] = left[i][j];
                    }
                }

                // Now change left face rotated from tempLeft
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        left[i][j] = tempLeft[2-j][i];
                    }
                }


            } else if (move == 'U') {

                char[] temp = new char[3];
                for (int i = 0; i < 3; i++) {
                    temp[i] = left[0][i];
                }

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    left[0][i] = front[0][i];
                    front[0][i] = right[0][i];
                    right[0][i] = back[0][i];
                    back[0][i] = temp[i];
                }

                //Create reference of original left face to rotate new one
                char[][] tempUp = new char[3][3];

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempUp[i][j] = up[i][j];
                    }
                }

                // Now change left face rotated from tempLeft
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        up[i][j] = tempUp[2-j][i];
                    }
                }

            } else if (move == 'D') {

                char[] temp = new char[3];
                for (int i = 0; i < 3; i++) {
                    temp[i] = right[2][i];
                }

                for (int i = 0; i < 3; i++) {
                    // Move edges
                    right[2][i] = front[2][i];
                    front[2][i] = left[2][i];
                    left[2][i] = back[2][i];
                    back[2][i] = temp[i];
                }

                //Create reference of original left face to rotate new one
                char[][] tempDown = new char[3][3];

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        tempDown[i][j] = down[i][j];
                    }
                }

                // Now change left face rotated from tempLeft
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        down[i][j] = tempDown[2-j][i];
                    }
                }
            }
        }
    }

    /**
     * returns true if the current state of the Cube is solved,
     * i.e., it is in this state:
     *    OOO
     *    OOO
     *    OOO
     * GGGWWWBBBYYY
     * GGGWWWBBBYYY
     * GGGWWWBBBYYY
     *    RRR
     *    RRR
     *    RRR
     */
    public boolean isSolved() {
        return isFaceUniform(up) &&
                isFaceUniform(left) &&
                isFaceUniform(front) &&
                isFaceUniform(right) &&
                isFaceUniform(back) &&
                isFaceUniform(down);
    }

    private boolean isFaceUniform(char[][] face) {
        char c = face[1][1]; // center color
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (face[i][j] != c) return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // UP face
        for (int i = 0; i < 3; i++) {
            sb.append("   ").append(new String(up[i])).append("\n");
        }

        // LEFT, FRONT, RIGHT, BACK in one row
        for (int i = 0; i < 3; i++) {
            sb.append(new String(left[i]))
                    .append(new String(front[i]))
                    .append(new String(right[i]))
                    .append(new String(back[i]))
                    .append("\n");
        }

        // DOWN face
        for (int i = 0; i < 3; i++) {
            sb.append("   ").append(new String(down[i])).append("\n");
        }

        return sb.toString();
    }

    /**
     *
     * @param moves
     * @return the order of the sequence of moves
     */
    public static int order(String moves) {
        RubiksCube cube = new RubiksCube();  // start solved
        int n = 1;

        cube.applyMoves(moves);

        // Repeat until cube is solved again
        while (!cube.isSolved()) {
            cube.applyMoves(moves);
            n++;
        }

        return n;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof RubiksCube)) return false;
        RubiksCube other = (RubiksCube) obj;
        return this.encode().equals(other.encode());
    }

    @Override
    public int hashCode() {
        return this.encode().hashCode();
    }


    public void applyMove(char m) {
        switch (m) {
            case 'F': applyMoves("F"); break;
            case 'B': applyMoves("B"); break;
            case 'R': applyMoves("R"); break;
            case 'L': applyMoves("L"); break;
            case 'U': applyMoves("U"); break;
            case 'D': applyMoves("D"); break;
            default: throw new IllegalArgumentException("Unknown move: " + m);
        }
    }


    /** Inverse of a single quarter turn is three same quarter turns. */
    public void unapplyMove(char m) {
        applyMove(m);
        applyMove(m);
        applyMove(m);
    }

}

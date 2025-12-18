package rubikscube;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Solver {

    private RubiksCube cube;
    private List<String> solution;

    String[] MOVES = {
            "F", "F2", "F'",
            "B", "B2", "B'",
            "R", "R2", "R'",
            "L", "L2", "L'",
            "U", "U2", "U'",
            "D", "D2", "D'",
    };

    // Encoding positions for reference:
    /* OOOOOOOOO (0-8)    - UP/TOP face
     * GGGGGGGGG (9-17)   - LEFT face
     * WWWWWWWWW (18-26)  - FRONT face (Orange center)
     * BBBBBBBBB (27-35)  - RIGHT face
     * YYYYYYYYY (36-44)  - BACK face (YELLOW center)
     * RRRRRRRRR (45-53)  - DOWN/BOTTOM face
     */


    public Solver(RubiksCube cube) {
        this.cube = cube.clone();
        this.solution = new ArrayList<>();
    }


    public String solveCFOP() {
        solution.clear();

        solveCross();

        solveOrangeCorners();

        solveMiddleEdges();

        solveRedCross();

        matchCrossColours();

        matchCorners();

        finishCube();
        while(!isOptimized()) {
            optimizeSolution();
        }

        return String.join("", solution);
    }


    private void solveCross() {
        while((!isOrangeEdgeSolved('W')) || (!isOrangeEdgeSolved('G')) || (!isOrangeEdgeSolved('B')) || (!isOrangeEdgeSolved('Y'))) {
            solveOrangeEdge('O', 'W');
            solveOrangeEdge('O', 'G');
            solveOrangeEdge('O', 'B');
            solveOrangeEdge('O', 'Y');
        }
    }


    private void solveOrangeEdge(char color1, char color2) {
        // Keep trying until this edge is solved

        while (!isOrangeEdgeSolved(color2)) {
            int[] edgePos = findEdge(color1, color2);

            if (edgePos == null) {
                break;
            }

            moveOrangeEdgeToPosition(edgePos, color2);
        }
    }

    private boolean isOrangeEdgeSolved(char sideColor) {
        String encoded = cube.encode();

        // Check based on which edge we're looking for
        switch (sideColor) {
            case 'Y': // Front-Up edge
                return encoded.charAt(1) == 'O' && encoded.charAt(37) == 'Y';
            case 'G': // Front-Left edge
                return encoded.charAt(3) == 'O' && encoded.charAt(10) == 'G';
            case 'B': // Front-Right edge
                return encoded.charAt(5) == 'O' && encoded.charAt(28) == 'B';
            case 'W': // Front-Down edge (bottom face)
                return encoded.charAt(7) == 'O' && encoded.charAt(19) == 'W';
            default:
                return false;
        }
    }

    private void moveOrangeEdgeToPosition(int[] edgePos, char targetColor) {
        int pos1 = edgePos[0];
        int pos2 = edgePos[1];

        // Determine which face the edge is on
        EdgeLocation location = getEdgeLocation(pos1, pos2);

        switch (location) {
            case UP_LAYER:
                moveFromUpLayer(pos1, pos2);
                break;
            case MIDDLE_LAYER:
                moveMiddleEdgeToBottom(pos1, pos2);
                break;
            case DOWN_LAYER:
                solveFromDownLayer(pos1, pos2, targetColor);
                break;
            default:
                System.out.println("Unknown edge location");
        }
    }

    private void moveFromUpLayer(int pos1, int pos2) {
        if (pos1 == 1 || pos2 == 1) {
            applyAlgorithm("B2");
        } else if (pos1 == 3 || pos2 == 3) {
            applyAlgorithm("L2");
        } else if (pos1 == 5 || pos2 == 5) {
            applyAlgorithm("R2");
        } else if (pos1 == 7 || pos2 == 7) {
            applyAlgorithm("F2");
        } else if (pos1 == 10 || pos2 == 10) {
            applyAlgorithm("L2");
        } else if (pos1 == 19 || pos2 == 19) {
            applyAlgorithm("F2");
        } else if (pos1 == 28 || pos2 == 28) {
            applyAlgorithm("R2");
        } else if (pos1 == 37 || pos2 == 37) {
            applyAlgorithm("B2");
        }
    }

    private void solveFromDownLayer(int pos1, int pos2, char targetColor) {

        String encoded = cube.encode();

        if ((pos1 == 46 || pos2 == 46) && (encoded.charAt(pos1) == 'W' || encoded.charAt(pos2) == 'W')) {
            if (!isEdgeAlignedWithCenterBottom(targetColor)) {
                applyAlgorithm("F' U' R U");
            } else {
                applyAlgorithm("F2");
            }
        } else if((pos1 == 48 || pos2 == 48) && (encoded.charAt(pos1) == 'G' || encoded.charAt(pos2) == 'G')) {
            if (!isEdgeAlignedWithCenterBottom(targetColor)) {
                applyAlgorithm("L' U' F U");
            } else {
                applyAlgorithm("L2");
            }
        } else if ((pos1 == 50 || pos2 == 50) && (encoded.charAt(pos1) == 'B' || encoded.charAt(pos2) == 'B')) {
            if (!isEdgeAlignedWithCenterBottom(targetColor)) {
                applyAlgorithm("R' U' B U");
            } else {
                applyAlgorithm("R2");
            }
        } else if ((pos1 == 52 || pos2 == 52) && (encoded.charAt(pos1) == 'Y' || encoded.charAt(pos2) == 'Y')) {
            if (!isEdgeAlignedWithCenterBottom(targetColor)) {
                applyAlgorithm("B' U' L U");
            } else {
                applyAlgorithm("B2");
            }
        } else {
            applyAlgorithm("D");
        }

    }


    private void moveMiddleEdgeToBottom(int pos1, int pos2) {
        if (pos1 == 12 || pos2 == 12) {
            applyAlgorithm("L' D");
        } else if (pos1 == 14 || pos2 == 14) {
            applyAlgorithm("F' D");
        } else if (pos1 == 23 || pos2 == 23) {
            applyAlgorithm("R' D");
        } else if (pos1 == 32 || pos2 == 32) {
            applyAlgorithm("B' D");
        }
    }


    private boolean isEdgeAlignedWithCenterBottom(char targetColor) {
        String encoded = cube.encode();

        switch (targetColor) {
            case 'W': return encoded.charAt(25) == 'W';
            case 'B': return encoded.charAt(34) == 'B';
            case 'Y': return encoded.charAt(43) == 'Y';
            case 'G': return encoded.charAt(16) == 'G';
            default: return false;
        }
    }

    private EdgeLocation getEdgeLocation(int pos1, int pos2) {
        // Up layer: positions 0-8, and top edges of side faces
        if ((pos1 <= 8 || pos2 <= 8) ||
                pos1 == 10 || pos2 == 10 || pos1 == 19 || pos2 == 19 ||
                pos1 == 28 || pos2 == 28 || pos1 == 37 || pos2 == 37) {
            return EdgeLocation.UP_LAYER;
        }

        // Down layer: positions 45-53, and bottom edges of side faces
        if ((pos1 >= 45 || pos2 >= 45) ||
                pos1 == 16 || pos2 == 16 || pos1 == 25 || pos2 == 25 ||
                pos1 == 34 || pos2 == 34 || pos1 == 43 || pos2 == 43) {
            return EdgeLocation.DOWN_LAYER;
        }

        return EdgeLocation.MIDDLE_LAYER;
    }

    enum EdgeLocation {
        UP_LAYER,
        MIDDLE_LAYER,
        DOWN_LAYER
    }
    /*------------------------------------------------------------*/
    /*----------------------SOLVE CORNERS------------------------ */
    /*------------------------------------------------------------*/

    private void solveOrangeCorners() {
        while((!isFirstLayerCornerSolved('G', 'Y')) || (!isFirstLayerCornerSolved('B', 'Y')) || (!isFirstLayerCornerSolved('G', 'W')) || (!isFirstLayerCornerSolved('G', 'Y'))) {
            solveOrangeCorner('O', 'G', 'Y');
            solveOrangeCorner('O', 'B', 'Y');
            solveOrangeCorner('O', 'G', 'W');
            solveOrangeCorner('O', 'B', 'W');
        }
    }

    private void solveOrangeCorner(char color1, char color2, char color3) {
        while (!isFirstLayerCornerSolved(color2, color3)) {
            int[] cornerPos = findCorner(color1, color2, color3);

            if (cornerPos == null) {
                break;
            }

            // Use if-else to handle different corners
            if (color2 == 'G' && color3 == 'Y') {
                // Handle Orange-Green-Yellow corner
                moveOrangeCornerToPosition(cornerPos, 'G', 'Y');
            } else if (color2 == 'B' && color3 == 'Y') {
                // Handle Orange-Blue-Yellow corner
                moveOrangeCornerToPosition(cornerPos, 'B', 'Y');
            } else if (color2 == 'G' && color3 == 'W') {
                // Handle Orange-Green-White corner
                moveOrangeCornerToPosition(cornerPos, 'G', 'W');
            } else if (color2 == 'B' && color3 == 'W') {
                // Handle Orange-Blue-White corner
                moveOrangeCornerToPosition(cornerPos, 'B', 'W');
            }
        }
    }

    private void moveOrangeCornerToPosition(int[] cornerPos, char color1, char color2) {
        int pos1 = cornerPos[0];
        int pos2 = cornerPos[1];
        int pos3 = cornerPos[2];

        // Determine which face the edge is on
        CornerLocation location = getCornerLocation(pos1, pos2, pos3);

        switch (location) {
            case TOP_CORNER:
                moveCornerToBottomLayer(pos1, pos2, pos3);
                break;
            case BOTTOM_CORNER:
                solveCornerFromBottom(pos1, pos2, pos3, color1, color2);
                break;
            default:
                System.out.println("Unknown edge location");
        }
    }

    private CornerLocation getCornerLocation(int pos1, int pos2, int pos3) {
        // Top layer corners: one position is on the up face (0-8)
        if (pos1 <= 8 || pos2 <= 8 || pos3 <= 8) {
            return CornerLocation.TOP_CORNER;
        }

        // Bottom layer corners: one position is on the down face (45-53)
        if (pos1 >= 45 || pos2 >= 45 || pos3 >= 45) {
            return CornerLocation.BOTTOM_CORNER;
        }

        // This should never happen on a valid cube
        throw new IllegalStateException("Corner not in top or bottom layer!");
    }


    private void moveCornerToBottomLayer(int pos1, int pos2, int pos3){
        if((pos1 == 0) || (pos2 == 0) || (pos3 == 0)){
            applyAlgorithm("B D B' D'");
        } else if ((pos1 == 2) || (pos2 == 2) || (pos3 == 2)){
            applyAlgorithm("R D R' D'");
        } else if ((pos1 == 6) || (pos2 == 6) || (pos3 == 6)){
            applyAlgorithm("L D L' D'");
        } else if ((pos1 == 8) || (pos2 == 8) || (pos3 == 8)){
            applyAlgorithm("F D F' D'");
        }
    }

    private void solveCornerFromBottom(int pos1, int pos2, int pos3, char color1, char color2){
        String encoded = cube.encode();

        if ((pos1 == 15 || pos2 == 15 || pos3 == 15) && (encoded.charAt(pos1) == 'G' || encoded.charAt(pos2) == 'G' || encoded.charAt(pos3) == 'G') && (encoded.charAt(pos1) == 'Y' || encoded.charAt(pos2) == 'Y' || encoded.charAt(pos3) == 'Y')) {
            while (!isFirstLayerCornerSolved(color1, color2)) {
                applyAlgorithm("B D B' D'");
            }
        } else if ((pos1 == 17 || pos2 == 17 || pos3 == 17) && (encoded.charAt(pos1) == 'G' || encoded.charAt(pos2) == 'G' || encoded.charAt(pos3) == 'G') && (encoded.charAt(pos1) == 'W' || encoded.charAt(pos2) == 'W' || encoded.charAt(pos3) == 'W')) {
            while (!isFirstLayerCornerSolved(color1, color2)) {
                applyAlgorithm("L D L' D'");
            }
        } else if ((pos1 == 26 || pos2 == 26 || pos3 == 26) && (encoded.charAt(pos1) == 'W' || encoded.charAt(pos2) == 'W' || encoded.charAt(pos3) == 'W') && (encoded.charAt(pos1) == 'B' || encoded.charAt(pos2) == 'B' || encoded.charAt(pos3) == 'B')) {
            while (!isFirstLayerCornerSolved(color1, color2)) {
                applyAlgorithm("F D F' D'");
            }
        } else if ((pos1 == 35 || pos2 == 35 || pos3 == 35) && (encoded.charAt(pos1) == 'Y' || encoded.charAt(pos2) == 'Y' || encoded.charAt(pos3) == 'Y') && (encoded.charAt(pos1) == 'B' || encoded.charAt(pos2) == 'B' || encoded.charAt(pos3) == 'B')) {
            while (!isFirstLayerCornerSolved(color1, color2)) {
                applyAlgorithm("R D R' D'");
            }
        } else {
            applyAlgorithm("D");
        }
    }


    private boolean isFirstLayerCornerSolved(char color2, char color3) {
        String encoded = cube.encode();

        if ((color2 == 'G' && color3 == 'Y') || (color2 == 'Y' && color3 == 'G')) {
            return encoded.charAt(0) == 'O' &&
                    encoded.charAt(9) == 'G' &&
                    encoded.charAt(38) == 'Y';

        } else if ((color2 == 'B' && color3 == 'Y') || (color2 == 'Y' && color3 == 'B')) {
            return encoded.charAt(2) == 'O' &&
                    encoded.charAt(29) == 'B' &&
                    encoded.charAt(36) == 'Y';

        } else if ((color2 == 'G' && color3 == 'W') || (color2 == 'W' && color3 == 'G')) {
            return encoded.charAt(6) == 'O' &&
                    encoded.charAt(11) == 'G' &&
                    encoded.charAt(18) == 'W';

        } else if ((color2 == 'B' && color3 == 'W') || (color2 == 'W' && color3 == 'B')) {
            return encoded.charAt(8) == 'O' &&
                    encoded.charAt(20) == 'W' &&
                    encoded.charAt(27) == 'B';
        }

        return false;
    }

    enum CornerLocation {
        TOP_CORNER,
        BOTTOM_CORNER,
    }

    /*-------------------------------------------------------------------------------------*/
    /*------------------------SOLVE MIDDLE EDGES-------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void solveMiddleEdges() {
        while((!isMiddleEdgeSolved('Y', 'G')) || (!isMiddleEdgeSolved('G','W')) || (!isMiddleEdgeSolved('W', 'B')) || (!isMiddleEdgeSolved('B', 'Y'))) {
            solveMiddleEdge('G', 'Y');
            solveMiddleEdge('B', 'Y');
            solveMiddleEdge('G', 'W');
            solveMiddleEdge('B', 'W');
        }
    }

    private void solveMiddleEdge(char color1, char color2) {

        while (!isMiddleEdgeSolved(color1, color2)) {
            int[] edgePos = findEdge(color1, color2);

            if (edgePos == null) {
                break;
            }

            moveMiddleEdgeToPosition(edgePos, color1, color2);
        }
    }

    private boolean isMiddleEdgeSolved(char color1, char color2) {
        String encoded = cube.encode();

        if ((color1 == 'G' && color2 == 'Y') || (color1 == 'Y' && color2 == 'G')) {
            return encoded.charAt(12) == 'G' &&
                    encoded.charAt(41) == 'Y';

        } else if ((color1 == 'B' && color2 == 'Y') || (color1 == 'Y' && color2 == 'B')) {
            return encoded.charAt(32) == 'B' &&
                    encoded.charAt(39) == 'Y';

        } else if ((color1 == 'G' && color2 == 'W') || (color1 == 'W' && color2 == 'G')) {
            return encoded.charAt(14) == 'G' &&
                    encoded.charAt(21) == 'W';

        } else if ((color1 == 'B' && color2 == 'W') || (color1 == 'W' && color2 == 'B')) {
            return encoded.charAt(23) == 'W' &&
                    encoded.charAt(30) == 'B';
        }

        return false;
    }

    private void moveMiddleEdgeToPosition(int[] edgePos, char color1, char color2) {
        int pos1 = edgePos[0];
        int pos2 = edgePos[1];

        // Determine which face the edge is on
        EdgeLocation location = getEdgeLocation(pos1, pos2);

        switch (location) {
            case MIDDLE_LAYER:
                moveMiddleEdgeOut(pos1, pos2);
                break;
            case DOWN_LAYER:
                insertMiddleEdge(pos1, pos2, color1, color2);
                break;
            default:
        }
    }

    private void moveMiddleEdgeOut(int pos1, int pos2) {
        if (pos1 == 12 || pos2 == 12) {
            applyAlgorithm("D B D B' D' L' D' L");
        } else if (pos1 == 14 || pos2 == 14) {
            applyAlgorithm("D L D L' D' F' D' F");
        } else if (pos1 == 23 || pos2 == 23) {
            applyAlgorithm("D F D F' D' R' D' R");
        } else if (pos1 == 32 || pos2 == 32) {
            applyAlgorithm("D R D R' D' B' D' B");
        }
    }

    private void insertMiddleEdge(int pos1, int pos2, char color1, char color2){
        String encoded = cube.encode();

        if ((pos1 == 46 || pos2 == 46) && (encoded.charAt(pos1) == 'B' || encoded.charAt(pos2) == 'B') && (encoded.charAt(pos2) == 'W' || encoded.charAt(pos1) == 'W')) {
            if(!isMiddleEdgeSolved(color1, color2)) {
                if (encoded.charAt(46) == 'W') {
                    applyAlgorithm("D2 F D F' D' R' D' R");
                } else {
                    applyAlgorithm("D' R' D' R D F D F'");
                }
            }
        } else if((pos1 == 48 || pos2 == 48) && (encoded.charAt(pos1) == 'G' || encoded.charAt(pos2) == 'G') && (encoded.charAt(pos2) == 'W' || encoded.charAt(pos1) == 'W')) {
            if(!isMiddleEdgeSolved(color1, color2)) {
                if (encoded.charAt(48) == 'W') {
                    applyAlgorithm("D' F' D' F D L D L'");
                } else {
                    applyAlgorithm("D2 L D L' D' F' D' F");
                }
            }
        } else if ((pos1 == 50 || pos2 == 50) && (encoded.charAt(pos1) == 'B' || encoded.charAt(pos2) == 'B') && (encoded.charAt(pos2) == 'Y' || encoded.charAt(pos1) == 'Y')) {
            if(!isMiddleEdgeSolved(color1, color2)) {
                if (encoded.charAt(50) == 'B') {
                    applyAlgorithm("D2 R D R' D' B' D' B");
                } else {
                    applyAlgorithm("D' B' D' B D R D R'");
                }
            }
        } else if ((pos1 == 52 || pos2 == 52) && (encoded.charAt(pos1) == 'Y' || encoded.charAt(pos2) == 'Y') && (encoded.charAt(pos2) == 'G' || encoded.charAt(pos1) == 'G')) {
            if(!isMiddleEdgeSolved(color1, color2)) {
                if (encoded.charAt(52) == 'Y') {
                    applyAlgorithm("D2 B D B' D' L' D' L");
                } else {
                    applyAlgorithm("D' L' D' L D B D B'");
                }
            }
        } else {
            applyAlgorithm("D");
        }
    }


    /*-------------------------------------------------------------------------------------*/
    /*------------------------SOLVE RED CROSS----------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void solveRedCross() {
        while(!isRedCrossSolved()) {
          solveRedCrossPieces();
        }
    }

    private void solveRedCrossPieces() {

        while (!isRedCrossSolved()) {
            for (int i = 0; i < 4; i++) {
                String encoded = cube.encode();
                if((encoded.charAt(46) == 'R' && encoded.charAt(49) == 'R' && encoded.charAt(52) == 'R')){
                    break;
                }
                applyAlgorithm("F L D L' D' F'");
            }
            if(!isRedCrossSolved()){
                applyAlgorithm("D");
            }
        }
    }

    private boolean isRedCrossSolved() {
        String encoded = cube.encode();

        return encoded.charAt(46) == 'R' && encoded.charAt(48) == 'R'
                && encoded.charAt(49) == 'R' && encoded.charAt(50) == 'R' &&
                encoded.charAt(52) == 'R';

    }

    /*-------------------------------------------------------------------------------------*/
    /*------------------------MATCH CROSS COLOURS------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void matchCrossColours() {
        while(!crossColorsMatched()) {
            solveCrossColors();
        }
    }

    private void solveCrossColors() {

        while (!crossColorsMatched()) {
            String encoded = cube.encode();
            int numSolved = numCrossColorsSolved();

            while(numSolved < 2){
                applyAlgorithm("D");
                numSolved = numCrossColorsSolved();
            }

            if(numSolved == 4) {
                break;
            }

            if((encoded.charAt(25) == 'W' && encoded.charAt(16) == 'G')){
                applyAlgorithm("F D F' D F D' D' F'");
            } else if ((encoded.charAt(25) == 'W' && encoded.charAt(34) == 'B')){
                applyAlgorithm("R D R' D R D' D' R'");
            } else if ((encoded.charAt(34) == 'B' && encoded.charAt(43) == 'Y')){
                applyAlgorithm("B D B' D B D' D' B'");
            } else if ((encoded.charAt(43) == 'Y' && encoded.charAt(16) == 'G')){
                applyAlgorithm("L D L' D L D' D' L'");
            } else { // they're opposite so just do a random side doesn't matter
                applyAlgorithm("L D L' D L D' D' L'");
            }
        }
    }

    private boolean crossColorsMatched() {
        String encoded = cube.encode();

        return encoded.charAt(25) == 'W' && encoded.charAt(16) == 'G'
                && encoded.charAt(34) == 'B' && encoded.charAt(43) == 'Y';

    }

    private int numCrossColorsSolved() {
        String encoded = cube.encode();

        int num = 0;

        if(encoded.charAt(25) == 'W'){
            num++;
        }
        if(encoded.charAt(16) == 'G'){
            num++;
        }
        if(encoded.charAt(34) == 'B'){
            num++;
        }
        if(encoded.charAt(43) == 'Y'){
            num++;
        }

        return num;
    }



    /*-------------------------------------------------------------------------------------*/
    /*------------------------MATCH CORNERS------------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void matchCorners() {
        while(!cornersMatched()) {
            solveCorners();
        }
    }

    private void solveCorners() {

        while (!cornersMatched()) {
            String encoded = cube.encode();
            int numSolved = numCornersMatched();

            if(numSolved == 4) {
                break;
            }

            if((encoded.charAt(33) == 'B' || encoded.charAt(26) == 'B' || encoded.charAt(47) == 'B') && (encoded.charAt(33) == 'W' || encoded.charAt(26) == 'W' || encoded.charAt(47) == 'W')) {
                applyAlgorithm("D F D' B' D F' D' B");
            }
            if((encoded.charAt(17) == 'G' || encoded.charAt(24) == 'G' || encoded.charAt(45) == 'G') && (encoded.charAt(17) == 'W' || encoded.charAt(24) == 'W' || encoded.charAt(45) == 'W')) {
                applyAlgorithm("D L D' R' D L' D' R");
            }
            if((encoded.charAt(15) == 'G' || encoded.charAt(44) == 'G' || encoded.charAt(51) == 'G') && (encoded.charAt(15) == 'Y' || encoded.charAt(44) == 'Y' || encoded.charAt(51) == 'Y')) {
                applyAlgorithm("D B D' F' D B' D' F");
            }
            if((encoded.charAt(35) == 'B' || encoded.charAt(42) == 'B' || encoded.charAt(53) == 'B') && (encoded.charAt(35) == 'Y' || encoded.charAt(42) == 'Y' || encoded.charAt(53) == 'Y')) {
                applyAlgorithm("D R D' L' D R' D' L");
            } else { // do a random side doesn't matter
                applyAlgorithm("D R D' L' D R' D' L");
            }
        }
    }

    private boolean cornersMatched() {
        if(numCornersMatched() == 4){
            return true;
        }
        return false;
    }

    private int numCornersMatched() {
        String encoded = cube.encode();

        int num = 0;

        if((encoded.charAt(33) == 'B' || encoded.charAt(26) == 'B' || encoded.charAt(47) == 'B') && (encoded.charAt(33) == 'W' || encoded.charAt(26) == 'W' || encoded.charAt(47) == 'W')) {
            num++;
        }
        if((encoded.charAt(17) == 'G' || encoded.charAt(24) == 'G' || encoded.charAt(45) == 'G') && (encoded.charAt(17) == 'W' || encoded.charAt(24) == 'W' || encoded.charAt(45) == 'W')) {
            num++;
        }
        if((encoded.charAt(15) == 'G' || encoded.charAt(44) == 'G' || encoded.charAt(51) == 'G') && (encoded.charAt(15) == 'Y' || encoded.charAt(44) == 'Y' || encoded.charAt(51) == 'Y')) {
            num++;
        }
        if((encoded.charAt(35) == 'B' || encoded.charAt(42) == 'B' || encoded.charAt(53) == 'B') && (encoded.charAt(35) == 'R' || encoded.charAt(42) == 'R' || encoded.charAt(53) == 'R')) {
            num++;
        }

        return num;
    }



    /*-------------------------------------------------------------------------------------*/
    /*------------------------FINISH CUBE--------------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void finishCube() {
        while(!cube.isSolved()) {
            solveTheCube();
        }
    }

    private void solveTheCube() {

        while (!cube.isSolved()) {
            while(!isCornerSolved()){
                applyAlgorithm("R U R' U'");
            }
            applyAlgorithm("D");
        }
    }


    private boolean isCornerSolved(){
        String encoded = cube.encode();

        return encoded.charAt(47) == 'R';
    }

    /*-------------------------------------------------------------------------------------*/
    /*------------------------HELPER METHODS-----------------------------------------------*/
    /*-------------------------------------------------------------------------------------*/

    private void applyAlgorithm(String algorithm) {
        String[] moves = algorithm.split(" ");
        for (String move : moves) {
            applyMove(move);
            expandAndAdd(move);
        }
    }

    private void expandAndAdd(String move) {
        char face = move.charAt(0);

        if (move.endsWith("2")) {
            solution.add(String.valueOf(face));
            solution.add(String.valueOf(face));
        } else if (move.endsWith("'")) {
            solution.add(String.valueOf(face));
            solution.add(String.valueOf(face));
            solution.add(String.valueOf(face));
        } else {
            solution.add(String.valueOf(face));
        }
    }

    private void applyMove(String move) {
        if (move.endsWith("2")) {
            // Quarter turn twice
            char face = move.charAt(0);
            cube.applyMove(face);
            cube.applyMove(face);
        } else if (move.endsWith("'")) {
            // Counter-clockwise (inverse)
            char face = move.charAt(0);
            cube.unapplyMove(face);
        } else {
            // Regular clockwise quarter turn
            cube.applyMove(move.charAt(0));
        }
    }


    private int[] findEdge(char color1, char color2) {
        String encoded = cube.encode();

        // All 12 edge positions on a cube [pos1, pos2]
        int[][] edgePositions = {
                // Up face edges
                {1, 37},   // Up-Back
                {3, 10},   // Up-Left
                {5, 28},   // Up-Right
                {7, 19},   // Up-Front

                // Middle layer edges
                {12, 41},  // Left-Back
                {14, 21},  // Left-Front
                {23, 30},  // Front-Right
                {32, 39},  // Right-Back

                // Down face edges
                {43, 52},  // Back-Down
                {16, 48},  // Left-Down
                {25, 46},  // Front-Down
                {34, 50}   // Right-Down
        };

        // Search each edge position
        for (int[] edge : edgePositions) {
            char c1 = encoded.charAt(edge[0]);
            char c2 = encoded.charAt(edge[1]);

            // Check if colors match (in either order)
            if ((c1 == color1 && c2 == color2) || (c1 == color2 && c2 == color1)) {
                return edge;
            }
        }

        return null; // Edge not found
    }


    private int[] findCorner(char color1, char color2, char color3) {
        String encoded = cube.encode();

        // All 12 edge positions on a cube [pos1, pos2]
        int[][] cornerPositions = {
                // Up face corners
                {0, 9, 38},
                {2, 29, 36},
                {6, 11, 18},
                {8, 20, 27},


                // Down face corner
                {15, 44, 51},
                {17, 24, 45},
                {26, 33, 47},
                {35, 42, 53},
        };

        // Search each edge position
        // Search each corner position
        for (int[] corner : cornerPositions) {
            char c1 = encoded.charAt(corner[0]);
            char c2 = encoded.charAt(corner[1]);
            char c3 = encoded.charAt(corner[2]);

            // Check if the three colors match (in any order)
            Set<Character> cornerColors = new HashSet<>(Arrays.asList(c1, c2, c3));
            Set<Character> targetColors = new HashSet<>(Arrays.asList(color1, color2, color3));

            if (cornerColors.equals(targetColors)) {
                return corner;
            }
        }
        return null;
    }

    private void optimizeSolution() {
        int i = 0;
        while (i < solution.size()) {
            // Check if we have at least 4 moves left
            if (i + 3 < solution.size()) {
                String move = solution.get(i);

                // Check if next 3 moves are the same
                if (move.equals(solution.get(i + 1)) &&
                        move.equals(solution.get(i + 2)) &&
                        move.equals(solution.get(i + 3))) {

                    // Remove all 4 (they cancel out)
                    solution.remove(i);
                    solution.remove(i);
                    solution.remove(i);
                    solution.remove(i);
                    // Don't increment i, check same position again
                    continue;
                }
            }
            i++;
        }
    }

    private Boolean isOptimized(){
        int i = 0;
        while (i < solution.size()) {
            // Check if we have at least 4 moves left
            if (i + 3 < solution.size()) {
                String move = solution.get(i);

                // Check if next 3 moves are the same
                if (move.equals(solution.get(i + 1)) &&
                        move.equals(solution.get(i + 2)) &&
                        move.equals(solution.get(i + 3))) {

                 return false;
                }
            }
            i++;
        }
        return true;
    }








    public static void main(String[] args) throws IncorrectFormatException, IOException {

        if (args.length != 2) {
            return;
        }

        String inputFile = args[0];
        String outputFile = args[1];

        RubiksCube cube = new RubiksCube(inputFile);

        Solver solver = new Solver(cube);
        String solution = solver.solveCFOP();

        try (FileWriter writer = new FileWriter(outputFile)) {
            writer.write(solution);
        }
    }
}
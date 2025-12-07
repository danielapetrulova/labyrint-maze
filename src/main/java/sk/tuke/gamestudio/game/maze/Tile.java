package sk.tuke.gamestudio.game.maze;

public class Tile {
    private TileType type;

    public Tile(TileType type) {
        this.type = type;
    }

    public TileType getType() {
        return type;
    }

    public boolean isWall() {
        return type == TileType.WALL;
    }

    public boolean isGoal() {
        return type == TileType.END;
    }

    public String getSymbol() {
        return switch (type) {
            case WALL -> "#";
            case PATH -> " ";
            case START -> "S";
            case END -> "G";
        };
    }


}

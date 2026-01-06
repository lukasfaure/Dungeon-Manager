package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;

public final class Grid {

    private final int width;
    private final int height;
    private final Cell[][] cells; //[y] [x]

    public Grid(int width, int height){
        if (width<0 || height <0){
            throw new IllegalArgumentException("Invalid grid size" + width +"x"+"height");
        }
        this.height = height;
        this.width = width;
        this.cells = new Cell[height][width];

        for (int y = 0; y<height; y++){
            for (int x = 0; x<width; x++){
                FloorTile floor =  new FloorTile(0);
                cells[y][x] = new Cell(new Position(x,y),floor);
            }
        }
    }

    public int width(){
        return width;
    }

    public int height(){
        return height;
    }

    public boolean isInside(Position p){
        return p.x() >= 0 && p.y()>=0 && p.x() < width && p.y()<height;
    }

    public Cell cellAt(Position p){
        if (!isInside(p)){
            throw new IllegalArgumentException("Out of bounds: "+p);
        }
        return cells[p.y()][p.x()]; 
    }
    
}
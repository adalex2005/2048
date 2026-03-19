package TwentyFortyEight;

public class Cell {

    private int x;
    private int y;
    private int value;
    private boolean merged; // Flag to track if this cell was already merged in the current move

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.value = 0;
        this.merged = false;
    }

    public void place() {
        if (this.value == 0) {
            // 50% chance of a 2, 50% chance of a 4 (per assignment requirements)
            this.value = (App.random.nextFloat() < 0.5f) ? 2 : 4;
        }
    }

    /**
     * This draws the cell with optional hover effect
     */
    public void draw(App app, boolean isHovered) {
        app.stroke(156, 139, 124);
        
        // Get the correct color based on the cell value
        int[] cellColor = getCellColor();
        int[] textColor = (this.value <= 4) ? new int[]{119, 110, 101} : new int[]{249, 246, 242};
        
        // Apply hover effect if this cell is being hovered and is empty
        if (isHovered && this.isEmpty()) {
            // Lighter color for hover effect
            app.fill(232, 207, 184);
        } else {
            app.fill(cellColor[0], cellColor[1], cellColor[2]);
        }
        
        app.rect(x*App.CELLSIZE, y*App.CELLSIZE, App.CELLSIZE, App.CELLSIZE);
        
        if (this.value > 0) {
            // Special case for value 8, use the image if available
            if (this.value == 8 && app.eight != null) {
                app.image(app.eight, x*App.CELLSIZE, y*App.CELLSIZE, App.CELLSIZE, App.CELLSIZE);
            } else {
                app.fill(textColor[0], textColor[1], textColor[2]);
                
                // Adjust font size based on the number of digits
                if (this.value < 100) {
                    app.textSize(40);
                } else if (this.value < 1000) {
                    app.textSize(35);
                } else {
                    app.textSize(30);
                }
                
                // Center the text
                app.textAlign(app.CENTER, app.CENTER);
                app.text(String.valueOf(this.value), (x+0.5f)*App.CELLSIZE, (y+0.5f)*App.CELLSIZE);
            }
        }
    }
    
    /**
     * Legacy method for compatibility
     */
    public void draw(App app) {
        draw(app, false);
    }
    
    // Get the correct background color based on the value
    private int[] getCellColor() {
        if (this.value == 0) {
            return new int[]{205, 193, 180}; // Empty cell color
        }
        
        switch (this.value) {
            case 2:    return new int[]{238, 228, 218};
            case 4:    return new int[]{237, 224, 200};
            case 8:    return new int[]{242, 177, 121};
            case 16:   return new int[]{245, 149, 99};
            case 32:   return new int[]{246, 124, 95};
            case 64:   return new int[]{246, 94, 59};
            case 128:  return new int[]{237, 207, 114};
            case 256:  return new int[]{237, 204, 97};
            case 512:  return new int[]{237, 200, 80};
            case 1024: return new int[]{237, 197, 63};
            case 2048: return new int[]{237, 194, 46};
            default:   return new int[]{60, 58, 50}; // For values > 2048
        }
    }
    
    // Getters and setters
    public int getValue() {
        return value;
    }
    
    public void setValue(int value) {
        this.value = value;
    }
    
    public boolean isMerged() {
        return merged;
    }
    
    public void setMerged(boolean merged) {
        this.merged = merged;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public boolean isEmpty() {
        return value == 0;
    }
}
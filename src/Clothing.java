/**
 * A single piece of clothing that can be stored in a {@link Wardrobe}
 * and worn by an {@link Avatar}.
 */
public class Clothing {

    private String name;
    private String color;
    private int size;
    private String classification;

    /**
     * Creates a piece of clothing.
     *
     * @param name           the name of the item, for example "Jeans"
     * @param color          the color of the item
     * @param size           the size of the item
     * @param classification the kind of item, for example "top" or "shoes"
     */
    public Clothing(String name, String color, int size, String classification) {

        this.name = name;
        this.color = color;
        this.size = size;
        this.classification = classification;
    }

    /**
     * Returns the name of this item.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the color of this item.
     *
     * @return the color
     */
    public String getColor() {
        return color;
    }

    /**
     * Returns the size of this item.
     *
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the classification of this item.
     *
     * @return the classification, for example "top" or "shoes"
     */
    public String getClassification() {
        return classification;
    }

    /**
     * Changes the name of this item.
     *
     * @param name the new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Changes the color of this item.
     *
     * @param color the new color
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Changes the size of this item.
     *
     * @param size the new size
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Changes the classification of this item.
     *
     * @param classification the new classification
     */
    public void setClassification(String classification) {
        this.classification = classification;
    }

    /**
     * Returns a readable description of this item, used when the
     * wardrobe is printed.
     *
     * @return the name, color, size and classification in one line
     */
    @Override
    public String toString() {
        return name + " (" + color + ", size " + size + ", " + classification + ")";
    }

}

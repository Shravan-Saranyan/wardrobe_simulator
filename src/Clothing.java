public class Clothing {

    private String name;
    private String color;
    private int size;
    private String classification;

    //constructor
    public Clothing(String name, String color, int size, String classification) {

        this.name = name;
        this.color = color;
        this.size = size;
        this.classification = classification;
    }

    //returns name
    public String getName() {
        return name;
    }

    //returns color
    public String getColor() {
        return color;
    }

    //returns size
    public int getSize() {
        return size;
    }

    //returns classification
    public String getClassification() {
        return classification;
    }

    //sets name
    public void setName(String name) {
        this.name = name;
    }

    //sets color
    public void setColor(String Color) {
        this.color = color;
    }

    //sets Size
    public void setSize(int size) {
        this.size = size;
    }

    //sets classification
    public void setClassification(String Classification) {
        this.classification = classification;
    }

}

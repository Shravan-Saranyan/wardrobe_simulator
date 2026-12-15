public class Wardrobe {
    private final DCLinkedList selection;
    int currentPosition;

    public Wardrobe() {
        selection = new DCLinkedList();
        currentPosition = 0;
    }

    public void add(Clothing clothing) {
        selection.append(clothing);
    }

    public Clothing pickFirstOf(String classification) {
        while (true) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getClassification().equals(classification)) {
                currentPosition = 0;
                return selection.peekAt(currentPosition);
            }
            scrollForward();
        }
    }

    public Clothing pickFirst() {
        return selection.remove();
    }

    public Clothing pickSpecific(String name) {
        while (true) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getName().equals(name)) {
                currentPosition = 0;
                return selection.peekAt(currentPosition);
            }
            scrollForward();
        }
    }

    public boolean isEmpty() {
        return (selection.getSize() == 0);
    }

    public void view() {
        for (int i = 0; i < selection.getSize(); i++) {
            System.out.println(selection.peekAt(i));
        }
    }

    public void scrollBack() {
        currentPosition--;
    }

    public void scrollForward() {
        currentPosition++;
    }

}


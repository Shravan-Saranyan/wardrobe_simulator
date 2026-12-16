public class Wardrobe {
/**
 * A wardrobe that stores {@link Clothing} in a circular doubly linked list. The
 * wardrobe keeps a current position that can be scrolled forward and
 * back; scrolling past either end wraps around to the other end.
 */
    private final DCLinkedList selection;

    /** Index of the item the wardrobe is currently scrolled to. */
    int currentPosition;

    /**
     * Creates an empty wardrobe.
     */
    public Wardrobe() {
        selection = new DCLinkedList();
        currentPosition = 0;
    }

    /**
     * Adds an item to the end of the wardrobe.
     *
     * @param clothing the item to add
     */
    public void add(Clothing clothing) {
        selection.append(clothing);
    }

    /**
     * Finds the first item with the given classification, searching
     * from the current position until the end. The item
     * stays in the wardrobe. The current position is reset to the
     * start after.
     *
     * @param classification the classification to look for, for example "shoes"
     * @return the first matching item, or null if there is none
     */
    public Clothing pickFirstOf(String classification) {
        while (true) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getClassification().equals(classification)) {
                Clothing chosenClothing = selection.peekAt(currentPosition);
                currentPosition = 0;
                return chosenClothing;
            }
            else if (currentPosition >= selection.getSize()-1) {
                currentPosition = 0;
                return null;
            }
            scrollForward();
        }
    }

    /**
     * Removes the first item from the wardrobe and returns it.
     *
     * @return the item that was first, or null if the wardrobe is empty
     */
    public Clothing pickFirst() {
        return selection.remove();
    }

    /**
     * Finds the first item with the given name, searching from the
     * current position until the end. The item stays in
     * the wardrobe. The current position is reset to the start
     * afterwards.
     *
     * @param name the name to look for
     * @return the first matching item, or null if there is none
     */
    public Clothing pickSpecific(String name) {
        while (true) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getName().equals(name)) {
                Clothing chosenClothing = selection.peekAt(currentPosition);
                currentPosition = 0;
                return chosenClothing;
            }
            else if (currentPosition >= selection.getSize()-1) {
                currentPosition = 0;
                return null;
            }
            scrollForward();
        }
    }

    /**
     * Reports whether the wardrobe has no items.
     *
     * @return true if the wardrobe is empty
     */
    public boolean isEmpty() {
        return (selection.getSize() == 0);
    }

    /**
     * Prints every item in the wardrobe, one per line, in order.
     */
    public void view() {
        for (int i = 0; i < selection.getSize(); i++) {
            System.out.println(selection.peekAt(i));
        }
    }

    /**
     * Moves the current position back by one item, wrapping from the
     * first item to the last. Does nothing if the wardrobe is empty.
     */
    public void scrollBack() {
        if (currentPosition > 0) {
            currentPosition--;
        }
        else {
            currentPosition = selection.getSize()-1;
        }
    }

    /**
     * Moves the current position forward by one item, wrapping from
     * the last item to the first. Does nothing if the wardrobe is empty.
     */
    public void scrollForward() {

        if (currentPosition < selection.getSize()-1) {
            currentPosition++;
        }
        else {
            currentPosition = 0;
        }
    }

}


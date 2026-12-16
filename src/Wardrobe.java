/**
 * A wardrobe that stores {@link Clothing} in a circular doubly linked list. The
 * wardrobe keeps a current position that can be scrolled forward and
 * back; scrolling past either end wraps around to the other end.
 */
public class Wardrobe {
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
     * from the current position and wrapping around once. The item
     * stays in the wardrobe. The current position is reset to the
     * start after.
     *
     * @param classification the classification to look for, for example "shoes"
     * @return the first matching item, or null if there is none
     */
    public Clothing pickFirstOf(String classification) {
        Clothing found = null;
        for (int i = 0; i < selection.getSize() && found == null; i++) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getClassification().equals(classification)) {
                found = currentClothing;
            } else {
                scrollForward();
            }
        }
        currentPosition = 0;
        return found;
    }

    /**
     * Removes the first item from the wardrobe and returns it. The
     * current position is reset to the start afterwards.
     *
     * @return the item that was first, or null if the wardrobe is empty
     */
    public Clothing pickFirst() {
        if (isEmpty()) {
            return null;
        }
        currentPosition = 0;
        return selection.remove();
    }

    /**
     * Finds the first item with the given name, searching from the
     * current position and wrapping around once. The item stays in
     * the wardrobe. The current position is reset to the start
     * afterwards.
     *
     * @param name the name to look for
     * @return the first matching item, or null if there is none
     */
    public Clothing pickSpecific(String name) {
        Clothing found = null;
        for (int i = 0; i < selection.getSize() && found == null; i++) {
            Clothing currentClothing = selection.peekAt(currentPosition);
            if (currentClothing.getName().equals(name)) {
                found = currentClothing;
            } else {
                scrollForward();
            }
        }
        currentPosition = 0;
        return found;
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
        if (!isEmpty()) {
            currentPosition = Math.floorMod(currentPosition - 1, selection.getSize());
        }
    }

    /**
     * Moves the current position forward by one item, wrapping from
     * the last item to the first. Does nothing if the wardrobe is empty.
     */
    public void scrollForward() {
        if (!isEmpty()) {
            currentPosition = Math.floorMod(currentPosition + 1, selection.getSize());
        }
    }

}


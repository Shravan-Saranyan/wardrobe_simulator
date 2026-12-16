import java.util.NoSuchElementException;
/** Stores all Clothing objects in double circular linked list */
public class DCLinkedList {
    private Node head;
    private Node tail;
    private int size;
    /** A singular node of the linked list, with objects of {@link Clothing} and pointers in both directions */
    public static class Node {
        Clothing clothing;
        Node next;
        Node prev;
        Node(Clothing clothing) {
            this.clothing = clothing;
        }
    }
    public DCLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }
    /**
     * Adds an item to the end of the list.
     *
     * @param clothing the item to add
     */
    public void append(Clothing clothing) {
        Node newEnd = new Node(clothing);
        Node currentEnd = tail;
        if (currentEnd == null) {
            head = newEnd;
            head.prev = head;
            head.next = head;
        }
        else {
            currentEnd.next = newEnd;
            newEnd.next = head;
            newEnd.prev = currentEnd;
            head.prev = newEnd;
        }
        tail = newEnd;
        size++;
    }

    /**
     * Returns the first item without removing it.
     *
     * @return the first item
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing peek() {
        if (head != null) {
            return head.clothing;
        }
        else {
            return null;
        }
    }
    /**
     * Returns the item at the given position without removing it.
     * Because the list is circular, positions wrap around: in a list
     * of three items, index 3 is the first item again and index -1 is
     * the last item.
     *
     * @param index the position, counted from the first item
     * @return the item at that position
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing peekAt(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        Node currentNode = head;
        for (int i=0; i<index; i++) {
            currentNode = currentNode.next;
        }
        return currentNode.clothing;
    }
    /**
     * Removes and returns the first item.
     *
     * @return the item that was first
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing remove() {
        if (size <= 0) {
            return null;
        }
        Node removeNode = head;
        if (size == 1) {
            head = null;
            tail = null;
        }
        else {
            head = removeNode.next;
            tail.next = head;
            head.prev = tail;
        }
        size--;
        return removeNode.clothing;
    }
    /**
     * Removes and returns the item at the given position. Positions
     * wrap around in the same way as {@link #peekAt(int)}.
     *
     * @param index the position, counted from the first item
     * @return the item that was at that position
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing removeAt(int index) {
        if (size <= 0 || index < 0 || index >= size) {
            return null;
        }
        if (index == 0) {
            return remove();
        }
        Node prevNode = head;
        Node removeNode = head.next;
        for (int i=0; i<index-1; i++) {
            prevNode = prevNode.next;
            removeNode = removeNode.next;
        }
        prevNode.next = removeNode.next;
        removeNode.next.prev = prevNode;
        if (index == size-1) {
            tail = tail.prev;
        }
        size--;
        return removeNode.clothing;
    }

    // Added Afterward
    public int getSize() {
        return size;
    }
    /**
     * Returns the first item without removing it.
     *
     * @return the first item
     * @throws NullPointerException if the list is empty
     */
    public Clothing getHead() {
        if (head == null) {
            return null;
        }
        return head.clothing;
    }
    /**
     * Returns the last item without removing it.
     *
     * @return the last item
     * @throws NullPointerException if the list is empty
     */
    public Clothing getTail() {
        if (tail == null) {
            return null;
        }
        return tail.clothing;
    }

}

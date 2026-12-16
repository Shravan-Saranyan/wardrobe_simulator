import java.util.NoSuchElementException;

// Stores all Clothing objects in double circular linked list
public class DCLinkedList {
    private Node head;
    private Node tail;
    private int size;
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
        if (head == null) {
            head = newEnd;
            newEnd.next = newEnd;
            newEnd.prev = newEnd;
        } else {
            newEnd.prev = tail;
            newEnd.next = head;
            tail.next = newEnd;
            head.prev = newEnd;
        }
        tail = newEnd;
        size++;
    }


    /**
     * Finds the node at the given position, wrapping around the circle.
     * Walks forward or backward, whichever is shorter.
     *
     * @param index the position, counted from the first item
     * @return the node at that position
     * @throws NoSuchElementException if the list is empty
     */
    private Node nodeAt(int index) {
        if (size == 0) {
            throw new NoSuchElementException("The list is empty");
        }
        int steps = Math.floorMod(index, size);
        Node current = head;
        if (steps <= size / 2) {
            for (int i = 0; i < steps; i++) {
                current = current.next;
            }
        } else {
            for (int i = steps; i < size; i++) {
                current = current.prev;
            }
        }
        return current;
    }

    /**
     * Takes a node out of the list and reconnects its neighbors.
     *
     * @param node the node to remove; must belong to this list
     * @return the item the node was holding
     */
    private Clothing unlink(Node node) {
        if (size == 1) {
            head = null;
            tail = null;
        } else {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            if (node == head) {
                head = node.next;
            }
            if (node == tail) {
                tail = node.prev;
            }
        }
        node.next = null;
        node.prev = null;
        size--;
        return node.clothing;
    }

    /**
     * Returns the first item without removing it.
     *
     * @return the first item
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing peek() {
        return nodeAt(0).clothing;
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
        return nodeAt(index).clothing;
    }
    /**
     * Removes and returns the first item.
     *
     * @return the item that was first
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing remove() {
        return unlink(nodeAt(0));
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
        return unlink(nodeAt(index));
    }

    // Added Afterward
    public int getSize() {
        return size;
    }
    /**
     * Returns the first item without removing it.
     *
     * @return the first item
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing getHead() {
        return nodeAt(0).clothing;
    }

    /**
     * Returns the last item without removing it.
     *
     * @return the last item
     * @throws NoSuchElementException if the list is empty
     */
    public Clothing getTail() {
        return nodeAt(-1).clothing;
    }

}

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
    public void append(Clothing clothing) {
        Node newEnd = new Node(clothing);
        Node currentEnd = tail;
        if (currentEnd == null) {
            head = newEnd;
            tail = newEnd;
        }
        else {
            currentEnd.next = newEnd;
            newEnd.next = head;
            newEnd.prev = currentEnd;
        }
        size++;
    }
    public Clothing peek() {
        return head.clothing;
    }
    public Clothing peekAt(int index) {
        Node currentNode = head;
        for (int i=0; i<index; i++) {
            currentNode = currentNode.next;
        }
        return currentNode.clothing;
    }
    public Clothing remove() {

        Node removeNode = head;
        head = removeNode.next;
        tail.next = head;
        head.prev = tail;
        return removeNode.clothing;
    }
    public Clothing removeAt(int index) {
        Node removeNode = head;
        for (int i=0; i<index; i++) {
            removeNode = removeNode.next;
        }
        head = removeNode.next;
        tail.next = head;
        head.prev = tail;
        return removeNode.clothing;
    }

    // Added Afterward
    public int getSize() {
        return size;
    }
    public Clothing getHead() {
        return head.clothing;
    }
    public Clothing getTail() {
        return tail.clothing;
    }

}

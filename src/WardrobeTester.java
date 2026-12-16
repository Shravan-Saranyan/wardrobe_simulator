import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * WardrobeTester
 *
 * A stand-alone tester (no JUnit needed) for the Clothing, DCLinkedList,
 * Wardrobe and Avatar classes.
 *
 * Put this file in the same folder (and package) as your other classes, then:
 *     javac *.java
 *     java WardrobeTester
 *
 * Each test runs on its own with a time limit (TIMEOUT_MS), so a crash or a
 * test that never finishes won't stop the rest. A summary is printed at the
 * end, and the program exits with code 1 if anything failed.
 *
 * HOW THE TESTER READS YOUR CLASSES
 *   - Indexes are 0-based. append adds to the end (tail); remove() takes the head.
 *   - Because the list is circular, an index past the end may either wrap
 *     around (index % size), return null, or throw an exception: all three pass.
 *   - peek/remove/getHead/getTail on an empty list may return null or throw.
 *   - Wardrobe.view() prints every item, one per line, in list order. The
 *     tester captures that output and compares it with the expected items.
 *   - Wardrobe.currentPosition is a counter that scrollForward/scrollBack move.
 *     It is read modulo the number of items, so it may go past the end or
 *     below zero, as long as it lands on the right item.
 *   - pickFirst() takes the item OUT of the wardrobe.
 *     pickFirstOf / pickSpecific return the matching item and LEAVE it in.
 *     A search with no match should return null or throw an exception.
 *   - Clothing may override toString(). If it does, it should mention the
 *     item's name, color, size and classification. view() output is compared
 *     using whatever each item's toString() gives, overridden or not.
 *   - Avatar keeps its stacks in fields named "worn" and "redoStack". Each can
 *     be a java.util.Stack or any java.util.Deque (such as ArrayDeque) used
 *     with push/pop, so the top of the stack is the front of the Deque.
 */
public class WardrobeTester {

    // ---------- Settings: change these to match your design ----------

    /** true = pickFirst() removes the item from the wardrobe. */
    static final boolean PICK_FIRST_REMOVES = true;

    /** true = pickFirstOf / pickSpecific remove the item they find.
     *  false = they only return it and leave it in the wardrobe. */
    static final boolean SEARCH_PICK_REMOVES = false;

    /** true = matching in pickFirstOf / pickSpecific should ignore upper/lower case. */
    static final boolean MATCH_IGNORES_CASE = false;

    /** How long one test may run before it is marked FAIL (milliseconds). */
    static final long TIMEOUT_MS = 2000;

    // ---------- Test bookkeeping ----------

    private static final PrintStream REAL_OUT = System.out;
    private static int passed = 0;
    private static int failed = 0;
    private static int skipped = 0;

    /** Wardrobes made by the current test, so a test that runs too long can be stopped. */
    private static final List<Wardrobe> trackedWardrobes = Collections.synchronizedList(new ArrayList<>());

    /** Maps each Clothing's printed text back to its name, for readable messages. */
    private static final Map<String, String> labels = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {
        System.out.println("========== Clothing ==========");
        run("Constructor and getters", WardrobeTester::testClothingGetters);
        run("setName", WardrobeTester::testSetName);
        run("setColor", WardrobeTester::testSetColor);
        run("setSize", WardrobeTester::testSetSize);
        run("setClassification", WardrobeTester::testSetClassification);
        run("toString describes the item", WardrobeTester::testToString);

        System.out.println("\n========== DCLinkedList ==========");
        run("New list is empty", WardrobeTester::testListStartsEmpty);
        run("append one item", WardrobeTester::testAppendOne);
        run("append keeps order (head first, tail last)", WardrobeTester::testAppendOrder);
        run("peek does not remove", WardrobeTester::testPeekDoesNotRemove);
        run("peekAt every index", WardrobeTester::testPeekAt);
        run("peekAt past the end / negative index", WardrobeTester::testPeekAtBadIndex);
        run("remove takes the head", WardrobeTester::testRemoveHead);
        run("remove until empty", WardrobeTester::testRemoveUntilEmpty);
        run("remove on empty list", WardrobeTester::testRemoveEmpty);
        run("removeAt middle", WardrobeTester::testRemoveAtMiddle);
        run("removeAt first", WardrobeTester::testRemoveAtFirst);
        run("removeAt last", WardrobeTester::testRemoveAtLast);
        run("removeAt past the end / negative index", WardrobeTester::testRemoveAtBadIndex);
        run("Links are circular (1 node)", WardrobeTester::testCircularOneNode);
        run("Links are circular and doubly linked (many nodes)", WardrobeTester::testCircularManyNodes);
        run("Links stay circular after removals", WardrobeTester::testCircularAfterRemovals);
        run("Can re-use list after emptying it", WardrobeTester::testReuseAfterEmpty);

        System.out.println("\n========== Wardrobe ==========");
        run("New wardrobe is empty", WardrobeTester::testWardrobeStartsEmpty);
        run("add makes wardrobe non-empty", WardrobeTester::testWardrobeAdd);
        run("view prints nothing for an empty wardrobe", WardrobeTester::testViewEmpty);
        run("view prints every item in order", WardrobeTester::testViewAll);
        run("view does not change the wardrobe", WardrobeTester::testViewTwice);
        run("currentPosition starts at the first item", WardrobeTester::testStartPosition);
        run("scrollForward moves through items", WardrobeTester::testScrollForward);
        run("scrollForward wraps last -> first", WardrobeTester::testScrollForwardWraps);
        run("scrollBack wraps first -> last", WardrobeTester::testScrollBackWraps);
        run("scrollForward then scrollBack returns", WardrobeTester::testScrollRoundTrip);
        run("Scrolling an empty wardrobe does not crash", WardrobeTester::testScrollEmpty);
        run("pickFirst", WardrobeTester::testPickFirst);
        run("view after pickFirst", WardrobeTester::testViewAfterPickFirst);
        run("pickFirst on empty wardrobe", WardrobeTester::testPickFirstEmpty);
        run("pickFirst on every item empties wardrobe", WardrobeTester::testPickAllEmpties);
        run("pickFirstOf finds first match", WardrobeTester::testPickFirstOf);
        run("pickFirstOf with no match", WardrobeTester::testPickFirstOfNoMatch);
        run("pickSpecific by name", WardrobeTester::testPickSpecific);
        run("pickSpecific with no match", WardrobeTester::testPickSpecificNoMatch);

        System.out.println("\n========== Avatar ==========");
        run("dress puts clothing on", WardrobeTester::testDress);
        run("dress keeps order (last on top)", WardrobeTester::testDressOrder);
        run("undo moves top item to redo", WardrobeTester::testUndo);
        run("redo puts item back on", WardrobeTester::testRedo);
        run("Multiple undo then redo", WardrobeTester::testMultipleUndoRedo);
        run("undo with nothing worn does not crash", WardrobeTester::testUndoEmpty);
        run("redo with nothing to redo does not crash", WardrobeTester::testRedoEmpty);
        run("dress after undo clears redo", WardrobeTester::testDressClearsRedo);

        System.out.println("\n========== Summary ==========");
        System.out.println("Passed:  " + passed);
        System.out.println("Failed:  " + failed);
        System.out.println("Skipped: " + skipped);
        System.out.println(failed == 0 ? "ALL TESTS PASSED" : "SOME TESTS FAILED");
        System.exit(failed == 0 ? 0 : 1);
    }

    // =====================================================================
    // Test runner
    // =====================================================================

    interface Test { void run() throws Exception; }

    @SuppressWarnings("serial")
    static class TestFailure extends RuntimeException {
        TestFailure(String msg) { super(msg); }
    }

    @SuppressWarnings("serial")
    static class TestSkipped extends RuntimeException {
        TestSkipped(String msg) { super(msg); }
    }

    /** Runs one test in its own thread so it can be given a time limit. */
    private static void run(String name, Test test) {
        trackedWardrobes.clear();
        final Throwable[] error = new Throwable[1];
        Thread worker = new Thread(() -> {
            try {
                test.run();
            } catch (Throwable e) {
                error[0] = e;
            }
        });
        worker.setDaemon(true);
        worker.start();

        boolean timedOut = false;
        try {
            worker.join(TIMEOUT_MS);
            if (worker.isAlive()) {
                timedOut = true;
                stopTrackedWardrobes();
                worker.join(1000);
            }
        } catch (InterruptedException ignored) {
        }
        System.setOut(REAL_OUT); // in case the test was capturing output when it was stopped

        if (timedOut) {
            failed++;
            System.out.println("[FAIL] " + name + " -> did not finish within " + TIMEOUT_MS + " ms");
        } else if (error[0] == null) {
            passed++;
            System.out.println("[PASS] " + name);
        } else if (error[0] instanceof TestFailure) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + error[0].getMessage());
        } else if (error[0] instanceof TestSkipped) {
            skipped++;
            System.out.println("[SKIP] " + name + " -> " + error[0].getMessage());
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " -> crashed with " + error[0]);
        }
    }

    /**
     * Stops a test that is still running inside a Wardrobe method: setting the
     * wardrobe's list to null makes the next call on it throw, which ends the
     * test's thread instead of leaving it running in the background.
     */
    private static void stopTrackedWardrobes() {
        synchronized (trackedWardrobes) {
            for (Wardrobe w : trackedWardrobes) {
                try {
                    Field f = Wardrobe.class.getDeclaredField("selection");
                    f.setAccessible(true);
                    f.set(w, null);
                } catch (Exception ignored) {
                }
            }
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private static void check(boolean condition, String message) {
        if (!condition) throw new TestFailure(message);
    }

    private static void checkEquals(Object expected, Object actual, String what) {
        boolean same = (expected == null) ? actual == null : expected.equals(actual);
        if (!same) {
            throw new TestFailure(what + ": expected <" + expected + "> but got <" + actual + ">");
        }
    }

    /** Checks it is the exact same object (Clothing has no equals method). */
    private static void checkSame(Clothing expected, Clothing actual, String what) {
        if (expected != actual) {
            throw new TestFailure(what + ": expected " + describe(expected) + " but got " + describe(actual));
        }
    }

    private static String describe(Clothing c) {
        if (c == null) return "null";
        return "'" + c.getName() + "'";
    }

    // Lets a lambda hand back a value to checkNullOrThrows / checkBadIndex.
    private static Object lastResult;

    private static Object callAndReturn(Test call) throws Exception {
        lastResult = null;
        call.run();
        return lastResult;
    }

    /** Passes if the call returns null OR throws an exception. */
    private static void checkNullOrThrows(Test call, String what) {
        Object result;
        try {
            result = callAndReturn(call);
        } catch (Throwable e) {
            return; // throwing is acceptable
        }
        if (result != null) {
            String got = (result instanceof Clothing) ? describe((Clothing) result) : String.valueOf(result);
            throw new TestFailure(what + ": expected null or an exception, but got " + got);
        }
    }

    /** For an index outside 0..size-1: passes on null, an exception, or the wrapped-around item. */
    private static void checkBadIndex(Test call, Clothing wrapped, String what) {
        Object result;
        try {
            result = callAndReturn(call);
        } catch (Throwable e) {
            return;
        }
        if (result != null && result != wrapped) {
            throw new TestFailure(what + ": expected null, an exception, or the wrapped-around item "
                    + describe(wrapped) + ", but got " + describe((Clothing) result));
        }
    }

    private static Object getField(Object obj, String fieldName) {
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(obj);
        } catch (NoSuchFieldException e) {
            throw new TestSkipped("could not find a field named '" + fieldName + "' in "
                    + obj.getClass().getSimpleName());
        } catch (Exception e) {
            throw new TestSkipped("could not read field '" + fieldName + "': " + e);
        }
    }

    /**
     * A read-only view of one of Avatar's stacks, so tests work the same
     * whether the field is a java.util.Stack or a java.util.Deque.
     */
    static class Pile {
        private final Object raw;
        private final String fieldName;

        Pile(Object raw, String fieldName) {
            this.raw = raw;
            this.fieldName = fieldName;
        }

        /** Number of items in the stack. */
        int size() {
            if (raw instanceof Collection) return ((Collection<?>) raw).size();
            throw new TestSkipped("'" + fieldName + "' is neither a Stack nor a Deque");
        }

        /** The item on top of the stack (the one pop() would return). */
        Clothing peek() {
            if (raw instanceof Deque) return (Clothing) ((Deque<?>) raw).peekFirst();
            if (raw instanceof Stack) return (Clothing) ((Stack<?>) raw).peek();
            throw new TestSkipped("'" + fieldName + "' is neither a Stack nor a Deque");
        }
    }

    private static Pile worn(Avatar a) {
        return new Pile(getField(a, "worn"), "worn");
    }

    private static Pile redo(Avatar a) {
        return new Pile(getField(a, "redoStack"), "redoStack");
    }

    private static boolean textMatches(String a, String b) {
        return MATCH_IGNORES_CASE ? a.equalsIgnoreCase(b) : a.equals(b);
    }

    /** Runs an action and returns everything it printed (nothing reaches the screen). */
    private static String captureOutput(Test action) throws Exception {
        PrintStream before = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.setOut(before);
        }
        return buffer.toString();
    }

    /** Runs an action without letting its messages clutter the test report. */
    private static void quietly(Test action) throws Exception {
        captureOutput(action);
    }

    /** The lines Wardrobe.view() prints (blank lines ignored). */
    private static List<String> viewLines(Wardrobe w) throws Exception {
        String printed = captureOutput(w::view);
        List<String> lines = new ArrayList<>();
        for (String line : printed.split("\\R")) {
            if (!line.trim().isEmpty()) lines.add(line.trim());
        }
        return lines;
    }

    /** Checks view() prints exactly these items, in this order, one per line. */
    private static void checkView(Wardrobe w, String what, Clothing... expected) throws Exception {
        List<String> actual = viewLines(w);
        List<String> wanted = new ArrayList<>();
        for (Clothing c : expected) wanted.add(String.valueOf(c).trim());
        if (!actual.equals(wanted)) {
            throw new TestFailure(what + ": view() should print " + readable(wanted)
                    + " but printed " + readable(actual));
        }
    }

    /** Turns printed lines back into clothing names where possible. */
    private static String readable(List<String> lines) {
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            String name = labels.get(line);
            out.add(name != null ? "'" + name + "'" : line);
        }
        return out.toString();
    }

    /** Which item (0-based) currentPosition points at, wrapping in both directions. */
    private static int position(Wardrobe w, int itemCount) {
        return Math.floorMod(w.currentPosition, itemCount);
    }

    // Ready-made clothing for tests.
    private static Clothing make(String name, String color, int size, String cls) {
        Clothing c = new Clothing(name, color, size, cls);
        labels.put(String.valueOf(c).trim(), name);
        return c;
    }
    private static Clothing shirt()  { return make("Blue Shirt", "Blue", 10, "Shirt"); }
    private static Clothing pants()  { return make("Black Jeans", "Black", 32, "Pants"); }
    private static Clothing hat()    { return make("Red Cap", "Red", 7, "Hat"); }
    private static Clothing shoes()  { return make("White Sneakers", "White", 9, "Shoes"); }
    private static Clothing shirt2() { return make("Green Tee", "Green", 12, "Shirt"); }

    private static DCLinkedList listOf(Clothing... items) {
        DCLinkedList list = new DCLinkedList();
        for (Clothing c : items) list.append(c);
        return list;
    }

    private static Wardrobe newWardrobe() {
        Wardrobe w = new Wardrobe();
        trackedWardrobes.add(w);
        return w;
    }

    private static Wardrobe wardrobeOf(Clothing... items) {
        Wardrobe w = newWardrobe();
        for (Clothing c : items) w.add(c);
        return w;
    }

    // =====================================================================
    // Clothing tests
    // =====================================================================

    static void testClothingGetters() {
        Clothing c = new Clothing("Blue Shirt", "Blue", 10, "Shirt");
        checkEquals("Blue Shirt", c.getName(), "getName");
        checkEquals("Blue", c.getColor(), "getColor");
        checkEquals(10, c.getSize(), "getSize");
        checkEquals("Shirt", c.getClassification(), "getClassification");
    }

    static void testSetName() {
        Clothing c = shirt();
        c.setName("Red Shirt");
        checkEquals("Red Shirt", c.getName(), "getName after setName");
    }

    static void testSetColor() {
        Clothing c = shirt();
        c.setColor("Red");
        checkEquals("Red", c.getColor(), "getColor after setColor");
    }

    static void testSetSize() {
        Clothing c = shirt();
        c.setSize(42);
        checkEquals(42, c.getSize(), "getSize after setSize");
    }

    static void testSetClassification() {
        Clothing c = shirt();
        c.setClassification("Jacket");
        checkEquals("Jacket", c.getClassification(), "getClassification after setClassification");
    }

    static void testToString() throws Exception {
        Clothing c = new Clothing("Blue Shirt", "Blue", 10, "Shirt");
        boolean overridden = Clothing.class.getMethod("toString").getDeclaringClass() == Clothing.class;
        if (!overridden) throw new TestSkipped("Clothing does not override toString()");
        String text = c.toString();
        check(text != null, "toString() returned null");
        check(text.contains("Blue Shirt"), "toString() should mention the name, got \"" + text + "\"");
        check(text.contains("Blue"), "toString() should mention the color, got \"" + text + "\"");
        check(text.contains("10"), "toString() should mention the size, got \"" + text + "\"");
        check(text.contains("Shirt"), "toString() should mention the classification, got \"" + text + "\"");
        c.setColor("Red");
        check(text.contains("Blue") && c.toString().contains("Red"),
                "toString() should reflect changes made with setters, got \"" + c.toString() + "\"");
    }

    // =====================================================================
    // DCLinkedList tests
    // =====================================================================

    static void testListStartsEmpty() {
        DCLinkedList list = new DCLinkedList();
        checkEquals(0, list.getSize(), "getSize");
        checkNullOrThrows(() -> lastResult = list.peek(), "peek on empty list");
        checkNullOrThrows(() -> lastResult = list.getHead(), "getHead on empty list");
        checkNullOrThrows(() -> lastResult = list.getTail(), "getTail on empty list");
    }

    static void testAppendOne() {
        Clothing a = shirt();
        DCLinkedList list = listOf(a);
        checkEquals(1, list.getSize(), "getSize");
        checkSame(a, list.getHead(), "getHead");
        checkSame(a, list.getTail(), "getTail (one item: head and tail are the same)");
        checkSame(a, list.peek(), "peek");
    }

    static void testAppendOrder() {
        Clothing a = shirt(), b = pants(), c = hat();
        DCLinkedList list = listOf(a, b, c);
        checkEquals(3, list.getSize(), "getSize");
        checkSame(a, list.getHead(), "getHead (first appended)");
        checkSame(c, list.getTail(), "getTail (last appended)");
    }

    static void testPeekDoesNotRemove() {
        Clothing a = shirt(), b = pants();
        DCLinkedList list = listOf(a, b);
        list.peek();
        list.peek();
        checkEquals(2, list.getSize(), "getSize after two peeks");
        checkSame(a, list.peek(), "peek still returns head");
    }

    static void testPeekAt() {
        Clothing a = shirt(), b = pants(), c = hat(), d = shoes();
        DCLinkedList list = listOf(a, b, c, d);
        checkSame(a, list.peekAt(0), "peekAt(0)");
        checkSame(b, list.peekAt(1), "peekAt(1)");
        checkSame(c, list.peekAt(2), "peekAt(2)");
        checkSame(d, list.peekAt(3), "peekAt(3)");
        checkEquals(4, list.getSize(), "getSize after peekAt (should not change)");
    }

    static void testPeekAtBadIndex() {
        Clothing a = shirt(), b = pants();
        DCLinkedList list = listOf(a, b);
        checkBadIndex(() -> lastResult = list.peekAt(2), a, "peekAt(size)");
        checkBadIndex(() -> lastResult = list.peekAt(5), b, "peekAt(5) on 2 items");
        checkBadIndex(() -> lastResult = list.peekAt(-1), b, "peekAt(-1)");
        DCLinkedList empty = new DCLinkedList();
        checkNullOrThrows(() -> lastResult = empty.peekAt(0), "peekAt(0) on empty list");
    }

    static void testRemoveHead() {
        Clothing a = shirt(), b = pants(), c = hat();
        DCLinkedList list = listOf(a, b, c);
        checkSame(a, list.remove(), "remove() return value");
        checkEquals(2, list.getSize(), "getSize after remove");
        checkSame(b, list.getHead(), "new head");
        checkSame(c, list.getTail(), "tail unchanged");
    }

    static void testRemoveUntilEmpty() {
        Clothing a = shirt(), b = pants(), c = hat();
        DCLinkedList list = listOf(a, b, c);
        checkSame(a, list.remove(), "1st remove");
        checkSame(b, list.remove(), "2nd remove");
        checkSame(c, list.remove(), "3rd remove");
        checkEquals(0, list.getSize(), "getSize when empty");
        checkNullOrThrows(() -> lastResult = list.getHead(), "getHead after emptying");
        checkNullOrThrows(() -> lastResult = list.getTail(), "getTail after emptying");
    }

    static void testRemoveEmpty() {
        DCLinkedList list = new DCLinkedList();
        checkNullOrThrows(() -> lastResult = list.remove(), "remove on empty list");
        checkEquals(0, list.getSize(), "getSize should stay 0");
    }

    static void testRemoveAtMiddle() {
        Clothing a = shirt(), b = pants(), c = hat(), d = shoes();
        DCLinkedList list = listOf(a, b, c, d);
        checkSame(c, list.removeAt(2), "removeAt(2) return value");
        checkEquals(3, list.getSize(), "getSize");
        checkSame(a, list.peekAt(0), "peekAt(0)");
        checkSame(b, list.peekAt(1), "peekAt(1)");
        checkSame(d, list.peekAt(2), "peekAt(2) (item after the removed one moved up)");
    }

    static void testRemoveAtFirst() {
        Clothing a = shirt(), b = pants(), c = hat();
        DCLinkedList list = listOf(a, b, c);
        checkSame(a, list.removeAt(0), "removeAt(0) return value");
        checkSame(b, list.getHead(), "new head");
        checkSame(c, list.getTail(), "tail");
        checkEquals(2, list.getSize(), "getSize");
    }

    static void testRemoveAtLast() {
        Clothing a = shirt(), b = pants(), c = hat();
        DCLinkedList list = listOf(a, b, c);
        checkSame(c, list.removeAt(2), "removeAt(last) return value");
        checkSame(a, list.getHead(), "head");
        checkSame(b, list.getTail(), "new tail");
        checkEquals(2, list.getSize(), "getSize");
    }

    /** removeAt outside 0..size-1: either nothing happens (null / exception),
     *  or it wraps around and removes that item. */
    private static void checkRemoveAtBad(int index, int wrappedIndex, String what) {
        Clothing a = shirt(), b = pants();
        Clothing[] items = { a, b };
        DCLinkedList list = listOf(a, b);
        Object result;
        try {
            result = list.removeAt(index);
        } catch (Throwable e) {
            result = null;
        }
        if (result == null) {
            checkEquals(2, list.getSize(), what + ": nothing removed, so getSize should stay 2");
        } else {
            checkSame(items[wrappedIndex], (Clothing) result,
                    what + ": expected null, an exception, or the wrapped-around item");
            checkEquals(1, list.getSize(), what + ": an item was removed, so getSize should be 1");
        }
    }

    static void testRemoveAtBadIndex() {
        checkRemoveAtBad(2, 0, "removeAt(size)");
        checkRemoveAtBad(-1, 1, "removeAt(-1)");
    }

    // ---- Circular / doubly-linked structure (reads private 'head' and 'tail') ----

    private static DCLinkedList.Node headNode(DCLinkedList list) {
        return (DCLinkedList.Node) getField(list, "head");
    }

    private static DCLinkedList.Node tailNode(DCLinkedList list) {
        return (DCLinkedList.Node) getField(list, "tail");
    }

    /** Walks the whole list both ways and checks every link. */
    private static void checkStructure(DCLinkedList list, Clothing... expected) {
        DCLinkedList.Node head = headNode(list);
        DCLinkedList.Node tail = tailNode(list);
        int n = expected.length;

        if (n == 0) {
            check(head == null, "head node should be null when empty");
            check(tail == null, "tail node should be null when empty");
            return;
        }
        check(head != null && tail != null, "head/tail nodes should not be null");
        check(tail.next == head, "tail.next should point back to head (circular)");
        check(head.prev == tail, "head.prev should point back to tail (circular)");

        // Forward walk
        DCLinkedList.Node cur = head;
        for (int i = 0; i < n; i++) {
            check(cur != null, "forward walk hit null at position " + i);
            check(cur.clothing == expected[i], "forward walk: wrong item at position " + i);
            check(cur.next != null && cur.next.prev == cur,
                    "node " + i + ": next.prev should point back to it");
            cur = cur.next;
        }
        check(cur == head, "after " + n + " steps forward we should be back at head");

        // Backward walk
        cur = tail;
        for (int i = n - 1; i >= 0; i--) {
            check(cur != null, "backward walk hit null at position " + i);
            check(cur.clothing == expected[i], "backward walk: wrong item at position " + i);
            cur = cur.prev;
        }
        check(cur == tail, "after " + n + " steps backward we should be back at tail");
    }

    static void testCircularOneNode() {
        Clothing a = shirt();
        DCLinkedList list = listOf(a);
        DCLinkedList.Node head = headNode(list);
        check(head != null, "head node is null");
        check(head.next == head, "single node: next should point to itself");
        check(head.prev == head, "single node: prev should point to itself");
        checkStructure(list, a);
    }

    static void testCircularManyNodes() {
        Clothing a = shirt(), b = pants(), c = hat(), d = shoes();
        checkStructure(listOf(a, b, c, d), a, b, c, d);
    }

    static void testCircularAfterRemovals() {
        Clothing a = shirt(), b = pants(), c = hat(), d = shoes(), e = shirt2();
        DCLinkedList list = listOf(a, b, c, d, e);
        list.remove();        // removes a
        checkStructure(list, b, c, d, e);
        list.removeAt(3);     // removes e (tail)
        checkStructure(list, b, c, d);
        list.removeAt(1);     // removes c (middle)
        checkStructure(list, b, d);
        list.remove();        // removes b
        checkStructure(list, d);
        list.remove();        // removes d
        checkStructure(list);
    }

    static void testReuseAfterEmpty() {
        Clothing a = shirt(), b = pants();
        DCLinkedList list = listOf(a);
        list.remove();
        list.append(b);
        checkEquals(1, list.getSize(), "getSize");
        checkSame(b, list.getHead(), "getHead");
        checkSame(b, list.getTail(), "getTail");
    }

    // =====================================================================
    // Wardrobe tests
    // =====================================================================

    static void testWardrobeStartsEmpty() {
        check(newWardrobe().isEmpty(), "isEmpty() should be true for a new wardrobe");
    }

    static void testWardrobeAdd() {
        Wardrobe w = newWardrobe();
        w.add(shirt());
        check(!w.isEmpty(), "isEmpty() should be false after add");
    }

    static void testViewEmpty() throws Exception {
        Wardrobe w = newWardrobe();
        checkView(w, "empty wardrobe");
    }

    static void testViewAll() throws Exception {
        Clothing a = shirt(), b = pants(), c = hat();
        checkView(wardrobeOf(a), "1 item", a);
        checkView(wardrobeOf(a, b), "2 items", a, b);
        checkView(wardrobeOf(a, b, c), "3 items", a, b, c);
    }

    static void testViewTwice() throws Exception {
        Clothing a = shirt(), b = pants();
        Wardrobe w = wardrobeOf(a, b);
        checkView(w, "first view", a, b);
        checkView(w, "second view", a, b);
        check(!w.isEmpty(), "wardrobe should not be empty after view");
    }

    static void testStartPosition() {
        Wardrobe w = wardrobeOf(shirt(), pants(), hat());
        checkEquals(0, position(w, 3), "currentPosition for a new wardrobe");
    }

    static void testScrollForward() {
        Wardrobe w = wardrobeOf(shirt(), pants(), hat());
        w.scrollForward();
        checkEquals(1, position(w, 3), "position after 1 scrollForward");
        w.scrollForward();
        checkEquals(2, position(w, 3), "position after 2 scrollForward");
    }

    static void testScrollForwardWraps() {
        Wardrobe w = wardrobeOf(shirt(), pants(), hat());
        w.scrollForward();
        w.scrollForward();
        w.scrollForward();
        checkEquals(0, position(w, 3), "scrollForward past the last item should land on the first");
    }

    static void testScrollBackWraps() {
        Wardrobe w = wardrobeOf(shirt(), pants(), hat());
        w.scrollBack();
        checkEquals(2, position(w, 3), "scrollBack from the first item should land on the last");
        w.scrollBack();
        checkEquals(1, position(w, 3), "position after second scrollBack");
    }

    static void testScrollRoundTrip() {
        Wardrobe w = wardrobeOf(shirt(), pants(), hat(), shoes());
        for (int i = 0; i < 6; i++) w.scrollForward();   // 6 % 4 = 2
        checkEquals(2, position(w, 4), "position after 6 scrollForward on 4 items");
        for (int i = 0; i < 6; i++) w.scrollBack();
        checkEquals(0, position(w, 4), "after 6 scrollBack we should be back at the first item");
    }

    static void testScrollEmpty() {
        Wardrobe w = newWardrobe();
        w.scrollForward();
        w.scrollBack();
        check(w.isEmpty(), "wardrobe should still be empty");
    }

    static void testPickFirst() {
        Clothing a = shirt(), b = pants();
        Wardrobe w = wardrobeOf(a, b);
        checkSame(a, w.pickFirst(), "pickFirst return value");
        if (PICK_FIRST_REMOVES) {
            checkSame(b, w.pickFirst(), "second pickFirst (first item should be gone)");
            check(w.isEmpty(), "wardrobe should be empty after picking both items");
        } else {
            checkSame(a, w.pickFirst(), "second pickFirst (item should still be there)");
        }
    }

    static void testViewAfterPickFirst() throws Exception {
        Clothing a = shirt(), b = pants(), c = hat();
        Wardrobe w = wardrobeOf(a, b, c);
        w.pickFirst();
        if (PICK_FIRST_REMOVES) {
            checkView(w, "after pickFirst", b, c);
        } else {
            checkView(w, "after pickFirst", a, b, c);
        }
    }

    static void testPickFirstEmpty() {
        Wardrobe w = newWardrobe();
        checkNullOrThrows(() -> lastResult = w.pickFirst(), "pickFirst on empty wardrobe");
    }

    static void testPickAllEmpties() throws Exception {
        if (!PICK_FIRST_REMOVES) throw new TestSkipped("PICK_FIRST_REMOVES is false");
        Clothing a = shirt(), b = pants(), c = hat(), d = shoes();
        Wardrobe w = wardrobeOf(a, b, c, d);
        checkSame(a, w.pickFirst(), "1st pickFirst");
        checkSame(b, w.pickFirst(), "2nd pickFirst");
        checkSame(c, w.pickFirst(), "3rd pickFirst");
        check(!w.isEmpty(), "one item should still be left");
        checkSame(d, w.pickFirst(), "4th pickFirst");
        check(w.isEmpty(), "isEmpty() should be true after picking every item");
        checkView(w, "after picking every item");
    }

    static void testPickFirstOf() throws Exception {
        Clothing s1 = shirt(), p = pants(), s2 = shirt2(), h = hat();
        Wardrobe w = wardrobeOf(p, s1, h, s2);
        Clothing got = w.pickFirstOf("Shirt");
        checkSame(s1, got, "pickFirstOf(\"Shirt\") should return the FIRST shirt");
        check(textMatches(got.getClassification(), "Shirt"), "returned item is not a Shirt");
        if (SEARCH_PICK_REMOVES) {
            checkView(w, "after pickFirstOf", p, h, s2);
            checkSame(s2, w.pickFirstOf("Shirt"), "second pickFirstOf(\"Shirt\") should return the other shirt");
        } else {
            checkView(w, "after pickFirstOf (item stays in wardrobe)", p, s1, h, s2);
            checkSame(s1, w.pickFirstOf("Shirt"), "second pickFirstOf(\"Shirt\") should return the same shirt");
        }
        checkSame(h, w.pickFirstOf("Hat"), "pickFirstOf(\"Hat\")");
        if (MATCH_IGNORES_CASE) {
            Wardrobe w2 = wardrobeOf(hat());
            check(w2.pickFirstOf("hAT") != null, "pickFirstOf should ignore case");
        }
    }

    static void testPickFirstOfNoMatch() throws Exception {
        Clothing a = shirt(), b = pants();
        Wardrobe w = wardrobeOf(a, b);
        checkNullOrThrows(() -> lastResult = w.pickFirstOf("Scarf"), "pickFirstOf a missing classification");
        checkView(w, "after a pickFirstOf that found nothing", a, b);
    }

    static void testPickSpecific() throws Exception {
        Clothing a = shirt(), b = pants(), c = hat();
        Wardrobe w = wardrobeOf(a, b, c);
        checkSame(b, w.pickSpecific("Black Jeans"), "pickSpecific(\"Black Jeans\")");
        checkSame(c, w.pickSpecific("Red Cap"), "pickSpecific(\"Red Cap\") (last item)");
        checkSame(a, w.pickSpecific("Blue Shirt"), "pickSpecific(\"Blue Shirt\") (first item)");
        if (SEARCH_PICK_REMOVES) {
            check(w.isEmpty(), "all three items were picked, so the wardrobe should be empty");
        } else {
            checkView(w, "after pickSpecific (items stay in wardrobe)", a, b, c);
        }
        if (MATCH_IGNORES_CASE) {
            Wardrobe w2 = wardrobeOf(hat());
            check(w2.pickSpecific("red cap") != null, "pickSpecific should ignore case");
        }
    }

    static void testPickSpecificNoMatch() throws Exception {
        Clothing a = shirt(), b = pants();
        Wardrobe w = wardrobeOf(a, b);
        checkNullOrThrows(() -> lastResult = w.pickSpecific("Purple Cape"), "pickSpecific a missing name");
        checkView(w, "after a pickSpecific that found nothing", a, b);
    }

    // =====================================================================
    // Avatar tests (reads private 'worn' and 'redoStack')
    // =====================================================================

    static void testDress() {
        Avatar av = new Avatar();
        Clothing a = shirt();
        av.dress(a);
        checkEquals(1, worn(av).size(), "worn size");
        checkSame(a, worn(av).peek(), "top of worn");
    }

    static void testDressOrder() {
        Avatar av = new Avatar();
        Clothing a = shirt(), b = pants(), c = hat();
        av.dress(a); av.dress(b); av.dress(c);
        checkEquals(3, worn(av).size(), "worn size");
        checkSame(c, worn(av).peek(), "last dressed should be on top");
        checkEquals(0, redo(av).size(), "redoStack should be empty");
    }

    static void testUndo() throws Exception {
        Avatar av = new Avatar();
        Clothing a = shirt(), b = pants();
        av.dress(a); av.dress(b);
        quietly(av::undo);
        checkEquals(1, worn(av).size(), "worn size after undo");
        checkSame(a, worn(av).peek(), "top of worn after undo");
        checkEquals(1, redo(av).size(), "redoStack size after undo");
        checkSame(b, redo(av).peek(), "top of redoStack after undo");
    }

    static void testRedo() throws Exception {
        Avatar av = new Avatar();
        Clothing a = shirt(), b = pants();
        av.dress(a); av.dress(b);
        quietly(av::undo);
        quietly(av::redo);
        checkEquals(2, worn(av).size(), "worn size after redo");
        checkSame(b, worn(av).peek(), "top of worn after redo");
        checkEquals(0, redo(av).size(), "redoStack size after redo");
    }

    static void testMultipleUndoRedo() throws Exception {
        Avatar av = new Avatar();
        Clothing a = shirt(), b = pants(), c = hat();
        av.dress(a); av.dress(b); av.dress(c);
        quietly(av::undo);
        quietly(av::undo);                   // took off c, then b
        checkEquals(1, worn(av).size(), "worn size after 2 undos");
        checkSame(a, worn(av).peek(), "top of worn after 2 undos");
        checkSame(b, redo(av).peek(), "top of redoStack should be b (undone last)");
        quietly(av::redo);
        checkSame(b, worn(av).peek(), "first redo should restore b");
        quietly(av::redo);
        checkSame(c, worn(av).peek(), "second redo should restore c");
        checkEquals(3, worn(av).size(), "worn size after redoing everything");
        checkEquals(0, redo(av).size(), "redoStack should be empty");
    }

    static void testUndoEmpty() throws Exception {
        Avatar av = new Avatar();
        quietly(av::undo);
        checkEquals(0, worn(av).size(), "worn size");
        checkEquals(0, redo(av).size(), "redoStack size (nothing should be added)");
    }

    static void testRedoEmpty() throws Exception {
        Avatar av = new Avatar();
        av.dress(shirt());
        quietly(av::redo);
        checkEquals(1, worn(av).size(), "worn size should not change");
        checkEquals(0, redo(av).size(), "redoStack size");
    }

    static void testDressClearsRedo() throws Exception {
        Avatar av = new Avatar();
        Clothing a = shirt(), b = pants(), c = hat();
        av.dress(a); av.dress(b);
        quietly(av::undo);                   // b goes to redo
        av.dress(c);                         // new action -> redo history cleared
        checkEquals(0, redo(av).size(), "redoStack should be cleared after a new dress");
        quietly(av::redo);                   // should do nothing now
        checkEquals(2, worn(av).size(), "worn size (redo should do nothing)");
        checkSame(c, worn(av).peek(), "top of worn");
    }
}

import java.util.Stack;

/**
 * An avatar that can be dressed in {@link Clothing}. Dressing can be
 * undone and redone, one item at a time.
 */
public class Avatar {

    /** Items the avatar is wearing; the most recently added is on top. */
        private final Stack<Clothing> worn = new Stack<>();
    /** Items taken off by undo, kept so they can be put back by redo. */
        private final Stack<Clothing> redoStack = new Stack<>();

    /**
     * Puts an item on the avatar. Dressing clears the redo history,
     * so earlier undos can no longer be redone.
     *
     * @param clothing the item to wear
     */
        public void dress(Clothing clothing) {

            worn.push(clothing);
            redoStack.clear();
        }

    /**
     * Takes off the most recently worn item and remembers it for redo.
     * Prints a message and does nothing if the avatar is wearing nothing.
     */
        public void undo(){
            //Removes clothing from worn and moves it to redoStack
            if(worn.isEmpty()){
                System.out.println("Nothing to undo");
            }
            else{
                Clothing clothing = worn.pop();
                redoStack.push(clothing);
            }

        }
    /**
     * Puts back the item most recently removed by undo.
     * Prints a message and does nothing if there is nothing to redo.
     */
        public void redo(){
             if(redoStack.isEmpty()){
                 System.out.println("Nothing to redo");
             }
             else{
                 Clothing clothing = redoStack.pop();
                 worn.push(clothing);
             }

        }

    /**
     * Returns the item most recently put on, without taking it off.
     *
     * @return the top item, or null if the avatar is wearing nothing
     */
    public Clothing getTopItem() {
        return worn.isEmpty() ? null : worn.peek();
    }

    }

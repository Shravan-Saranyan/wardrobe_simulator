import java.util.Stack;

public class Avatar {

        private final Stack<Clothing> worn = new Stack<>();
        private final Stack<Clothing> redoStack = new Stack<>();

        public void dress(Clothing clothing) {

            worn.push(clothing);
            redoStack.clear();
        }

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
        public void redo(){
             if(redoStack.isEmpty()){
                 System.out.println("Nothing to redo");
             }
             else{
                 Clothing clothing = redoStack.pop();
                 worn.push(clothing);
             }

        }

    }

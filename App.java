import javax.swing.*;
public class App{
    public static void main(String [] args){
        int boardwidth = 360;
        int boardheight = 640;

        //window frame generate
        JFrame frame = new JFrame(); //graphical user interfae with swing functionality
        frame.setTitle("Flappy Bird");
        //frame.setVisible(true); //make frame can be seen
        frame.setSize(boardwidth, boardheight); //set frame size
        frame.setLocationRelativeTo(null); //center window to screen
        frame.setResizable(false); //make window cannot resize
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //Click X on window will terminate the programme

        FlappyBird flappy = new FlappyBird();
        frame.add(flappy);
        frame.pack();//if no pack title bar is included in dimension
        flappy.requestFocus();
        frame.setVisible(true);
    }
}
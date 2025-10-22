import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener{
    int boardwidth = 360;
    int boardheight = 640;

    //Images
    Image backgroundimg;
    Image birdimg;
    Image toppipeimg;
    Image btmpipeimg;

    //Bird
    int birdX = boardwidth/8;
    int birdY = boardheight/2;
    int birdwidth = 34;
    int birdheight = 24;

    class Bird{
        int x = birdX;
        int y = birdY;
        int width = birdwidth;
        int height = birdheight;
        Image img;

        Bird(Image img){
            this.img = img;
        }
    }
    //pipe
    int pipeX = boardwidth;
    int pipeY = 0;
    int pipewidth = 64; //scaled by 1/6
    int pipeheight = 512; 

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipewidth;
        int height = pipeheight;
        Image img;
        boolean passed = false;

        Pipe(Image img){
            this.img = img;
        }
    }
    //game logic
    Bird bird;
    int valocityX = -6; //move pipes tp left
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes;

    Timer gameloop;
    Timer placepipestimer;
    boolean gameover = false;
    double score = 0;

    FlappyBird() {
        setPreferredSize(new Dimension(boardwidth , boardheight));  
        setBackground(Color.blue);
        setFocusable(true);
        addKeyListener(this);

        //load image
        //getclass to get this prgramme file getresource to get this file source
        backgroundimg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdimg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        toppipeimg = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        btmpipeimg = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();

        //bird
        bird = new Bird(birdimg);
        pipes = new ArrayList<Pipe>();
        Random random = new Random();

        //place pipe timer
        placepipestimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                placepipes();
            }
        });
        placepipestimer.start();

        //game timer
        gameloop = new Timer(1000/60, this);//(1000milisecond/60frames , action)
        gameloop.start();
    }

    public void placepipes(){
        int randomPipeY = (int)(pipeY - pipeheight / 4 - Math.random()*(pipeheight/2));
        int openingSpace = boardheight/4;
        if(score <= 10){
            openingSpace = boardheight/4;
        }
        else if(score > 10 && score <= 20){
            openingSpace = boardheight/5;
        }
        else if(score >20){
            openingSpace = boardheight/6;
        }


        Pipe toppipe = new Pipe(toppipeimg);
        toppipe.y = randomPipeY;
        pipes.add(toppipe);

        Pipe bottompipe = new Pipe(btmpipeimg);
        bottompipe.y = toppipe.y + pipeheight + openingSpace;
        pipes.add(bottompipe);
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
        //background
        //put image into window start from initial point x,y = 0 (top left corner)
        g.drawImage(backgroundimg, 0, 0, boardwidth, boardheight, null);
        //bird 
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
        //pipes
        for(int i = 0; i < pipes.size() ; i++){
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }
        //score
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
            if(gameover){
                g.drawString("Game Over You Suck!",20,300);
                g.drawString("Score: " + String.valueOf((int) score),120,340);
                g.setFont(new Font("Arial",Font.PLAIN, 18));
                g.drawString("Press Space Key to Restart",70,370);
            }
            else{
                g.drawString(String.valueOf("Score: " + (int)score), 10, 35);
            }
    }

    public void move(){
        //bird
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0);//limit it can go

        //pipe
        for(int i = 0 ; i < pipes.size() ; i++){
            Pipe pipe = pipes.get(i);
            pipe.x += valocityX;

            if(!pipe.passed && bird.x > pipe.x + pipe.width){
                pipe.passed = true;
                score += 0.5; //each pipes for 0.5 point = 1point
            }

            if(collision(bird, pipe)){
                gameover = true;
            }
        }

        if(bird.y > boardheight){
            gameover = true;
        }
    }

    public boolean collision(Bird a, Pipe b){
        return  a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameover){
            placepipestimer.stop();
            gameloop.stop();
        }
    }


    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -9;
            if(gameover){
                bird.y = birdY;
                velocityY = 0;
                pipes.clear();
                score = 0;
                gameover = false;
                gameloop.start();
                placepipestimer.start();
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}

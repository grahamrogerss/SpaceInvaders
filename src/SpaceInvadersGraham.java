package SpaceInvaders;

// Space Invaders Filler Code by Mr. David
//Graham Rogers
//Special Feature 1: Reload sequence where if you run out of ammo you have to go back and forth across the screen twice 
//in order to get more ammo.
//Special Feature 2: Infinite game. If you kill all the aliens, then you win... but only temporarily. There is a pause and then 
//the game restarts with increased alien speed.

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class SpaceInvadersGraham {
	
	// constants for various aspects of the game
	// feel free to change them to make the game harder/easier
	private final int WIDTH = 1000, HEIGHT = 700, NUMALIENS = 20, LASERSPEED = 7, PLAYERSPEED = 6,
			LASERWIDTH = 13, LASERHEIGHT = 30, PLAYERENEMYWIDTH = 70, PLAYERENEMYHEIGHT = 35, PLAYERX = WIDTH/2, 
			PLAYERY = 600, STARTAMMO = 16, RELOADWIDTH = 50, RELOADHEIGHT = 50, STARTBOXESHIT = 0, 
			RELOADEVENX = 0, RELOADODDX = WIDTH - RELOADWIDTH, RELOADY = HEIGHT - RELOADHEIGHT*2; 
	
	private int alienSpeed = 4;
	
	// determines the difficulty. The closer to 1.0, the easier the game 
	private final double DIFFICULTY = .99;
	
	// our list of aliens
	private ArrayList<SpaceThing> aliens = new ArrayList<SpaceThing>();
	
	// our list of list of lasers for both the player and the aliens
	private ArrayList<Laser> alienLasers = new ArrayList<Laser>();
	private ArrayList<Laser> playerLasers = new ArrayList<Laser>();
	
	// the player
	private SpaceThing player;
	
	// the current speed of the player as well as their remaining lives
	private int lives = 3, playerSpeed = 0;
	
	// booleans to keep track of the game's progress
	private boolean lost = false, paused = true;
	private boolean won = false, stage1 = false, stage2 = false, stage3 = false, stage4 = false, resetting = false;
	
	//ints for the reloading process
	int ammo, boxesHit = 0;
	
	//images for the background and reloading boxes
	Image reloadBox;
	Image background;
	
	
	// move the aliens, the lasers, and the player. Loops aliens when necessary, 
	// and randomly shoots lasers from the aliens
	public void move() {
		
		
		//makes sure all movement stops when the game is paused, lost, or won
		if (!paused && !lost && !won) {
			
			//makes the player move
			player.x += playerSpeed;
			
			//moves the lasers of the player and removes them if they go off the screen
			for (int i = 0; i < playerLasers.size(); i++) {
				playerLasers.get(i).y -= LASERSPEED;
				if (playerLasers.get(i).y < -LASERHEIGHT) {
					playerLasers.remove(i);
				}
			}
			
			//moves the lasers of the alien and removes them if they go off the screen	
			for (int i = 0; i < alienLasers.size(); i++) {
				alienLasers.get(i).y += LASERSPEED;
				if (alienLasers.get(i).y > HEIGHT) {
					alienLasers.remove(i);
				}
			}
			
			//moves the aliens along the screen and pushes them to the next row if they reach the end of the screen
			for (int i = 0; i < aliens.size(); i++) {
				aliens.get(i).x += alienSpeed;
				if (aliens.get(i).x >= WIDTH) {
					aliens.get(i).x = -50;
					aliens.get(i).y += PLAYERENEMYHEIGHT*2;
				}
				
				//fires (creates) alien lasers randomly at the location of the aliens that fire them
				if (Math.random() > DIFFICULTY) {
					alienLasers.add(new Laser(aliens.get(i).x + (PLAYERENEMYWIDTH/2 - LASERWIDTH/2), aliens.get(i).y + PLAYERENEMYHEIGHT, LASERWIDTH, LASERHEIGHT, "SpaceInvadersImages/waterdrop.png"));
				}	
			}
			
			//doesn't allow the player to go off of the right side of the screen
			if (player.x > WIDTH - PLAYERENEMYWIDTH) {
				player.x = WIDTH - PLAYERENEMYWIDTH;
			}
			//doesn't allow the player to go off of the left side of the screen
			if (player.x < 0) {
				player.x = 0;
			}
		
		}
		
	}
	
	
		
	
	// check for collisions between alien lasers and the player
	// and between player lasers and the aliens
	// check if the aliens have reached the ground
	public void checkCollisions() {
		
		
		
		//checks every alien laser to see if it intersects with the player, if it does the player loses a life and the laser is removed
		for (int i = 0; i < alienLasers.size(); i++) {
			if (alienLasers.get(i).intersects(player)) {
				alienLasers.remove(i);
				lives--;
				
				
			}
		}
		
		//checks every player laser and every alien to see if they intersect, if they do then the laser and the alien is removed
		for(int k = 0; k < aliens.size(); k++) {
			for (int i = 0; i < playerLasers.size(); i++) {
				if (playerLasers.get(i).intersects(aliens.get(k))) {
					aliens.remove(k);
					playerLasers.remove(i);
					break;
				}
			
			}
		}
		
		//the player loses the game if they have no lives left
		if (lives == 0) {
			lost = true;
		}
		
		//if there are no aliens left the player wins the game
		if (aliens.size() == 0) {
			won = true;
			
			//if the game is resetting, (which it wont be at first) there is a pause and then the alien speed increases, the "won" text is
			//taken off the screen, setup is run, and resetting is set back to false
			if(resetting) {
				try {Thread.sleep(5000);} 
				catch (InterruptedException e) {}
	
				won = false;
				alienSpeed = (int)(alienSpeed * 1.4);
				setup();
				resetting = false;
			//sets resetting to true (so that it runs through the code once before activating the pause and the change)
			} else {
				resetting = true;
			}
		}
		
		//if the aliens reach the end of the screen then the player loses
		for(int i = 0; i < aliens.size(); i++) {
			if (aliens.get(i).y > player.y - PLAYERENEMYHEIGHT) {
				lost = true;
			}
		}
	}
	
	//dictates everything that happens when the player reloads
	public void reload() {
		
		//begins stage 1 when reload is called
		if(stage1 == false && boxesHit == 0) {
			stage1 = true;
		}
		
		//if the player hits the first box, it is recorded and the player goes on to stage 2
		if (stage1 && player.x + PLAYERENEMYWIDTH > RELOADODDX) {
			boxesHit++;
			stage1 = false;
			stage2 = true;
		}
		
		//if the player hits the second box, it is recorded and the player goes on to stage 3
		if (stage2 && player.x < RELOADWIDTH) {
			boxesHit++;
			stage2 = false;
			stage3 = true;
		}
		
		//if the player hits the third box, it is recorded and the player goes on to stage 4
		if (stage3 && player.x + PLAYERENEMYWIDTH > RELOADODDX) {
			boxesHit++;
			stage3 = false;
			stage4 = true;
		}
		//if the player hits the fourth box, it is recorded and the player finishes the reload process
		if (stage4 && player.x < RELOADWIDTH) {
			boxesHit++;
			stage4 = false;
		}
		
		//makes sure that when the player hits all four boxes, the ammo is reloaded and the reload process is stopped
		if (boxesHit == 4) {
			ammo = STARTAMMO;
			boxesHit = STARTBOXESHIT;
			
		}
	}
	
	public void checkReload() {
		
		//if the player runs out of ammo and they have not yet reloaded, the reload method is called and the reload process starts
		if (ammo == 0) {
			reload();
		}
	}
	
	// set up your variables, lists, etc here
	public void setup() {
		
		//sets what the ammo starts at and where the first alien is drawn
		int x = 30;
		int y = 30;
		ammo = STARTAMMO;
		
		//makes sure the reload process is reset when the game is restarted
		stage1 = false;
		stage2 = false;
		stage3 = false;
		stage4 = false;
		
		//resets the list of alien lasers and player lasers when the game is restarted
		playerLasers = new ArrayList<Laser>();
		alienLasers = new ArrayList<Laser>();
		
		
		//creates all the aliens at designated starting locations
		for (int i = 0; i < NUMALIENS; i++) {
			aliens.add(new SpaceThing(x, y, PLAYERENEMYWIDTH, PLAYERENEMYHEIGHT, "SpaceInvadersImages/raincloud.png"));
			x += PLAYERENEMYWIDTH*2;
			if (x + PLAYERENEMYWIDTH >= WIDTH) {
				x = 30;
				y += PLAYERENEMYHEIGHT*2;
				
			}
			
		}
		
		//sets up the starting location of the player and calls the image for it
		player = new SpaceThing(PLAYERX, PLAYERY, PLAYERENEMYWIDTH, PLAYERENEMYHEIGHT, "SpaceInvadersImages/campfire.png");
		
		//sets where to get the image for the boxes the player needs to hit to reload
		try {
			reloadBox = ImageIO.read(new File("SpaceInvadersImages/reloadBox.png"));
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		//sets where to get the image for the background
		try {
			background = ImageIO.read(new File("SpaceInvadersImages/background.jpg"));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	

	
	// fires a player laser. if there are currently less than 4 lasers on the screen,
	// adds to the list. if there are 4 lasers on the screen, removes a laser and 
	// replaces it with this new one
	public void fireLaser() {
		
		//as long as the game is not paused and there is ammo left, this creates a new player laser at the location of the player when the laser is fired
		if (!paused && ammo > 0) {
			playerLasers.add(new Laser(player.x + (PLAYERENEMYWIDTH/2 - LASERWIDTH/2), player.y - PLAYERENEMYHEIGHT, LASERWIDTH, LASERHEIGHT, "SpaceInvadersImages/fireball.png"));
			ammo --;
		}
		
		
		//if there are already more than 4 lasers on the screen, this removes the laser that was fired 1st out of the four
		if (playerLasers.size() > 4) {
			playerLasers.remove(0);
		}
	}
	
	// draw a black background along with your lasers, aliens, and player here
	public void draw(Graphics g) {
		
		
		//draws the background
		g.drawImage(background, 0, 0, WIDTH, HEIGHT, null);
		
		
		//draws the aliens
		for (int i = 0; i<aliens.size(); i++) {
			aliens.get(i).draw(g);
		}
		
		//draws the player
		player.draw(g);
		
		
		//draws the alien lasers
		for (int i = 0; i < alienLasers.size(); i++) {
			alienLasers.get(i).draw(g);
		}
		
		//draws the player lasers
		for (int i = 0; i < playerLasers.size(); i++) {
			playerLasers.get(i).draw(g);
		}
		
		//writes the lives on the top left and the ammunition left in the top right
		//tells the player how to shoot
		//writes the instructions for the game on the middle of the bottom
		g.setColor(Color.white);
		g.drawString("Lives: "+lives, 15, 15);
		g.drawString("Ammunition Left: " + ammo, 830, 15);
		g.drawString("Press space to shoot", 230, 15);
		g.drawString("Try to stop the storm clouds! If you clear them all, the game will start over and their speed will increase! Good luck!", 130, 650);
		
		//writes the prompts for reloading in the top so that the player knows what to do
		//records how many boxes the player has hit out of the amount they need to hit in order to reload
		if (ammo == 0) {
			g.drawString("No Ammo! Hit all the boxes to reload.", 400, 15);
			g.drawString("Boxes Hit: " + boxesHit + "/4", 400, 30);
		}
		
		//for each of the odd stages, the reload box is drawn in the right corner, and for each of the even stages, it is drawn in the left corner
		if (stage1) {
			g.drawImage(reloadBox, RELOADODDX, RELOADY, RELOADWIDTH, RELOADHEIGHT, null);
		}
		if (stage2) {
			g.drawImage(reloadBox, RELOADEVENX, RELOADY, RELOADWIDTH, RELOADHEIGHT, null);
		}
		if (stage3) {
			g.drawImage(reloadBox, RELOADODDX, RELOADY, RELOADWIDTH, RELOADHEIGHT, null);
		}
		if (stage4) {
			g.drawImage(reloadBox, RELOADEVENX, RELOADY, RELOADWIDTH, RELOADHEIGHT, null);
		}
		
		
	
		
		//if the game is paused then it draws "press p to pause" in the middle of the screen
		if (this.paused) {
			g.drawString("Press p to unpause", WIDTH/2-25, HEIGHT/2);
		}
		
		//if the game is lost then it draws "you lose" in the middle of the screen
		if (lost) 
			g.drawString("You lose", WIDTH/2-25, HEIGHT/2);
		
		//if the game is won then it draws "you win! But just wait... " in the middle of the screen
		if (won) 
			g.drawString("You win! But just wait...", WIDTH/2-40, HEIGHT/2);
		
	}
	
	// ******* DON'T TOUCH BELOW CODE ************//
	
	public SpaceInvadersGraham() {
		setup();
		JFrame frame = new JFrame();
		frame.setSize(WIDTH, HEIGHT);
		frame.setResizable(false);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JPanel canvas = new JPanel() {
			public void paint(Graphics g) {draw(g);}
		};
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "Left");
		canvas.getActionMap().put("Left", new LeftAction());
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, true), "LeftRelease");
		canvas.getActionMap().put("LeftRelease", new LeftReleaseAction());
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), " ");
		canvas.getActionMap().put(" ", new SpaceAction());
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "Right");
		canvas.getActionMap().put("Right", new RightAction());
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, true), "RightRelease");
		canvas.getActionMap().put("RightRelease", new RightReleaseAction());
		canvas.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0, false), "Pause");
		canvas.getActionMap().put("Pause", new PauseAction());
		frame.add(canvas);
		frame.setVisible(true);
		
		while (true) {
			if (!paused) {
				move();
				checkCollisions();
				checkReload();
			}
			frame.getContentPane().repaint();

			try {Thread.sleep(20);} 
			catch (InterruptedException e) {}
		}
	}
	
	private class RightAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			playerSpeed = PLAYERSPEED;
		}
	}
	private class LeftAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			playerSpeed = -PLAYERSPEED;
		}
	}
	private class LeftReleaseAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			playerSpeed = 0;
		}
	}
	private class RightReleaseAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			playerSpeed = 0;
		}
	}
	private class SpaceAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			fireLaser();
		}
	}
	private class PauseAction extends AbstractAction {
		public void actionPerformed(ActionEvent e) {
			paused = !paused;
		}
	}
	
	public static void main(String[] args) {
		new SpaceInvadersGraham();
	}
}

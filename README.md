# Space Invaders

A Java implementation of Space Invaders with custom gameplay mechanics, built with Java Swing.

## Gameplay

- Shoot down waves of aliens before they reach the ground
- 3 lives — lose one each time an alien laser hits you
- Infinite mode: clear all aliens and the game restarts with increased alien speed each round
- Difficulty constant controls how frequently aliens fire

## Custom Features
- Reload mechanic: run out of ammo and you must sprint back and forth across the screen twice to reload
- Infinite scaling difficulty: alien speed increases each time you clear a wave

## How to Run

1. Requires Java 8+
2. Compile: javac -d out src/*.java
3. Run: java -cp out SpaceInvaders.SpaceInvadersGraham
4. The SpaceInvadersImages folder must be in the same directory as where you run the commands

## Project Structure

- SpaceInvadersGraham.java — main game loop, collision detection, rendering
- Laser.java — laser projectile class (extends Rectangle for collision)
- SpaceThing.java — base class for player and aliens
## Built With

- Java
- Java Swing (GUI)

Built in high school (2023) as a school project.
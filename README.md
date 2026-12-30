# Penguin Jetstream

A Java arcade game about a hungry penguin, electric jellyfish, and a seahorse named Bubbles.

I built Penguin Jetstream on top of a side-scrolling game framework from class. I took inspiration from *Flappy Bird* and *Jetpack Joyride* and wanted to see how much I could do with a single movement key. Hold ↑ to swim up, release to sink, and try to reach **300 points**.

![Penguin swimming](images/player_fly.gif) &nbsp; ![Fish](images/fishes.gif) &nbsp; ![Bubbles the seahorse](images/power.gif)

## How to play

Each fish is worth one point. Follow the schools of fish, but watch the right edge of the screen. A shark warning tracks your height until it locks in. That's your moment to move.

I gave Bubbles a trade-off. Riding the seahorse lets you survive one hit and shoot bubbles to clear jellyfish for five points each, but sharks start arriving in groups of three. The magnet pulls nearby fish toward you for a limited time.

| Control | Action |
| --- | --- |
| Enter | Advance through the intro screens |
| ↑ | Hold to swim up, release to sink |
| Mouse click | Fire a bubble while riding Bubbles |
| P | Pause or resume |
| R | Restart while paused or after a round |
| M | Return to the menu while paused or after a round |
| Esc | Quit |

## Run locally

I tested the project with JDK 21. It uses Java Swing and AWT and needs a desktop display. No external libraries are required.

From the repository root on macOS or Linux, run

```sh
javac -d build src/*.java
java -cp build:. GameLauncher
```

On Windows, use `java -cp "build;." GameLauncher` after compiling. The dot puts the project root on the classpath so the game can load the [images](images/) folder.

## Inside the project

- [GameLauncher.java](src/GameLauncher.java) starts the game.
- [BuiGame.java](src/BuiGame.java) handles gravity, spawning, collisions, power-ups, and scoring.
- [Penguin.java](src/Penguin.java) switches sprites as the penguin swims, falls, rides Bubbles, or takes a hit.
- [GameplayTest.java](tests/GameplayTest.java) checks spawning, collisions, controls, magnet range, and speed changes.

To run the regression tests on macOS or Linux, use

```sh
javac -d build src/*.java tests/GameplayTest.java
java -cp build:. GameplayTest
```

## Credits

- **[DoodleDino](https://doodledino.itch.io)** — penguin, fish, seahorse, and obstacle animations from the [Penguin Game Assets pack](https://doodledino.itch.io/penguin-game-assets).
- [Pinterest](https://www.pinterest.com/pin/606437906058119076/) — opening screen artwork source.
- [Freepik](https://www.freepik.com/premium-vector/snow-ice-water-pixel-blocks-background-pattern-retro-console-game-level-cubic-pixel-texture-computer-eight-bit-80s-arcade-environment-pixelated-vector-backdrop-with-blue-liquid-snow_23831975.htm) — instruction and power-up screen backgrounds.
- [Vecteezy](https://www.vecteezy.com/vector-art/50563561-pixel-art-magnet-game-asset-design) — magnet sprite.
- [GIPHY](https://giphy.com/stickers/bubbles-soap-MdqLHV5cz7TNCZU0pL) — bubble projectile.
- I used Canva to design the splash screens.

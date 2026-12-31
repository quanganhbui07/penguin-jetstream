# Penguin Jetstream

A Java arcade game about a hungry penguin, electric jellyfish and a seahorse called Bubbles. I started with a scrolling game in class and built a standalone version with four ocean zones and a dash charged by the fish you catch.

![Penguin](images/player_fly.gif) ![Fish](images/fishes.gif) ![Bubbles](images/power.gif)

## Play

With a desktop JDK 21, run these commands from the project root on macOS or Linux.

```sh
sh package.sh
java -jar build/Penguin-Jetstream.jar
```

Or compile directly from the project root on Windows.

```bat
javac -d build src/GameLauncher.java src/Ocean.java src/Reef.java src/SoundBank.java
java -cp "build;." GameLauncher
```

| Input | Action |
| --- | --- |
| ↑ / ↓ and Enter, or mouse | Navigate menus |
| Hold ↑ / release | Rise / sink |
| Space | Dash after 30 fish |
| F or click | Shoot while riding Bubbles |
| P or Esc | Pause or resume |
| R / M | Retry or return to menu while paused or after a round |
| ← / → | Change volume or style in Settings |

Adventure ends at 300 points. Endless keeps going. Challenges offer four short goals. Completed dives unlock new styles at 50, 200 and 500 lifetime fish. Progress and volume settings use local Java Preferences.

Chain fish for multipliers at 10, 20 and 40. Gold fish are worth five before bonuses. The magnet pulls fish closer, ice absorbs a hit, sonar marks threats and slow motion buys time. Bubbles takes a hit and shoots, but brings three sharks. When the warning turns red, leave that lane.

## Inside

- [Ocean](src/Ocean.java) runs the simulation at 60 updates per second.
- [Reef](src/Reef.java) draws the world, menus and HUD.
- [GameLauncher](src/GameLauncher.java) runs the Swing event loop and stores scores.
- [SoundBank](src/SoundBank.java) mixes the underwater loop with synthesized effects.

The earlier classroom framework and its tests remain for reference. The packaged game does not depend on those classes. CI runs [simulation tests](tests/OceanTest.java) and [packaged screen tests](tests/ScreenTest.java) without a display.

## Credits

The Jetstream soundtrack was generated with OpenAI Sound. The backgrounds and additional enemies are drawn in Java. The opening and instruction screen art is only used by the original version.
- **[DoodleDino](https://doodledino.itch.io)** — penguin, fish, seahorse, and obstacle animations from the [Penguin Game Assets pack](https://doodledino.itch.io/penguin-game-assets).
- [Pinterest](https://www.pinterest.com/pin/606437906058119076/) — opening screen artwork source.
- [Freepik](https://www.freepik.com/premium-vector/snow-ice-water-pixel-blocks-background-pattern-retro-console-game-level-cubic-pixel-texture-computer-eight-bit-80s-arcade-environment-pixelated-vector-backdrop-with-blue-liquid-snow_23831975.htm) — instruction and power-up screen backgrounds.
- [Vecteezy](https://www.vecteezy.com/vector-art/50563561-pixel-art-magnet-game-asset-design) — magnet sprite.
- [GIPHY](https://giphy.com/stickers/bubbles-soap-MdqLHV5cz7TNCZU0pL) — bubble projectile.
- I used Canva to design the original splash screens.

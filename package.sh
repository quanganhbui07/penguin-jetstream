#!/bin/sh
set -eu
# Only ship the standalone game and artwork that it actually uses.
out=build/jetstream
mkdir -p "$out/images" "$out/audio"
javac -source 21 -target 21 -d "$out" src/GameLauncher.java src/Ocean.java src/Reef.java src/SoundBank.java
for name in player_down player_fly pow_player_down pow_player_up fishes power magnet bullet \
  final_warning_sign warning_sign shark_obstacle medium_obstacle medium_obstacle_turned small_obstacle
do
  cp "images/$name.gif" "$out/images/"
done
cp audio/tide.wav "$out/audio/"
jar --create --file build/Penguin-Jetstream.jar --main-class GameLauncher -C "$out" .

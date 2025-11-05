# RPS_Java

a small java console game: rock-paper-scissors with a twist. the computer shows its hand and tells you to win, lose, or draw. you have 5 seconds per round to respond, and there is a fixed 2-second break between rounds. designed to compile and run easily in vs code.

## how to run (vs code or any terminal)
1) open this folder in visual studio code (`File -> Open Folder...`).
2) open the integrated terminal (`View -> Terminal`).
3) compile:
```
javac RPSChallenge.java
```
4) run:
```
java RPSChallenge
```

## controls
- type `1` for rock, `2` for paper, `3` for scissors
- type `0` to quit

## notes
- each round always gives you a full 5-second input window; after every round there is a 2-second pause.
- pure standard java, no external libraries.

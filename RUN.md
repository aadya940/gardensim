# Running gardensim

JDK 25, JavaFX 25.0.5.1 (already in `~/.m2`).

## From IntelliJ

Run `GardenApp`. If it says *"JavaFX runtime components are missing"*, that is the
classpath-vs-module-path problem: either add the VM options below, or run a tiny
launcher class that does **not** extend `Application` and just calls
`GardenApp.main(args)`.

VM options:

    --module-path /tmp/fxmods --add-modules javafx.controls

## From the command line

JavaFX needs its platform jars on the *module* path. Build that directory once:

    M=/tmp/fxmods
    mkdir -p $M
    for a in base graphics controls; do
      cp ~/.m2/repository/org/openjfx/javafx-$a/25.0.5.1/javafx-$a-25.0.5.1-linux.jar $M/
    done

Only the `-linux` classifier jars go in. Adding the plain jars too gives
"two versions of module javafx.graphics".

Compile:

    javac -d out --module-path /tmp/fxmods --add-modules javafx.controls \
      src/*.java src/base/*.java src/plants/*.java src/insects/*.java \
      src/watering/*.java src/weather/*.java src/garden/*.java

Run:

    java --module-path /tmp/fxmods --add-modules javafx.controls -cp out GardenApp

`Preview` is the other entry point: it draws a single object, scaled up, for
eyeballing geometry. Swap the `subject` line.

## Layout

    base/      GardenSimBase, Plant, Insect, Fruit, Leaf, Weather,
               GardenClock, Randomizer, Compositor, Shapes
    plants/    Grass Cactus Rose CherryBlossom AppleTree Bamboo
    insects/   Bee Beetle Caterpillar
    watering/  Sprinkler WateringSystem
    weather/   Sunny Rainy Cloudy
    garden/    Garden   <- container + tick order
    GardenApp  the scene: sky, weather visuals, insect movement, HUD

## How a day works

`Garden.tick()` advances its clock and calls `update(day)`, which does, in order:

1. roll the weather (`Randomizer.nextWeather`)
2. roll sprinkler neglect (on/off)
3. run the sprinklers **if** it is not raining
4. `weather.apply(plant)` — rain waters for free — then `plant.update(day)`
5. assign each insect a plant and `insect.update(day)`

Order matters: watering must happen before plants check `waterTolerance`,
or everything dies of thirst.

## Clock pacing

    clock.setSpeed(0.5f);     // base days per tick
    clock.setCurve(0.9f);     // 0 = linear; higher = early years slow, later fast
    clock.setMaxSpeed(3.5f);  // ceiling -- without it, curve runs away
    clock.setDayLength(22f);  // sim days per day/night cycle

`daysPerTick() = speed * (1 + day/365)^curve`, capped at `maxSpeed`.
The cap matters: `curve 1.2` uncapped reaches year 866,984,448 by tick 1200.

## Rendering

Every entity is a `Group` (`GardenSimBase`). Geometry comes from `Shapes`
(outline points) through `Compositor` (Catmull-Rom spline) via the shared
`shape(points, fill, stroke)` helper on `GardenSimBase`.

- `render()` builds children once. It is **not** idempotent — calling it twice
  throws "duplicate children added".
- `refresh()` runs every day from `update()`; it scales with `maturity()` and
  rebuilds leaves/fruit only when their counts change.
- Species supply data (`canopyY`, `canopyRadius`, `leafTones`, `leavesPerNode`);
  `Plant` does the work.
- Nesting is load-bearing: a `Fruit` is a child of its plant, and a feeding
  insect parents *itself* to the fruit, so it rides along for free.

## Logging

Every occurrence goes through `GardenLog` and lands in `garden-log.txt` in
the working directory. `LOG.md` explains the columns, the categories and how
to grep it. Entities call:

    GardenLog.event(GardenLog.PEST, getName(), "ate a ripe Apple from Apple Tree");

`Garden.update()` sets the log clock each day, so events carry the simulated
day and the day/night phase without threading it through every call.

## Still to do

- sensors
- insecticide spraying
- logging system (in-memory, single append on exit — see notes in `Main.java`)
- `Main.java` is still an empty stub; `GardenApp` is the real entry point

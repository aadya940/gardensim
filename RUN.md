# Running gardensim

JDK 25. JavaFX comes from Maven, nothing to install by hand.

## Run it

    ./mvnw javafx:run

That is the whole thing. The Maven wrapper is checked in, so Maven itself
does not need to be installed either: the first run downloads what it needs.
On Windows use `mvnw.cmd` instead of `./mvnw`.

Close the window to stop it.

## From IntelliJ

Open the project and run `Main`. No VM options needed: `Main` does not
extend `Application`, so the "JavaFX runtime components are missing" check
does not apply.

`GardenApp` is the actual app. Running that one directly does need
`--module-path` set up, which is why `Main` exists.

## Without Maven

    FX=$(ls ~/.m2/repository/org/openjfx/javafx-{controls,graphics,base}/25.0.5.1/*.jar | tr '\n' ':')

    javac -d out -cp "$FX" src/*.java src/base/*.java src/plants/*.java \
      src/insects/*.java src/watering/*.java src/weather/*.java src/garden/*.java

    java -cp "out:$FX" Main

## The log

Written to `garden-log.txt` in the working directory. It **appends across
runs**, so delete it first if you want one run on its own. `LOG.md` explains
the format and how to search it.

## Other entry points

`Preview` draws a single object, scaled up, so you can check its shape.
Change the `subject` line to view something else.

`Soak` runs the same garden headless, with no window, for checking long runs:

    ./mvnw -q compile
    java -Ddays=36500 -cp "target/classes:$FX" Soak

It reports how far it got, which species are still alive, the lowest count
each species ever reached, scene node count, heap after a forced collection,
and how many log lines it wrote.

Documents: `DESIGN.md` for the class plan, `UML.md` for the diagrams,
`LOG.md` for the log format.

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
- Nesting matters: a `Fruit` is a child of its plant, and a feeding insect
  makes itself a child of the fruit, so it moves with the fruit.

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

### Grading API (not started)

The course gives a harness that drives the garden with no GUI. It needs a
standalone `GardenSimulationAPI` with exactly these methods:

    void initializeGarden()          // seed from a config file, >=10 plants
                                     // alive, every variety present
    Map<String,Object> getPlants()   // "plants" List<String>,
                                     // "waterRequirement" List<Integer>,
                                     // "parasites" List<List<String>>
                                     // dead plants excluded
    void rain(int)                   // range comes from waterRequirement;
                                     // resets after one simulated day
    void temperature(int)            // 40 to 120 F, resets after the day
    void parasite(String)            // infest plants vulnerable to it
    void getState()                  // log alive/dead and the day

Rules that bite:

- No absolute paths, anywhere. Log and config are relative.
- The log file must be `log.txt`. Suggested line shape is
  `DAY, EVENT, EVENT_VALUE, PLANTS_ALIVE`.
- Health must NOT reset at the end of a day. It carries over.
- Pest control may stop damage but must not heal a plant back to full.
  Plants may recover over time if that is realistic.
- One real hour = one simulated day. The script calls rain, temperature or
  parasite each hour and calls getState after 24.

Config file shape:

    { "plants": [ { "name": "Rose", "amount": 5 },
                  { "name": "Tomato", "amount": 5 } ] }

What the model has for this now:

- `health` 0 to 100 per plant, carried from day to day. Thirst, temperature
  and pests lower it; a good day heals 2 points. The plant dies at 0.
- `waterRequirement` per species, used up each day from a store holding
  `waterTolerance` days' worth. Sprinklers refill it, `addWater()` adds to it.
- a comfortable temperature range per species, in Fahrenheit.
  `setTemperature()` sets the day's.
- a parasite list per species. `infest(pest, day, days)` starts one if the
  species is vulnerable; it clears by itself. `treat()` ends it without
  restoring health.

Still missing:

- a pest control module that decides when to call `treat()`
- the `GardenSimulationAPI` class itself, the config file, and `log.txt`

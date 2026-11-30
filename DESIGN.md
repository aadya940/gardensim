# Design notes

The original plan, and what it turned into.

## Object types

    Garden          container of everything, also the UI root
    Plant           parent class
      Grass Cactus Rose CherryBlossom AppleTree Bamboo
    Insect          parent class
      Bee Beetle Caterpillar
    WateringSystem  delegates to sprinklers held in a list
    Sprinkler       no parent class, sprinklers are only of one type
    SensorSystem    delegates to sensors held in a list
    Sensor          parent class, different sensors for different things

## What was added along the way

    GardenSimBase   common parent of everything in the garden. a JavaFX
                    Group, so every object can be drawn and positioned
    Fruit, Leaf     parts of a plant, with their own lifecycle
    Weather         Sunny Rainy Cloudy, attribute profiles sharing behaviour
    GardenClock     time, with a configurable pacing curve
    Randomizer      the single seeded source of randomness
    Compositor      Catmull-Rom spline from outline points
    Shapes          the outline points for everything that is drawn
    GardenLog       the logging system

## Logging

Keeps track of actions, the time, and the object that triggered them.
Composable with the classes: any object doing something calls the log.
Logs are informative enough that replaying them reconstructs the state.

Two decisions changed from the original plan:

- **Not thread safe, on purpose.** Everything runs in order on the JavaFX
  thread. Sensors and sprinklers do not run at the same time, so there is
  nothing to protect against. See the single-threaded note in RUN.md.
- **Not held in memory until the end.** A 24 hour run is millions of lines.
  The log writes continuously through one open append stream instead.

SQLite was considered and dropped. A text file can be read and grepped by
the grader without any tooling.

## Still unbuilt

Sensors and pest control. Both are in the original list above.

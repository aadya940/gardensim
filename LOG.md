# Reading the garden log

The simulation writes `garden-log.txt` in the working directory. It is a
plain text table, one line per occurrence, appended as the run proceeds.

          DAY | PHASE | EVENT   | ACTOR              | DETAIL
    ----------+-------+---------+--------------------+--------------------------------
          0.0 | Day   | GARDEN  | Garden             | simulation started, seed 11
          1.0 | Day   | WATER   | WateringSystem     | 14 plants watered by 2 of 2 sprinklers
         20.0 | Day   | DEATH   | Caterpillar        | died at age 20 of 20 days
       1500.0 | Day   | GROWTH  | Apple Tree         | matured into a tree, now bears fruit
       1500.0 | Day   | PEST    | Beetle             | ate a ripe Apple from Apple Tree
       2200.0 | Day   | TENDING | Rose               | pruned, leaves 1760 -> 880

## Columns

| Column  | Meaning |
|---------|---------|
| DAY     | simulated day, counting from 0 when the garden was created |
| PHASE   | `Day` or `Night` at the moment of the event |
| EVENT   | category, see below |
| ACTOR   | which object it happened to or because of |
| DETAIL  | what happened, with the numbers that caused it |

Lines are written in time order, so the file reads top to bottom as the
history of the garden.

## Event categories

| Category  | Covers |
|-----------|--------|
| `GARDEN`  | simulation start and stop, seeding and hatching of replacements |
| `WEATHER` | the weather changed, with temperature, rainfall and sunlight |
| `WATER`   | sprinklers switched on, left off, and watering coverage |
| `GROWTH`  | a plant reached a milestone, e.g. matured into a tree |
| `FRUIT`   | fruit ripened or was eaten |
| `PEST`    | an insect fed or pollinated; a termite or locust outbreak, and how many plants it reached; pest control spraying infested plants |
| `DEATH`   | a plant or insect died, with the age and condition that caused it |
| `TENDING` | a gardener acted: harvested, pruned, sprayed |

## Finding things

Everything is greppable by column:

    grep DEATH   garden-log.txt        # what died, and why
    grep TENDING garden-log.txt        # everything a gardener did
    grep PEST    garden-log.txt        # insect activity
    grep "Apple Tree" garden-log.txt   # the life of one kind of plant
    grep "left off" garden-log.txt     # sprinklers that were forgotten

Count what happened:

    awk -F'|' '{print $3}' garden-log.txt | sort | uniq -c | sort -rn

Read a window of time:

    awk -F'|' '$1+0 > 1400 && $1+0 < 1600' garden-log.txt

## Why some events are not logged every day

Watering every plant every day would be one line per plant per day, which
over a long run is millions of identical rows and buries everything else.
The watering system instead logs whenever its coverage changes — a
sprinkler switched off or back on — plus a heartbeat every 30 days so a
quiet stretch is still accounted for. A gap in `WATER` lines therefore means
"nothing changed", not "nothing happened".

## Durability

The file is held open in append mode and each line is written as it
happens, so nothing is kept in memory waiting to be saved. The stream is
flushed every 200 lines, when the window is closed, and by a shutdown hook,
so a run that is killed rather than closed still leaves a complete log.

If a log write fails the error goes to stderr and the simulation keeps
running: the garden is never taken down by its own logging.

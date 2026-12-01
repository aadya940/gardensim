# UML

Diagrams of the system as built. Mermaid, so GitHub and IntelliJ render them.

## Class diagram

```mermaid
classDiagram
    class Group {
        <<javafx.scene>>
    }

    class GardenSimBase {
        <<abstract>>
        #String name
        #UUID id
        #float health
        #boolean interactable
        #boolean selected
        +update(float currentDay)
        +render()
        #shape(float[][], String, String) Path$
    }

    class Plant {
        <<abstract>>
        #List~Fruit~ fruits
        #List~Leaf~ leaves
        #int maxAge
        #float growthRate
        #float currAge
        #boolean becomesTree
        #int plantToTreeTransition
        #float waterTolerance
        #float leafFruitGrowthGradient
        #int leafCount
        #float canopyY
        #float canopyRadius
        #float depthScale
        +update(float)
        +refresh()
        +water(float)
        +harvest()
        +prune()
        +die(String cause)
        +grow()* 
        +convertToTree()*
        +seed(float) Plant*
        #maturity() float
        #placeLeaf(Leaf, int, int)
        #placeFruit(Fruit, int)
    }

    class Insect {
        <<abstract>>
        #int maxAge
        #float size
        #boolean fly
        #String favouriteFruit
        #float eatRate
        #float pesticideResistance
        #Plant target
        #float depth
        #float speed
        +update(float)
        +move(Plant, float) boolean
        +spray(float)
        +die()
        +feed(Plant, float)*
        #step(dx, dy, dist, spd, ty)
    }

    class Fruit {
        #float ripenAfter
        #boolean ripe
        #boolean eaten
        +update(float)
        +render()
        +refresh()
        +eat()
    }

    class Leaf {
        #float[][] outline
        #float angle
        #boolean fallen
        +render()
        +refresh()
        +fall()
    }

    class Weather {
        <<abstract>>
        #float temperature
        #float rainfall
        #float sunlight
        +apply(Plant, float)
        +needsWatering() boolean
    }

    class GardenClock {
        -float day
        -float speed
        -float curve
        -float maxSpeed
        -float dayLength
        +tick()
        +daysPerTick() float
        +isDay() boolean
        +getYear() int
    }

    class Garden {
        -List~Plant~ plants
        -List~Insect~ insects
        -Weather weather
        -float sprinklerFails
        +tick()
        +update(float)
        +plant(Plant, double, double)
        +release(Insect)
        +install(Sprinkler, double)
        +replace(Plant, Plant)
        +targetFor(Insect) Plant
    }

    class Sprinkler {
        #float range
        #boolean on
        +water(Plant, float)
        +turnOn()
        +turnOff()
    }

    class WateringSystem {
        -List~Sprinkler~ sprinklers
        +add(Sprinkler)
        +run(List~Plant~, float)
    }

    class Randomizer {
        -Random rand
        -long seed
        +chance(float) boolean
        +range(float, float) float
        +pickTargetFor(Insect, List~Plant~) Plant
        +nextWeather(Weather, List, float) Weather
    }

    class GardenLog {
        <<static>>
        -BufferedWriter out
        +event(String, String, String)$
        +tally(String, String, String)$
        +clock(float, String)$
        +close()$
    }

    class Compositor {
        -Path path
        +Compositor(points)
        +getPath() Path
    }

    class Shapes {
        <<static>>
        +float[][] GRASS
        +float[][] TRUNK
        +float[][] LEAF
        +float[][] APPLE
        +toPoints(float[][])$
    }

    Group <|-- GardenSimBase
    GardenSimBase <|-- Plant
    GardenSimBase <|-- Insect
    GardenSimBase <|-- Fruit
    GardenSimBase <|-- Leaf
    GardenSimBase <|-- Weather
    GardenSimBase <|-- GardenClock
    GardenSimBase <|-- Garden
    GardenSimBase <|-- Sprinkler

    Plant <|-- Grass
    Plant <|-- Cactus
    Plant <|-- Rose
    Plant <|-- CherryBlossom
    Plant <|-- AppleTree
    Plant <|-- Bamboo

    Insect <|-- Bee
    Insect <|-- Beetle
    Insect <|-- Caterpillar

    Weather <|-- Sunny
    Weather <|-- Rainy
    Weather <|-- Cloudy

    Plant "1" *-- "0..*" Fruit : bears
    Plant "1" *-- "0..*" Leaf : bears
    Garden "1" *-- "0..*" Plant : holds
    Garden "1" *-- "0..*" Insect : holds
    Garden "1" *-- "1" GardenClock : owns
    Garden "1" *-- "1" WateringSystem : owns
    Garden "1" *-- "1" Randomizer : owns
    Garden "1" o-- "1" Weather : current
    WateringSystem "1" *-- "0..*" Sprinkler : delegates to
    Insect ..> Plant : feeds on
    Insect ..> Fruit : perches on
    Plant ..> Compositor : builds art
    Compositor ..> Shapes : outline points
    GardenSimBase ..> GardenLog : records
```

Every object in the garden is a `GardenSimBase`, which is a JavaFX `Group`.
That is why anything can be drawn, positioned and nested without a separate
view class per type.

## Sequence: one simulated day

```mermaid
sequenceDiagram
    participant App as GardenApp
    participant G as Garden
    participant C as GardenClock
    participant R as Randomizer
    participant W as Weather
    participant WS as WateringSystem
    participant P as Plant
    participant I as Insect
    participant L as GardenLog

    App->>G: tick()
    G->>C: tick()
    C-->>G: day
    G->>L: clock(day, phase)
    G->>R: nextWeather(current, climate, chance)
    R-->>G: weather
    opt weather changed
        G->>L: event(WEATHER, ...)
    end
    G->>R: chance(sprinklerFails) per sprinkler
    opt not raining
        G->>WS: run(plants, day)
        WS->>P: water(day) via each active Sprinkler
        WS->>L: event(WATER, coverage)
    end
    loop every plant
        G->>W: apply(plant, day)
        W->>P: water(day) if rainfall > 0
        G->>P: update(day)
        P->>P: grow(), then refresh()
        opt fruit ripened or plant died
            P->>L: event / tally
        end
    end
    loop every insect
        G->>R: pickTargetFor(insect, plants)
        G->>I: move(target, day)
        alt arrived
            I->>P: feed(plant, day)
            I->>L: event(PEST, ...)
        else travelling
            I->>I: step(), species specific
        end
        G->>I: update(day)
    end
```

Order matters: watering happens before plants check `waterTolerance`, or
everything dies of thirst on the first dry day.

## Use cases

```mermaid
graph LR
    gardener((Gardener))
    script((Grading script))

    gardener --- uc1[Watch the garden grow]
    gardener --- uc2[Harvest fruit]
    gardener --- uc3[Prune a plant]
    gardener --- uc4[Spray for pests]
    gardener --- uc5[Add a plant]
    gardener --- uc6[Read the log]

    script --- a1[initializeGarden]
    script --- a2[getPlants]
    script --- a3[rain / temperature / parasite]
    script --- a4[getState]
```

`uc2` to `uc5` are the gardener actions that exist in the model but are not
wired to any control yet. `a1` to `a4` are the grading API, not started.
Both are listed in RUN.md under Still to do.

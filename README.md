# gardensim

A garden simulator in Java and JavaFX. Plants grow, need water, get pests and die; sprinklers, weather and pest control keep the garden going without any input.

![The garden](docs/garden.png)

## Run

Needs Java 25.

```
./mvnw javafx:run
```

The controls at the top change the speed, sprinklers, rain, temperature, pests and spraying. Everything that happens is written to `garden-log.txt`.

## Grading API

`GardenSimulationAPI` runs the same garden with no window. It reads `garden-config.json` and writes `log.txt`. One real hour is one simulated day.

## Code

- `base/`: shared classes: `GardenSimBase`, `Plant`, `Insect`, `Weather`, clock, log
- `plants/`, `insects/`, `weather/`: the species
- `garden/`: `Garden`, which runs each simulated day
- `watering/`, `pestcontrol/`: the two modules

Slides for the OOP class: `docs/oop-slides.html`. Open it in a browser; arrow keys move between slides, `f` for full screen.

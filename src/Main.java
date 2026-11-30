//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

/*
Various Object Types (a.k.a classes)

Garden (Container of everything, also encapsulates the UI).

Plant (This is the parent class)
Different Plants (Subclasses of Plant)

Insect (Parent Class)
Various Insects (Subclass)

Watering System (Delegates to various sprinklers, say using an Array)
Sprinkler (No parent class since sprinklers are only of one type)

Sensor System (Delegates to various sensors, say using an Array)
Sensor (Parent Class)
Various Sensors (There can be different sensor for different things.)


Logging System:
Keeps track of various actions, time, object that triggered it.
This should be composable with the classes, so any object doing an action (calling a method),
inherently calls the logging class.
The logging class wraps the Java standard library's logging system.
Logs should be informative enough so that if we replay the logs we can reconstruct all the systems.
We also need the logs to be thread safe since if each sensor or sprinkler executing at the same time
don't corrupt the logs.
We will keep the logs in memory and write them to a file as a single append operation in the end.
OR we can also write it to SQLite.


*/


void main() {

}

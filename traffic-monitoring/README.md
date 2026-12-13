# PDP 2: Traffic monitoring simulation with design patterns

The starting point was a colleague's prototype with three device types (pedestrian presence sensor, vehicle presence sensor, traffic light sensor/actuator) and one hard-wired single traffic light simulation that printed straight to the console. I redesigned it around three patterns: Observer, Strategy and a variant of Factory Method.

Build and run with Maven (Java 21):

```bash
mvn compile exec:java   # runs trafficmonitoring.main.Main with both simulations
mvn test                # runs all JUnit 5 tests
```

In Eclipse, import it with File → Import → Existing Maven Projects. Existing Projects into Workspace also works because `.project` and `.classpath` are included.

The class diagram is `uml/traffic-monitoring-system.puml`, and the rendered version is `uml/Traffic-Monitoring-System.svg`. Every element has a stereotype for its role in a pattern, such as `<<Subject>>`, `<<ConcreteObserver>>`, `<<Context>>`, `<<ConcreteStrategy>>`, `<<Factory>>` or `<<Product>>`.

## Task 1: Observer

A device that changes state calls `notifyStateChange(message)`, and that call goes to an `ObservableSubject` (the Subject). Devices do not print anything themselves. The Observer interface is `SystemObserver`, with two events: `onDeviceStateChanged(device, message)` and `onSimulationStep(step, stateName)`.

`ConsoleObserver` prints each event on its own line. `HistoryObserver` stores the events as strings so they can be checked later, mainly through `containsEvent` and `getEventHistory`.

I used the history observer to make the simulation tests stricter. Instead of only checking that some event happened, they compare exact event sequences, for example one full cycle of the single traffic light or the switch from North-South to East-West. A few tests also attach an extra observer that checks a safety rule after every device event, such as "pedestrians never have green while vehicles don't have red". `ObserverTest` tests the observers on their own: attaching, detaching, attaching the same observer twice, event order, the copy returned by `getEventHistory`, clearing the history, and what `ConsoleObserver` prints.

## Task 2: Generic simulation with Strategy

I picked Strategy. The simulations differ in their algorithm, meaning which devices exist and how they change from step to step, but running the steps and notifying observers works the same way for all of them. Facade would only put a simpler interface in front of existing classes, and it wouldn't let me plug in new simulations. Adapter converts one interface into another, and there is no incompatible interface here.

`Simulator` is the Context. It holds a `SimulatorStrategy`, and `simulate(steps)` sends a step event before each step and then calls `strategy.executeStep(step)`. `setStrategy` swaps the strategy at runtime.

`SingleTrafficLightSimulation` is the prototype's logic moved into a strategy. `FourWayIntersectionSimulation` gets by with the existing device types: four vehicle sensors and four traffic lights for the North-South and East-West directions. Both have their own test class that works through the history observer.

## Task 3: Device creation with a Factory Method variant

Every device needs some setup when it is created, so strategies get their devices from `DeviceFactory`. The factory sits in the same package as the devices, and the device constructors are package-private, so code outside that package cannot create a device without going through the factory. The factory has one method per product: `createPedestrianSensor`, `createVehicleSensor` and `createTrafficLight`. That's why I call it a variant of Factory Method. There are no subclasses overriding one abstract creation method; a single class has a factory method for each concrete product. The strategies are the clients and receive the factory in `initializeDevices(factory)`.

When the factory creates a device, it connects it to the observable subject (the simulator) so its changes reach every observer. It also rejects a name that is already taken, since names are how devices show up in event messages, and it remembers the device so `getCreatedDevices()` and `findDevice(name)` can return it later.

`DeviceFactoryTest` checks each create method, that new devices notify observers, name validation, the device registry, and that `setStrategy` gives the new strategy a fresh factory.

## Task 4: UML

The PlantUML diagram shows the final design with all classes, attributes, operations and relations, plus a legend for the stereotypes. `Simulator` has two of them: `<<Context>>` for Strategy, and `<<ConcreteSubject>>` for Observer because it extends `ObservableSubject`.

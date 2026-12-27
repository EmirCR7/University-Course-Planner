# University Course Planner (Data Structures Term Project)

A console-based Java application that models university courses and prerequisites as a directed graph using the **Princeton Algorithms, 4th Edition (`algs4`)** library.

## Features
- Add and remove courses and prerequisite relationships
- View direct prerequisites of any course
- Generate valid course completion orders using **DFS-based Topological Sort (`algs4` `Topological`)** and an independently implemented **Kahn's Algorithm (`KahnTopological`)**
- Detect and display circular prerequisites (`DirectedCycle`)
- Check eligible courses based on completed courses
- Benchmark DFS vs. Kahn's Algorithm across increasing DAG sizes

## Project Structure
- `Course.java` — Course model (code and name)
- `KahnTopological.java` — Queue-based topological sort implemented from scratch
- `CoursePlanner.java` — Core graph logic using `Digraph`, `LinearProbingHashST`, `DirectedCycle`, `Topological`
- `Main.java` — Interactive console menu
- `PerformanceBenchmark.java` — DFS vs. Kahn execution time benchmark
- `data/courses.txt` — Dataset with 26 courses and 42 prerequisite relationships

## Requirements
- Java JDK 17+ (tested on JDK 21)
- Princeton `algs4.jar` library

## How to Run
1. Open the project in IntelliJ IDEA (with `algs4.jar` added to Project Libraries).
2. Update the file path in `Main.java` if needed to point to `data/courses.txt`.
3. Run `Main.java` to launch the interactive course planner.
4. Run `PerformanceBenchmark.java` to reproduce the DFS vs. Kahn benchmark table.
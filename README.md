# SchedulerSim - CPU Scheduling Simulator

> ADA Course Project

A JavaFX desktop application that simulates five CPU scheduling algorithms with animated Gantt charts, per-process metrics, and a side-by-side comparison mode.

---

## Algorithms Implemented

| Algorithm | Type | Paradigm | Time Complexity |
|-----------|------|----------|-----------------|
| FCFS | Non-preemptive | Greedy (arrival order) | O(n log n) |
| SJF | Non-preemptive | Greedy (shortest burst) | O(n log n) |
| SRTF | Preemptive | Greedy + preemption | O(n log n) |
| Round Robin | Preemptive | Queue-based, time-sliced | O(n·T/q) |
| Priority | Non-preemptive | Greedy (highest priority) | O(n log n) |

---

## Prerequisites

- **Java JDK 17 or higher** — download from https://adoptium.net  
  *(JDK 21 recommended)*
- **Apache Maven 3.8+** — download from https://maven.apache.org/download.cgi

---

## How to Run

### Windows
```
run.bat
```

### Manual
```bash
mvn javafx:run
```
---

## Project Structure

```
SchedulerSim/
├── pom.xml
├── run.sh
└── src/main/java/com/schedulersim/
    ├── model/
    │   ├── Process.java             Process data (PID, AT, BT, Priority)
    │   ├── GanttEntry.java          Single Gantt block [start, end)
    │   └── ScheduleResult.java      Full result: Gantt + metrics
    ├── algorithm/
    │   ├── Scheduler.java           Interface for all algorithms
    │   ├── AbstractScheduler.java   Shared helpers (merge, buildResult)
    │   ├── FCFSScheduler.java       First Come First Serve
    │   ├── SJFScheduler.java        Shortest Job First
    │   ├── SRTFScheduler.java       Shortest Remaining Time First
    │   ├── RoundRobinScheduler.java Round Robin
    │   └── PriorityScheduler.java   Priority Scheduling
    ├── ui/
    │   ├── MainApp.java             JavaFX Application entry point
    │   └── MainController.java      UI controller (all view logic)
    └── util/
        ├── ProcessTableEntry.java   Observable bean for input table
        └── CompareRow.java          Row bean for comparison table
```

---

## Features

- **Add / edit processes** — inline editable table (double-click cells)
- **5 algorithms** — switch via dropdown; quantum field shows only for Round Robin
- **Gantt chart** — color-coded blocks with duration labels and timeline
- **Metrics tab** — avg waiting time, turnaround, response time, CPU utilization, throughput
- **Compare All** — run all 5 algorithms on the same process set in one click
- **Algorithm Info tab** — paradigm, complexity, and notes for each algorithm
- **Sample data** — preloaded on launch for instant demo

---

## Design Techniques 

### 1. Greedy Algorithm Design
FCFS, SJF, and Priority all follow the **greedy paradigm**: at each scheduling decision point, pick the locally optimal process (earliest arrival / shortest burst / highest priority). The greedy choice is never reconsidered.

**SJF optimality proof sketch:** Among all non-preemptive algorithms, SJF minimises average waiting time. If process Pᵢ with burst bᵢ runs before Pⱼ with burst bⱼ < bᵢ, swapping them reduces Pⱼ's waiting time by bᵢ and increases Pᵢ's by bⱼ, net change = bⱼ − bᵢ < 0. So swapping is always better until shortest runs first.

### 2. Preemptive vs Non-Preemptive
SRTF shows how adding preemption to SJF achieves optimal average waiting time even across all preemptive algorithms, at the cost of higher context-switch overhead.

### 3. Priority Queue (Min-Heap)
SJF, SRTF, and Priority use `java.util.PriorityQueue` — a min-heap, to always extract the minimum-key process in **O(log n)**. Without a heap, each scheduling step would be O(n), making the whole algorithm O(n²).

### 4. Queue-Based Design (Round Robin)
RR uses a `LinkedList` as a FIFO ready queue. The time-quantum parameter trades off **response time** (smaller q) vs **context-switch overhead** (larger q). When q → ∞, RR degenerates to FCFS.

### 5. Algorithm Comparison Framework
The `Scheduler` interface enables polymorphic execution, the Compare tab runs all five implementations on the same input through one loop, enabling direct empirical comparison alongside the theoretical analysis.

---

## Metrics Definitions

| Metric | Formula |
|--------|---------|
| Completion Time (CT) | Time when process finishes |
| Turnaround Time (TAT) | CT − Arrival Time |
| Waiting Time (WT) | TAT − Burst Time |
| Response Time (RT) | First CPU start − Arrival Time |
| CPU Utilization | Total burst / Makespan × 100% |
| Throughput | n processes / Makespan |

---

## Sample Test Cases

### Test 1 — Basic (FCFS)
| PID | Arrival | Burst | Priority |
|-----|---------|-------|----------|
| P1  | 0 | 6 | 2 |
| P2  | 1 | 4 | 1 |
| P3  | 2 | 2 | 3 |
| P4  | 3 | 5 | 1 |
| P5  | 4 | 3 | 2 |

Expected FCFS order: P1→P2→P3→P4→P5, avg WT ≈ 5.4

### Test 2 — Convoy Effect
| PID | Arrival | Burst | Priority |
|-----|---------|-------|----------|
| P1  | 0 | 20 | 1 |
| P2  | 1 | 2  | 2 |
| P3  | 2 | 2  | 2 |

In FCFS: P2 and P3 wait 19+ units (convoy). In SJF: P2, P3 run first, avg WT much lower.

### Test 3 — Round Robin starvation prevention
Use P1 burst=10, P2 burst=10, P3 burst=10, all arrival=0, quantum=3.
All three share CPU fairly, no starvation.
package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;

import java.util.*;

/**
 * Round Robin (RR) — preemptive, time-sliced.
 *
 * Design paradigm: Queue-based cyclic dispatch with time quantum.
 * Time complexity:  O(n · T/q) where T = total burst time, q = quantum.
 *                   O(n) passes over the ready queue.
 * Space complexity: O(n)
 *
 * Properties:
 *   - Fair: every process gets equal CPU time slices.
 *   - Good response time for interactive systems.
 *   - High context-switch overhead when quantum is very small.
 *   - Performance degrades to FCFS when quantum ≥ max burst time.
 *
 * Implementation note: When a process arrives at the exact same time a
 * running process is preempted, the newly arrived process enters the queue
 * AFTER the preempted process (standard textbook behaviour).
 */
public class RoundRobinScheduler extends AbstractScheduler {

    @Override public String getName()          { return "Round Robin"; }
    @Override public String getDescription()   { return "Preemptive · Queue-based · Fixed time quantum"; }
    @Override public String getTimeComplexity(){ return "O(n·T/q)"; }

    @Override
    public ScheduleResult schedule(List<Process> processes, int quantum) {
        if (quantum <= 0) quantum = 2;

        List<Process> sortedByArrival = new ArrayList<>(processes);
        sortedByArrival.sort(Comparator.comparingInt(Process::getArrivalTime)
                                       .thenComparing(Process::getPid));

        Map<String, Integer> remaining  = new LinkedHashMap<>();
        for (Process p : processes) remaining.put(p.getPid(), p.getBurstTime());

        List<GanttEntry>     rawGantt   = new ArrayList<>();
        Map<String, Integer> completion = new LinkedHashMap<>();
        Map<String, Integer> firstStart = new LinkedHashMap<>();

        Queue<Process> readyQueue = new LinkedList<>();
        int time = 0;
        int idx  = 0;  // pointer into sortedByArrival

        // Seed: enqueue first batch that arrives at t=0 (or first arrival)
        if (!sortedByArrival.isEmpty()) {
            time = sortedByArrival.get(0).getArrivalTime();
            while (idx < sortedByArrival.size()
                   && sortedByArrival.get(idx).getArrivalTime() <= time) {
                readyQueue.add(sortedByArrival.get(idx++));
            }
        }

        while (!readyQueue.isEmpty() || idx < sortedByArrival.size()) {
            if (readyQueue.isEmpty()) {
                time = sortedByArrival.get(idx).getArrivalTime();
                while (idx < sortedByArrival.size()
                       && sortedByArrival.get(idx).getArrivalTime() <= time) {
                    readyQueue.add(sortedByArrival.get(idx++));
                }
                continue;
            }

            Process p    = readyQueue.poll();
            int rem      = remaining.get(p.getPid());
            int run      = Math.min(quantum, rem);
            int start    = time;
            int end      = time + run;

            firstStart.putIfAbsent(p.getPid(), start);
            rawGantt.add(new GanttEntry(p.getPid(), start, end));
            remaining.put(p.getPid(), rem - run);
            time = end;

            // Enqueue processes that arrived during this slice
            while (idx < sortedByArrival.size()
                   && sortedByArrival.get(idx).getArrivalTime() <= time) {
                readyQueue.add(sortedByArrival.get(idx++));
            }

            if (remaining.get(p.getPid()) > 0) {
                readyQueue.add(p);   // re-queue at tail
            } else {
                completion.put(p.getPid(), time);
            }
        }

        return buildResult(merge(rawGantt), completion, firstStart, processes);
    }
}

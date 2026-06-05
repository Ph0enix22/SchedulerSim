package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;

import java.util.*;

/**
 * Shortest Remaining Time First (SRTF) — preemptive SJF.
 *
 * Design paradigm: Greedy with preemption.
 * Time complexity:  O(n² ) worst-case (event-driven simulation, up to n preemptions each).
 *                   With event list: O(n log n).
 * Space complexity: O(n)
 *
 * Properties:
 *   - Optimal for average waiting time among ALL (even preemptive) algorithms.
 *   - High context-switch overhead in practice.
 *   - Severe starvation risk for long processes.
 *
 * Simulation strategy: event-driven — only tick at arrival/completion events,
 * not every unit of time. This keeps the algorithm efficient for large inputs.
 */
public class SRTFScheduler extends AbstractScheduler {

    @Override public String getName()          { return "SRTF"; }
    @Override public String getDescription()   { return "Preemptive SJF · Greedy · Shortest remaining time"; }
    @Override public String getTimeComplexity(){ return "O(n log n)"; }

    @Override
    public ScheduleResult schedule(List<Process> processes, int quantum) {
        // Track remaining burst for each process
        Map<String, Integer> remaining = new LinkedHashMap<>();
        for (Process p : processes) remaining.put(p.getPid(), p.getBurstTime());

        // Collect all event times: arrivals + we'll add completions as we go
        TreeSet<Integer> events = new TreeSet<>();
        for (Process p : processes) events.add(p.getArrivalTime());

        // Min-heap on remaining burst
        PriorityQueue<Process> ready = new PriorityQueue<>(
            Comparator.comparingInt((Process p) -> remaining.get(p.getPid()))
                      .thenComparingInt(Process::getArrivalTime)
                      .thenComparing(Process::getPid)
        );

        List<GanttEntry>     rawGantt    = new ArrayList<>();
        Map<String, Integer> completion  = new LinkedHashMap<>();
        Map<String, Integer> firstStart  = new LinkedHashMap<>();
        Set<String>          arrived     = new HashSet<>();

        List<Process> sortedByArrival = new ArrayList<>(processes);
        sortedByArrival.sort(Comparator.comparingInt(Process::getArrivalTime));

        int time = sortedByArrival.get(0).getArrivalTime();
        int done = 0;

        while (done < processes.size()) {
            // Enqueue all processes that have arrived by 'time'
            for (Process p : sortedByArrival) {
                if (p.getArrivalTime() <= time && !arrived.contains(p.getPid())
                    && remaining.get(p.getPid()) > 0) {
                    ready.add(p);
                    arrived.add(p.getPid());
                }
            }

            if (ready.isEmpty()) {
                // Jump to next arrival
                for (Process p : sortedByArrival) {
                    if (!arrived.contains(p.getPid())) {
                        time = p.getArrivalTime();
                        break;
                    }
                }
                continue;
            }

            // Pick process with shortest remaining time
            // Must rebuild heap since remaining[] may have changed
            List<Process> readyList = new ArrayList<>(ready);
            ready.clear();
            ready.addAll(readyList);  // re-heapify with updated comparator state

            Process current = ready.poll();
            firstStart.putIfAbsent(current.getPid(), time);

            // Find the next event: next arrival or current process completion
            int nextArrival = Integer.MAX_VALUE;
            for (Process p : sortedByArrival) {
                if (!arrived.contains(p.getPid())) {
                    nextArrival = p.getArrivalTime();
                    break;
                }
            }
            int remBurst   = remaining.get(current.getPid());
            int runUntil   = Math.min(time + remBurst, nextArrival);
            int actualRun  = runUntil - time;

            rawGantt.add(new GanttEntry(current.getPid(), time, runUntil));
            remaining.put(current.getPid(), remBurst - actualRun);
            time = runUntil;

            if (remaining.get(current.getPid()) == 0) {
                completion.put(current.getPid(), time);
                done++;
            } else {
                // Put back with updated remaining (re-add to rebuild order)
                ready.add(current);
            }
        }

        return buildResult(merge(rawGantt), completion, firstStart, processes);
    }
}

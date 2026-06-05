package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;

import java.util.*;

/**
 * Shortest Job First (SJF) — non-preemptive.
 *
 * Design paradigm: Greedy (always pick shortest available burst).
 * Time complexity:  O(n²) — at each time step scan remaining ready queue.
 *                   Can be improved to O(n log n) with a min-heap;
 *                   we use a PriorityQueue here for O(n log n).
 * Space complexity: O(n)
 *
 * Properties:
 *   - Provably optimal for average waiting time among non-preemptive algorithms.
 *   - Requires knowledge of burst time upfront (not realistic in practice).
 *   - Can cause starvation of long processes.
 */
public class SJFScheduler extends AbstractScheduler {

    @Override public String getName()          { return "SJF"; }
    @Override public String getDescription()   { return "Non-preemptive · Greedy · Shortest burst first"; }
    @Override public String getTimeComplexity(){ return "O(n log n)"; }

    @Override
    public ScheduleResult schedule(List<Process> processes, int quantum) {
        // Min-heap on (burstTime, arrivalTime, pid) for tie-breaking
        PriorityQueue<Process> ready = new PriorityQueue<>(
            Comparator.comparingInt(Process::getBurstTime)
                      .thenComparingInt(Process::getArrivalTime)
                      .thenComparing(Process::getPid)
        );

        List<Process> remaining = new ArrayList<>(processes);
        remaining.sort(Comparator.comparingInt(Process::getArrivalTime));

        List<GanttEntry>     rawGantt   = new ArrayList<>();
        Map<String, Integer> completion = new LinkedHashMap<>();
        Map<String, Integer> firstStart = new LinkedHashMap<>();

        int time = 0;
        int idx  = 0;  // pointer into arrival-sorted list

        while (!ready.isEmpty() || idx < remaining.size()) {
            // Add all processes that have arrived by current time
            while (idx < remaining.size() && remaining.get(idx).getArrivalTime() <= time) {
                ready.add(remaining.get(idx++));
            }

            if (ready.isEmpty()) {
                // CPU idle — jump to next arrival
                time = remaining.get(idx).getArrivalTime();
                continue;
            }

            Process p     = ready.poll();
            int start     = time;
            int end       = time + p.getBurstTime();
            firstStart.put(p.getPid(), start);
            rawGantt.add(new GanttEntry(p.getPid(), start, end));
            completion.put(p.getPid(), end);
            time = end;

            // Add any processes that arrived while p was running
            while (idx < remaining.size() && remaining.get(idx).getArrivalTime() <= time) {
                ready.add(remaining.get(idx++));
            }
        }

        return buildResult(merge(rawGantt), completion, firstStart, processes);
    }
}

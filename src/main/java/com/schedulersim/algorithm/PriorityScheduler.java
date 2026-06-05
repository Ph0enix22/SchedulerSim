package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;

import java.util.*;

/**
 * Priority Scheduling — non-preemptive.
 * Lower priority number = higher priority (1 is highest).
 *
 * Design paradigm: Greedy (always dispatch the highest-priority ready process).
 * Time complexity:  O(n log n) — min-heap for ready queue.
 * Space complexity: O(n)
 *
 * Properties:
 *   - Flexible: can model real-time or importance-based scheduling.
 *   - Risk of indefinite starvation for low-priority processes.
 *   - Ageing (gradually increasing priority) mitigates starvation — not implemented
 *     here for simplicity but worth noting in the ADA report.
 */
public class PriorityScheduler extends AbstractScheduler {

    @Override public String getName()          { return "Priority"; }
    @Override public String getDescription()   { return "Non-preemptive · Greedy · Highest priority first"; }
    @Override public String getTimeComplexity(){ return "O(n log n)"; }

    @Override
    public ScheduleResult schedule(List<Process> processes, int quantum) {
        // Min-heap: lower priority number = served first; tie-break on arrival, then pid
        PriorityQueue<Process> ready = new PriorityQueue<>(
            Comparator.comparingInt(Process::getPriority)
                      .thenComparingInt(Process::getArrivalTime)
                      .thenComparing(Process::getPid)
        );

        List<Process> sortedByArrival = new ArrayList<>(processes);
        sortedByArrival.sort(Comparator.comparingInt(Process::getArrivalTime));

        List<GanttEntry>     rawGantt   = new ArrayList<>();
        Map<String, Integer> completion = new LinkedHashMap<>();
        Map<String, Integer> firstStart = new LinkedHashMap<>();

        int time = 0;
        int idx  = 0;

        while (!ready.isEmpty() || idx < sortedByArrival.size()) {
            // Enqueue all arrived processes
            while (idx < sortedByArrival.size()
                   && sortedByArrival.get(idx).getArrivalTime() <= time) {
                ready.add(sortedByArrival.get(idx++));
            }

            if (ready.isEmpty()) {
                time = sortedByArrival.get(idx).getArrivalTime();
                continue;
            }

            Process p = ready.poll();
            int start = time;
            int end   = time + p.getBurstTime();

            firstStart.put(p.getPid(), start);
            rawGantt.add(new GanttEntry(p.getPid(), start, end));
            completion.put(p.getPid(), end);
            time = end;

            // Pick up any processes that arrived while p was running
            while (idx < sortedByArrival.size()
                   && sortedByArrival.get(idx).getArrivalTime() <= time) {
                ready.add(sortedByArrival.get(idx++));
            }
        }

        return buildResult(merge(rawGantt), completion, firstStart, processes);
    }
}

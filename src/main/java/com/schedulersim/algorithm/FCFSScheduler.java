package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;

import java.util.*;

/**
 * First Come First Serve (FCFS) — non-preemptive.
 *
 * Design paradigm: Greedy (serve in arrival order).
 * Time complexity:  O(n log n) — dominated by the sort on arrival time.
 * Space complexity: O(n)
 *
 * Properties:
 *   - Simple, fair in arrival order.
 *   - Suffers from convoy effect: long process blocks shorter ones.
 *   - NOT optimal for average waiting time.
 */
public class FCFSScheduler extends AbstractScheduler {

    @Override public String getName()         { return "FCFS"; }
    @Override public String getDescription()  { return "Non-preemptive · Greedy · Serve in arrival order"; }
    @Override public String getTimeComplexity(){ return "O(n log n)"; }

    @Override
    public ScheduleResult schedule(List<Process> processes, int quantum) {
        // Sort by arrival time; tie-break on pid for determinism
        List<Process> sorted = new ArrayList<>(processes);
        sorted.sort(Comparator.comparingInt(Process::getArrivalTime)
                              .thenComparing(Process::getPid));

        List<GanttEntry>       rawGantt    = new ArrayList<>();
        Map<String, Integer>   completion  = new LinkedHashMap<>();
        Map<String, Integer>   firstStart  = new LinkedHashMap<>();
        int time = 0;

        for (Process p : sorted) {
            // CPU sits idle if process hasn't arrived yet
            if (time < p.getArrivalTime()) time = p.getArrivalTime();

            int start = time;
            int end   = time + p.getBurstTime();
            firstStart.put(p.getPid(), start);
            rawGantt.add(new GanttEntry(p.getPid(), start, end));
            completion.put(p.getPid(), end);
            time = end;
        }

        return buildResult(merge(rawGantt), completion, firstStart, processes);
    }
}

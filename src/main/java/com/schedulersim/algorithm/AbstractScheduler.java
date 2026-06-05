package com.schedulersim.algorithm;

import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;
import com.schedulersim.model.ScheduleResult.ProcessMetrics;

import java.util.*;

/**
 * Shared helpers for building ScheduleResult from raw gantt + completion maps.
 * All algorithm classes extend this.
 */
public abstract class AbstractScheduler implements Scheduler {

    /**
     * Merge consecutive gantt entries with the same pid for cleaner display.
     */
    protected List<GanttEntry> merge(List<GanttEntry> raw) {
        if (raw.isEmpty()) return raw;
        List<GanttEntry> merged = new ArrayList<>();
        GanttEntry cur = raw.get(0);
        for (int i = 1; i < raw.size(); i++) {
            GanttEntry next = raw.get(i);
            if (next.getPid().equals(cur.getPid()) && next.getStart() == cur.getEnd()) {
                cur = new GanttEntry(cur.getPid(), cur.getStart(), next.getEnd());
            } else {
                merged.add(cur);
                cur = next;
            }
        }
        merged.add(cur);
        return merged;
    }

    /**
     * Build the ScheduleResult from:
     *   - merged gantt list
     *   - map of pid → completion time
     *   - map of pid → first start time
     *   - original processes (for AT, BT lookup)
     */
    protected ScheduleResult buildResult(List<GanttEntry> gantt,
                                         Map<String, Integer> completionMap,
                                         Map<String, Integer> firstStartMap,
                                         List<Process> processes) {
        List<ProcessMetrics> metrics = new ArrayList<>();
        int totalBurst = 0;
        for (Process p : processes) {
            int ct    = completionMap.get(p.getPid());
            int fs    = firstStartMap.get(p.getPid());
            metrics.add(new ProcessMetrics(p.getPid(), p.getArrivalTime(),
                                           p.getBurstTime(), ct, fs));
            totalBurst += p.getBurstTime();
        }
        int makespan = gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).getEnd();
        return new ScheduleResult(gantt, metrics, totalBurst, makespan);
    }
}

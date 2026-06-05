package com.schedulersim.algorithm;

import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;
import java.util.List;

/**
 * Contract for all scheduling algorithms.
 * Each implementation is stateless — schedule() creates fresh state per call.
 */
public interface Scheduler {
    /** Human-readable name shown in the UI */
    String getName();

    /** One-line description of the design paradigm */
    String getDescription();

    /** Time complexity string, e.g. "O(n²)" */
    String getTimeComplexity();

    /**
     * Run the algorithm on the given process list.
     * Implementations must NOT mutate the Process objects.
     *
     * @param processes  input processes (unordered)
     * @param quantum    time quantum — used only by Round Robin, ignored otherwise
     * @return           complete schedule result with Gantt + metrics
     */
    ScheduleResult schedule(List<Process> processes, int quantum);
}

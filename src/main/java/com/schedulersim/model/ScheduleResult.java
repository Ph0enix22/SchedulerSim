package com.schedulersim.model;

import java.util.List;

/*
 Complete result of running a scheduling algorithm:
 the Gantt sequence and per-process computed metrics.
*/
public class ScheduleResult {

    /* Per-process metrics row */
    public static class ProcessMetrics {
        public final String pid;
        public final int arrivalTime;
        public final int burstTime;
        public final int completionTime;
        public final int turnaroundTime;   // CT - AT
        public final int waitingTime;      // TAT - BT
        public final int responseTime;     // first start - AT

        public ProcessMetrics(String pid, int at, int bt, int ct, int firstStart) {
            this.pid            = pid;
            this.arrivalTime    = at;
            this.burstTime      = bt;
            this.completionTime = ct;
            this.turnaroundTime = ct - at;
            this.waitingTime    = turnaroundTime - bt;
            this.responseTime   = firstStart - at;
        }
    }

    private final List<GanttEntry> gantt;
    private final List<ProcessMetrics> metrics;
    private final double avgWaitingTime;
    private final double avgTurnaroundTime;
    private final double avgResponseTime;
    private final double cpuUtilization;   // % (excludes idle gaps)
    private final double throughput;       // processes / unit time

    public ScheduleResult(List<GanttEntry> gantt,
                          List<ProcessMetrics> metrics,
                          int totalBurst,
                          int makespan) {
        this.gantt   = gantt;
        this.metrics = metrics;

        int n = metrics.size();
        double sumWT = 0, sumTAT = 0, sumRT = 0;
        for (ProcessMetrics m : metrics) {
            sumWT  += m.waitingTime;
            sumTAT += m.turnaroundTime;
            sumRT  += m.responseTime;
        }
        this.avgWaitingTime    = sumWT  / n;
        this.avgTurnaroundTime = sumTAT / n;
        this.avgResponseTime   = sumRT  / n;
        this.cpuUtilization    = makespan > 0 ? (double) totalBurst / makespan * 100 : 0;
        this.throughput        = makespan > 0 ? (double) n / makespan : 0;
    }

    public List<GanttEntry>     getGantt()              { return gantt; }
    public List<ProcessMetrics> getMetrics()            { return metrics; }
    public double getAvgWaitingTime()                   { return avgWaitingTime; }
    public double getAvgTurnaroundTime()                { return avgTurnaroundTime; }
    public double getAvgResponseTime()                  { return avgResponseTime; }
    public double getCpuUtilization()                   { return cpuUtilization; }
    public double getThroughput()                       { return throughput; }
}

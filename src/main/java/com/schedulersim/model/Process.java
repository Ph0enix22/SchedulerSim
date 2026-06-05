package com.schedulersim.model;

/*
 Represents a process in the CPU scheduler.
 Immutable input data — algorithms work on copies.
*/
public class Process {
    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;   // lower = higher priority

    public Process(String pid, int arrivalTime, int burstTime, int priority) {
        if (arrivalTime < 0) throw new IllegalArgumentException("Arrival time cannot be negative");
        if (burstTime <= 0)  throw new IllegalArgumentException("Burst time must be > 0");
        if (priority < 1)    throw new IllegalArgumentException("Priority must be >= 1");
        this.pid         = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime   = burstTime;
        this.priority    = priority;
    }

    public String getPid()         { return pid; }
    public int getArrivalTime()    { return arrivalTime; }
    public int getBurstTime()      { return burstTime; }
    public int getPriority()       { return priority; }

    @Override public String toString() {
        return String.format("Process[%s AT=%d BT=%d PR=%d]", pid, arrivalTime, burstTime, priority);
    }
}

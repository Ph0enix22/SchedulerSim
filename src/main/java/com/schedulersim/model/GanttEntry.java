package com.schedulersim.model;

/*
 One contiguous block in the Gantt chart: process ran from [start, end).
*/
public class GanttEntry {
    private final String pid;
    private final int start;
    private final int end;

    public GanttEntry(String pid, int start, int end) {
        this.pid   = pid;
        this.start = start;
        this.end   = end;
    }

    public String getPid()  { return pid; }
    public int getStart()   { return start; }
    public int getEnd()     { return end; }
    public int getDuration(){ return end - start; }

    @Override public String toString() {
        return String.format("GanttEntry[%s %d→%d]", pid, start, end);
    }
}

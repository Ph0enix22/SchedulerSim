package com.schedulersim.util;

/*
 One row in the Compare All Algorithms table.
*/
public class CompareRow {
    public final String algorithm;
    public final String avgWait;
    public final String avgTat;
    public final String avgResponse;
    public final String cpuUtil;
    public final String throughput;

    public CompareRow(String algorithm, String avgWait, String avgTat,
                      String avgResponse, String cpuUtil, String throughput) {
        this.algorithm   = algorithm;
        this.avgWait     = avgWait;
        this.avgTat      = avgTat;
        this.avgResponse = avgResponse;
        this.cpuUtil     = cpuUtil;
        this.throughput  = throughput;
    }
}

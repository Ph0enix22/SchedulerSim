package com.schedulersim.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/*
 Observable row bean for the editable process input TableView.
*/
public class ProcessTableEntry {
    private final StringProperty pid      = new SimpleStringProperty();
    private final StringProperty arrival  = new SimpleStringProperty();
    private final StringProperty burst    = new SimpleStringProperty();
    private final StringProperty priority = new SimpleStringProperty();

    public ProcessTableEntry(String pid, String arrival, String burst, String priority) {
        this.pid.set(pid);
        this.arrival.set(arrival);
        this.burst.set(burst);
        this.priority.set(priority);
    }

    public StringProperty pidProperty()      { return pid; }
    public StringProperty arrivalProperty()  { return arrival; }
    public StringProperty burstProperty()    { return burst; }
    public StringProperty priorityProperty() { return priority; }

    public String getPid()      { return pid.get(); }
    public String getArrival()  { return arrival.get(); }
    public String getBurst()    { return burst.get(); }
    public String getPriority() { return priority.get(); }

    public void setArrival(String v)  { arrival.set(v); }
    public void setBurst(String v)    { burst.set(v); }
    public void setPriority(String v) { priority.set(v); }
}

package com.schedulersim.ui;

import com.schedulersim.algorithm.*;
import com.schedulersim.model.GanttEntry;
import com.schedulersim.model.Process;
import com.schedulersim.model.ScheduleResult;
import com.schedulersim.model.ScheduleResult.ProcessMetrics;
import com.schedulersim.util.ProcessTableEntry;
import com.schedulersim.util.CompareRow;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;

import java.net.URL;
import java.util.*;

public class MainController implements Initializable {

    // ── FXML fields ──────────────────────────────────────────────────────────
    @FXML private ComboBox<String>       algoCombo;
    @FXML private VBox                   quantumBox;
    @FXML private Spinner<Integer>       quantumSpinner;
    @FXML private TableView<ProcessTableEntry> processTable;
    @FXML private TableColumn<ProcessTableEntry, String> pidCol, atCol, btCol, prCol;
    @FXML private TableColumn<ProcessTableEntry, String> delCol;

    @FXML private VBox                   ganttContainer;
    @FXML private Label                  ganttPlaceholder;
    @FXML private HBox                   summaryCards;

    @FXML private TableView<ProcessMetrics> metricsTable;
    @FXML private TableColumn<ProcessMetrics, String> mPidCol, mAtCol, mBtCol,
                                                       mCtCol, mTatCol, mWtCol, mRtCol;

    @FXML private TableView<CompareRow>  compareTable;
    @FXML private TableColumn<CompareRow, String> cAlgoCol, cAwtCol, cTatCol,
                                                   cRtCol, cCpuCol, cThruCol;

    @FXML private VBox                   infoContainer;
    @FXML private Label                  statusLabel;
    @FXML private TabPane                resultTabs;

    // ── State ────────────────────────────────────────────────────────────────
    private final ObservableList<ProcessTableEntry> processList = FXCollections.observableArrayList();
    private int pidCounter = 1;

    private final List<Scheduler> schedulers = List.of(
        new FCFSScheduler(),
        new SJFScheduler(),
        new SRTFScheduler(),
        new RoundRobinScheduler(),
        new PriorityScheduler()
    );

    private static final String[] PALETTE = {
        "#378ADD", "#1D9E75", "#D85A30", "#D4537E", "#7F77DD",
        "#BA7517", "#639922", "#A32D2D", "#0F6E56", "#533AB7"
    };

    // ── Init ─────────────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Spinner needs a ValueFactory to work when constructed via FXML
        quantumSpinner.setValueFactory(
            new javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 2));
        setupAlgoCombo();
        setupProcessTable();
        setupMetricsTable();
        setupCompareTable();
        buildInfoTab();
        onLoadSample();   // pre-load sample data so it looks alive on launch
    }

    private void setupAlgoCombo() {
        algoCombo.setItems(FXCollections.observableArrayList(
            schedulers.stream().map(Scheduler::getName).toList()));
        algoCombo.getSelectionModel().selectFirst();
        onAlgoChanged();
    }

    @FXML private void onAlgoChanged() {
        String sel = algoCombo.getValue();
        quantumBox.setVisible("Round Robin".equals(sel));
        quantumBox.setManaged("Round Robin".equals(sel));
    }

    // ── Process input table ──────────────────────────────────────────────────
    private void setupProcessTable() {
        processTable.setItems(processList);
        processTable.setEditable(true);

        pidCol.setCellValueFactory(d -> d.getValue().pidProperty());
        atCol.setCellValueFactory(d  -> d.getValue().arrivalProperty());
        btCol.setCellValueFactory(d  -> d.getValue().burstProperty());
        prCol.setCellValueFactory(d  -> d.getValue().priorityProperty());

        atCol.setCellFactory(TextFieldTableCell.forTableColumn());
        atCol.setOnEditCommit(e -> e.getRowValue().setArrival(e.getNewValue()));

        btCol.setCellFactory(TextFieldTableCell.forTableColumn());
        btCol.setOnEditCommit(e -> e.getRowValue().setBurst(e.getNewValue()));

        prCol.setCellFactory(TextFieldTableCell.forTableColumn());
        prCol.setOnEditCommit(e -> e.getRowValue().setPriority(e.getNewValue()));

        // Delete button column
        delCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("✕");
            {
                btn.getStyleClass().add("btn-del");
                btn.setOnAction(e -> {
                    ProcessTableEntry entry = getTableView().getItems().get(getIndex());
                    processList.remove(entry);
                });
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    @FXML private void onAddProcess() {
        processList.add(new ProcessTableEntry("P" + pidCounter++, "0", "4", "1"));
        processTable.scrollTo(processList.size() - 1);
        setStatus("Process added — double-click cells to edit");
    }

    @FXML private void onLoadSample() {
        processList.clear();
        pidCounter = 1;
        int[][] data = {{0,6,2},{1,4,1},{2,2,3},{3,5,1},{4,3,2}};
        for (int[] d : data) {
            processList.add(new ProcessTableEntry("P" + pidCounter++,
                String.valueOf(d[0]), String.valueOf(d[1]), String.valueOf(d[2])));
        }
        setStatus("Sample processes loaded");
    }

    @FXML private void onClear() {
        processList.clear();
        pidCounter = 1;
        ganttContainer.getChildren().clear();
        ganttContainer.getChildren().add(ganttPlaceholder);
        summaryCards.getChildren().clear();
        metricsTable.getItems().clear();
        compareTable.getItems().clear();
        setStatus("Cleared");
    }

    // ── Run ──────────────────────────────────────────────────────────────────
    @FXML private void onRun() {
        List<Process> procs = buildProcessList();
        if (procs == null) return;

        Scheduler scheduler = schedulers.stream()
            .filter(s -> s.getName().equals(algoCombo.getValue()))
            .findFirst().orElseThrow();

        int quantum = quantumSpinner.getValue();
        try {
            ScheduleResult result = scheduler.schedule(procs, quantum);
            renderGantt(result);
            renderMetrics(result);
            resultTabs.getSelectionModel().select(0);
            setStatus("✓  " + scheduler.getName() + " simulation complete — "
                      + procs.size() + " processes, makespan = "
                      + result.getGantt().get(result.getGantt().size()-1).getEnd() + " units");
        } catch (Exception ex) {
            showError("Simulation error: " + ex.getMessage());
        }
    }

    @FXML private void onCompare() {
        List<Process> procs = buildProcessList();
        if (procs == null) return;

        int quantum = quantumSpinner.getValue();
        List<CompareRow> rows = new ArrayList<>();

        for (Scheduler s : schedulers) {
            try {
                ScheduleResult r = s.schedule(procs, quantum);
                rows.add(new CompareRow(
                    s.getName(),
                    String.format("%.2f", r.getAvgWaitingTime()),
                    String.format("%.2f", r.getAvgTurnaroundTime()),
                    String.format("%.2f", r.getAvgResponseTime()),
                    String.format("%.1f%%", r.getCpuUtilization()),
                    String.format("%.3f", r.getThroughput())
                ));
            } catch (Exception ex) {
                rows.add(new CompareRow(s.getName(), "err","err","err","err","err"));
            }
        }
        compareTable.setItems(FXCollections.observableArrayList(rows));
        resultTabs.getSelectionModel().select(2);
        setStatus("Comparison complete — all 5 algorithms ran on the same process set");
    }

    // ── Gantt chart renderer ─────────────────────────────────────────────────
    private void renderGantt(ScheduleResult result) {
        ganttContainer.getChildren().clear();

        List<GanttEntry> gantt = result.getGantt();
        if (gantt.isEmpty()) return;

        // Build PID → color map
        Map<String, String> colorMap = new LinkedHashMap<>();
        List<String> pids = gantt.stream().map(GanttEntry::getPid).distinct().toList();
        for (int i = 0; i < pids.size(); i++)
            colorMap.put(pids.get(i), PALETTE[i % PALETTE.length]);

        // Gantt row
        HBox ganttRow = new HBox(0);
        ganttRow.setMinHeight(52);
        ganttRow.setMaxHeight(52);

        int totalTime = gantt.get(gantt.size()-1).getEnd();

        for (GanttEntry e : gantt) {
            double pct  = (double) e.getDuration() / totalTime * 100;
            String color = colorMap.get(e.getPid());

            VBox block = new VBox();
            block.setAlignment(Pos.CENTER);
            block.setStyle("-fx-background-color: " + color + ";"
                         + "-fx-border-color: rgba(255,255,255,0.25);"
                         + "-fx-border-width: 0 1 0 0;");
            block.prefWidthProperty().bind(ganttRow.widthProperty().multiply(pct / 100.0));
            block.setMinWidth(28);

            Label pidLbl = new Label(e.getPid());
            pidLbl.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
            Label durLbl = new Label(e.getDuration() + "u");
            durLbl.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 10px;");
            block.getChildren().addAll(pidLbl, durLbl);
            ganttRow.getChildren().add(block);
        }

        // Timeline row
        HBox timeline = new HBox(0);
        for (GanttEntry e : gantt) {
            double pct = (double) e.getDuration() / totalTime * 100;
            Label tick = new Label(String.valueOf(e.getStart()));
            tick.setStyle("-fx-font-size: 11px; -fx-text-fill: #5A5A72;"
                        + "-fx-border-color: rgba(0,0,0,0.10);"
                        + "-fx-border-width: 0 0 0 1; -fx-padding: 2 0 0 3;");
            tick.prefWidthProperty().bind(timeline.widthProperty().multiply(pct / 100.0));
            tick.setMinWidth(28);
            timeline.getChildren().add(tick);
        }
        // Final end tick
        Label endTick = new Label(String.valueOf(totalTime));
        endTick.setStyle("-fx-font-size: 11px; -fx-text-fill: #5A5A72; -fx-padding: 2 0 0 2;");
        timeline.getChildren().add(endTick);

        // Legend
        HBox legend = new HBox(12);
        legend.setAlignment(Pos.CENTER_LEFT);
        for (Map.Entry<String, String> entry : colorMap.entrySet()) {
            HBox item = new HBox(5);
            item.setAlignment(Pos.CENTER_LEFT);
            Region dot = new Region();
            dot.setPrefSize(12, 12);
            dot.setStyle("-fx-background-color: " + entry.getValue() + ";"
                       + "-fx-background-radius: 3;");
            Label lbl = new Label(entry.getKey());
            lbl.setStyle("-fx-font-size: 12px;");
            item.getChildren().addAll(dot, lbl);
            legend.getChildren().add(item);
        }

        ganttContainer.getChildren().addAll(ganttRow, timeline, legend);
    }

    // ── Metrics tab ──────────────────────────────────────────────────────────
    private void setupMetricsTable() {
        mPidCol.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().pid));
        mAtCol.setCellValueFactory(d   -> new SimpleStringProperty(str(d.getValue().arrivalTime)));
        mBtCol.setCellValueFactory(d   -> new SimpleStringProperty(str(d.getValue().burstTime)));
        mCtCol.setCellValueFactory(d   -> new SimpleStringProperty(str(d.getValue().completionTime)));
        mTatCol.setCellValueFactory(d  -> new SimpleStringProperty(str(d.getValue().turnaroundTime)));
        mWtCol.setCellValueFactory(d   -> new SimpleStringProperty(str(d.getValue().waitingTime)));
        mRtCol.setCellValueFactory(d   -> new SimpleStringProperty(str(d.getValue().responseTime)));
    }

    private void renderMetrics(ScheduleResult result) {
        metricsTable.setItems(FXCollections.observableArrayList(result.getMetrics()));

        summaryCards.getChildren().clear();
        summaryCards.getChildren().addAll(
            makeCard("Avg Wait",       String.format("%.2f u", result.getAvgWaitingTime()),    "#378ADD"),
            makeCard("Avg Turnaround", String.format("%.2f u", result.getAvgTurnaroundTime()), "#1D9E75"),
            makeCard("Avg Response",   String.format("%.2f u", result.getAvgResponseTime()),   "#D85A30"),
            makeCard("CPU Utilization",String.format("%.1f%%",  result.getCpuUtilization()),   "#7F77DD"),
            makeCard("Throughput",     String.format("%.3f p/u", result.getThroughput()),       "#BA7517")
        );
    }

    private VBox makeCard(String label, String value, String accent) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #F0F0F4;"
                    + "-fx-background-radius: 8; -fx-padding: 12 14 12 14;"
                    + "-fx-border-color: " + accent + ";"
                    + "-fx-border-width: 0 0 0 3; -fx-border-radius: 0 8 8 0;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #5A5A72;");
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        card.getChildren().addAll(lbl, val);
        return card;
    }

    // ── Compare table ─────────────────────────────────────────────────────────
    private void setupCompareTable() {
        cAlgoCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().algorithm));
        cAwtCol.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().avgWait));
        cTatCol.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().avgTat));
        cRtCol.setCellValueFactory(d   -> new SimpleStringProperty(d.getValue().avgResponse));
        cCpuCol.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().cpuUtil));
        cThruCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().throughput));
    }

    // ── Info tab ──────────────────────────────────────────────────────────────
    private void buildInfoTab() {
        for (Scheduler s : schedulers) {
            VBox card = new VBox(8);
            card.setStyle("-fx-background-color: #FFFFFF;"
                        + "-fx-border-color: rgba(0,0,0,0.10);"
                        + "-fx-border-radius: 10; -fx-background-radius: 10;"
                        + "-fx-padding: 14 16 14 16;");
            VBox.setMargin(card, new javafx.geometry.Insets(0, 0, 12, 0));

            Label name = new Label(s.getName());
            name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

            Label desc = new Label(s.getDescription());
            desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #5A5A72;");

            Label complexity = new Label("Time complexity: " + s.getTimeComplexity());
            complexity.setStyle("-fx-font-size: 12px; -fx-text-fill: #9090AA; "
                              + "-fx-font-family: monospace;");

            card.getChildren().addAll(name, desc, complexity);
            infoContainer.getChildren().add(card);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private List<Process> buildProcessList() {
        if (processList.isEmpty()) {
            showError("Add at least one process before running.");
            return null;
        }
        List<Process> result = new ArrayList<>();
        for (ProcessTableEntry e : processList) {
            try {
                result.add(new Process(e.getPid(),
                    Integer.parseInt(e.getArrival().trim()),
                    Integer.parseInt(e.getBurst().trim()),
                    Integer.parseInt(e.getPriority().trim())));
            } catch (NumberFormatException ex) {
                showError("Invalid input for process " + e.getPid() + " — all fields must be integers.");
                return null;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage() + " (process " + e.getPid() + ")");
                return null;
            }
        }
        return result;
    }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    private void showError(String msg) {
        setStatus("⚠  " + msg);
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText("Input Error");
        alert.showAndWait();
    }

    private static String str(int v) { return String.valueOf(v); }
}

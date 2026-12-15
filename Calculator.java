
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Queue;

public class Calculator extends JFrame {

    // ================= COLOR THEME =================

    private static final Color BACKGROUND = new Color(34, 27, 46);
    private static final Color PANEL = new Color(48, 39, 63);
    private static final Color INPUT = new Color(63, 52, 80);
    private static final Color PURPLE = new Color(190, 165, 235);
    private static final Color SELECTED = new Color(190, 165, 235);
    private static final Color WHITE = Color.WHITE;
    private static final Color DARK_TEXT = new Color(35, 25, 48);
    private static final Color MUTED = new Color(210, 200, 225);

    private static final Font LABEL_FONT =
            new Font("Segoe UI", Font.BOLD, 14);

    private static final Font INPUT_FONT =
            new Font("Segoe UI", Font.PLAIN, 14);

    private static final Font BUTTON_FONT =
            new Font("Segoe UI", Font.BOLD, 16);

    private static final Font RESULT_FONT =
            new Font("Consolas", Font.PLAIN, 14);

    private final JTabbedPane tabs = new JTabbedPane();

    // ================= CONSTRUCTOR =================

    public Calculator() {

        setTitle("R-LOGIC | OS Algorithms Calculator");
        setSize(1150, 780);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        configureTabs();

        addStyledTab("CPU Scheduling", createCPU());
        addStyledTab("Banker's Algorithm", createBanker());
        addStyledTab("Paging", createPaging());
        addStyledTab("Page Replacement", createPageReplacement());
        addStyledTab("Segmentation", createSegmentation());
        addStyledTab("Fragmentation", createFragmentation());
        addStyledTab("Disk Scheduling", createDiskScheduling());
        addStyledTab("Multiprogramming", createMultiprogramming());

        add(tabs, BorderLayout.CENTER);
    }

    // ================= HEADER =================

    private JPanel createHeader() {

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(BACKGROUND);
    header.setBorder(new EmptyBorder(20, 25, 18, 25));

    JLabel title = new JLabel("R-Logic");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(PURPLE);

    JLabel subtitle = new JLabel(
        "Algorithmic Calculator Engine | Multi-Mode Computation"
    );

    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    subtitle.setForeground(MUTED);

    JPanel texts = new JPanel();
    texts.setBackground(BACKGROUND);
    texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

    texts.add(title);
    texts.add(Box.createVerticalStrut(6));
    texts.add(subtitle);

    header.add(texts, BorderLayout.WEST);

    return header;
}

    // ================= TAB DESIGN =================

    private void configureTabs() {

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.setBackground(PANEL);
        tabs.setForeground(WHITE);
        tabs.setOpaque(true);

        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        tabs.setUI(new BasicTabbedPaneUI() {

            @Override
            protected void installDefaults() {
                super.installDefaults();

                tabAreaInsets = new Insets(8, 10, 5, 10);
                contentBorderInsets = new Insets(2, 2, 2, 2);
            }

            @Override
            protected void paintTabBackground(
                    Graphics g,
                    int tabPlacement,
                    int tabIndex,
                    int x,
                    int y,
                    int w,
                    int h,
                    boolean isSelected) {

                g.setColor(isSelected ? SELECTED : PANEL);
                g.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 10, 10);
            }

            @Override
            protected void paintTabBorder(
                    Graphics g,
                    int tabPlacement,
                    int tabIndex,
                    int x,
                    int y,
                    int w,
                    int h,
                    boolean isSelected) {
                // Custom tab appearance
            }

            @Override
            protected void paintContentBorder(
                    Graphics g,
                    int tabPlacement,
                    int selectedIndex) {

                g.setColor(BACKGROUND);

                g.fillRect(
                        0, 0,
                        tabPane.getWidth(),
                        tabPane.getHeight()
                );
            }
        });
    }

    private void addStyledTab(String title, Component component) {

        tabs.addTab(title, component);

        int index = tabs.getTabCount() - 1;

        JLabel label = new JLabel(title);

        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(WHITE);
        label.setBackground(PANEL);
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(12, 15, 12, 15));

        tabs.setTabComponentAt(index, label);
    }

    // ================= GENERAL COMPONENTS =================

    private JPanel createPage(String description) {

        JPanel page = new JPanel();

        page.setBackground(BACKGROUND);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(22, 25, 25, 25));

        JLabel desc = new JLabel(description);

        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(desc);
        page.add(Box.createVerticalStrut(20));

        return page;
    }

    private JPanel createInputPanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(PANEL);

        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(110, 90, 135), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private GridBagConstraints constraints() {

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;

        return gbc;
    }

    private JTextField addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            String defaultValue) {

        JLabel text = new JLabel(label);

        text.setFont(LABEL_FONT);
        text.setForeground(WHITE);

        JTextField field = new JTextField(defaultValue);

        field.setFont(INPUT_FONT);
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);
        field.setBackground(INPUT);

        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(130, 108, 155), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(9, 5, 9, 15);

        panel.add(text, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(9, 5, 9, 5);

        panel.add(field, gbc);

        return field;
    }

    private JComboBox<String> addCombo(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            String[] options) {

        JLabel text = new JLabel(label);

        text.setFont(LABEL_FONT);
        text.setForeground(WHITE);

        JComboBox<String> combo = new JComboBox<>(options);

        combo.setFont(INPUT_FONT);
        combo.setBackground(INPUT);
        combo.setForeground(WHITE);
        combo.setPreferredSize(new Dimension(250, 38));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(9, 5, 9, 15);

        panel.add(text, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(9, 5, 9, 5);

        panel.add(combo, gbc);

        return combo;
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(BUTTON_FONT);
        button.setForeground(DARK_TEXT);
        button.setBackground(PURPLE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(14, 25, 14, 25)
        );

        button.setPreferredSize(new Dimension(330, 55));
        button.setMinimumSize(new Dimension(280, 55));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(215, 195, 250));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(PURPLE);
            }
        });

        return button;
    }

    // ================= RESULT AREA =================

    private JTextArea createResultArea() {

        JTextArea area = new JTextArea(12, 50);

        area.setEditable(false);
        area.setFont(RESULT_FONT);
        area.setForeground(WHITE);
        area.setBackground(new Color(25, 20, 34));

        area.setCaretColor(WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(15, 15, 15, 15));

        area.setText("Your results will appear here.");

        return area;
    }

    private void addModule(
            JPanel page,
            JPanel inputs,
            JButton button,
            JTextArea result) {

        page.add(inputs);
        page.add(Box.createVerticalStrut(18));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttonPanel.setBackground(BACKGROUND);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(button);

        page.add(buttonPanel);
        page.add(Box.createVerticalStrut(18));

        JLabel resultLabel = new JLabel("CALCULATION RESULTS");

        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        resultLabel.setForeground(PURPLE);
        resultLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(resultLabel);
        page.add(Box.createVerticalStrut(10));

        JScrollPane resultScroll = new JScrollPane(result);

        resultScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultScroll.setPreferredSize(new Dimension(950, 280));

        resultScroll.setBorder(
                new LineBorder(new Color(110, 90, 135), 1, true)
        );

        page.add(resultScroll);
    }

    private JScrollPane wrapPage(JPanel page) {

        JScrollPane scroll = new JScrollPane(page);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        return scroll;
    }

    // ================= INPUT HELPERS =================

    private String[] split(String text) {
        return text.trim().split("[,\\s]+");
    }

    private int[] parseInts(String text) {

        String[] parts = split(text);

        int[] values = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            values[i] = Integer.parseInt(parts[i]);
        }

        return values;
    }

    private int[][] parseMatrix(String text) {

        String[] rows = text.trim().split(";");

        int[][] matrix = new int[rows.length][];

        for (int i = 0; i < rows.length; i++) {

            matrix[i] = parseInts(rows[i]);

            if (i > 0 && matrix[i].length != matrix[0].length) {
                throw new IllegalArgumentException(
                        "All matrix rows must have the same number of values."
                );
            }
        }

        return matrix;
    }

    private void checkNonNegative(int[] values, String name) {

        for (int value : values) {

            if (value < 0) {
                throw new IllegalArgumentException(
                        name + " cannot contain negative numbers."
                );
            }
        }
    }

    private void showError(JTextArea area, Exception ex) {

        area.setText(
                "INPUT ERROR\n\n"
                + ex.getMessage()
                + "\n\nPlease check your inputs and try again."
        );
    }

    // =====================================================
    // 1. CPU SCHEDULING
    // =====================================================

    private static class Process {

        String id;
        int arrival;
        int burst;
        int remaining;
        int waiting;
        int turnaround;

        Process(String id, int arrival, int burst) {

            this.id = id;
            this.arrival = arrival;
            this.burst = burst;
            this.remaining = burst;
        }
    }

    private List<Process> copyProcesses(List<Process> source) {

        List<Process> copy = new ArrayList<>();

        for (Process p : source) {
            copy.add(new Process(p.id, p.arrival, p.burst));
        }

        return copy;
    }

    private JScrollPane createCPU() {

        JPanel page = createPage(
                "Calculate process waiting time, turnaround time, and execution order."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField processField = addField(
                inputs, gbc, 0,
                "Processes (PID,Arrival,Burst):",
                "P1,0,5;P2,1,3;P3,2,8"
        );

        JComboBox<String> algorithm = addCombo(
                inputs, gbc, 1,
                "Scheduling Algorithm:",
                new String[]{"FCFS", "SJF", "Round Robin"}
        );

        JTextField quantumField = addField(
                inputs, gbc, 2,
                "Time Quantum:",
                "2"
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("CALCULATE SCHEDULE");

        calculate.addActionListener(e -> {

            try {

                String[] rows = processField.getText().trim().split(";");

                List<Process> processes = new ArrayList<>();

                for (String row : rows) {

                    String[] p = row.trim().split(",");

                    if (p.length != 3) {
                        throw new IllegalArgumentException(
                                "Use PID,Arrival,Burst for each process."
                        );
                    }

                    int arrival = Integer.parseInt(p[1].trim());
                    int burst = Integer.parseInt(p[2].trim());

                    if (arrival < 0 || burst <= 0) {
                        throw new IllegalArgumentException(
                                "Arrival must be nonnegative and burst must be positive."
                        );
                    }

                    processes.add(new Process(
                            p[0].trim(), arrival, burst
                    ));
                }

                if (processes.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Enter at least one process."
                    );
                }

                String selected = (String) algorithm.getSelectedItem();

                if ("FCFS".equals(selected)) {

                    cpuFCFS(processes, result);

                } else if ("SJF".equals(selected)) {

                    cpuSJF(processes, result);

                } else {

                    int quantum = Integer.parseInt(
                            quantumField.getText().trim()
                    );

                    if (quantum <= 0) {
                        throw new IllegalArgumentException(
                                "Time quantum must be greater than zero."
                        );
                    }

                    cpuRoundRobin(processes, quantum, result);
                }

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    private void cpuFCFS(List<Process> original, JTextArea result) {

        List<Process> list = copyProcesses(original);

        list.sort(Comparator.comparingInt(p -> p.arrival));

        int time = 0;

        StringBuilder output = new StringBuilder();

        output.append("FIRST COME FIRST SERVED (FCFS)\n\n");

        for (Process p : list) {

            if (time < p.arrival) {
                time = p.arrival;
            }

            int start = time;

            time += p.burst;

            p.turnaround = time - p.arrival;
            p.waiting = p.turnaround - p.burst;

            output.append(p.id)
                    .append(": ")
                    .append(start)
                    .append(" -> ")
                    .append(time)
                    .append("\n");
        }

        appendCPUStats(list, output);

        result.setText(output.toString());
    }

    private void cpuSJF(List<Process> original, JTextArea result) {

        List<Process> list = copyProcesses(original);

        List<Process> completed = new ArrayList<>();

        int time = 0;
        int count = 0;

        StringBuilder output = new StringBuilder();

        output.append("SHORTEST JOB FIRST (NON-PREEMPTIVE)\n\n");

        while (count < list.size()) {

            Process selected = null;

            for (Process p : list) {

                if (!completed.contains(p) && p.arrival <= time) {

                    if (selected == null || p.burst < selected.burst) {
                        selected = p;
                    }
                }
            }

            if (selected == null) {
                time++;
                continue;
            }

            int start = time;

            time += selected.burst;

            selected.turnaround = time - selected.arrival;
            selected.waiting = selected.turnaround - selected.burst;

            completed.add(selected);
            count++;

            output.append(selected.id)
                    .append(": ")
                    .append(start)
                    .append(" -> ")
                    .append(time)
                    .append("\n");
        }

        appendCPUStats(completed, output);

        result.setText(output.toString());
    }

    private void cpuRoundRobin(
            List<Process> original,
            int quantum,
            JTextArea result) {

        List<Process> list = copyProcesses(original);

        list.sort(Comparator.comparingInt(p -> p.arrival));

        Queue<Process> ready = new LinkedList<>();

        int time = 0;
        int index = 0;
        int completed = 0;

        StringBuilder output = new StringBuilder();

        output.append("ROUND ROBIN SCHEDULING\n\n");

        while (completed < list.size()) {

            while (index < list.size()
                    && list.get(index).arrival <= time) {

                ready.add(list.get(index++));
            }

            if (ready.isEmpty()) {

                time = list.get(index).arrival;
                continue;
            }

            Process p = ready.poll();

            int run = Math.min(quantum, p.remaining);

            int start = time;

            time += run;
            p.remaining -= run;

            output.append(p.id)
                    .append(": ")
                    .append(start)
                    .append(" -> ")
                    .append(time)
                    .append("\n");

            while (index < list.size()
                    && list.get(index).arrival <= time) {

                ready.add(list.get(index++));
            }

            if (p.remaining > 0) {

                ready.add(p);

            } else {

                p.turnaround = time - p.arrival;
                p.waiting = p.turnaround - p.burst;

                completed++;
            }
        }

        appendCPUStats(list, output);

        result.setText(output.toString());
    }

    private void appendCPUStats(
            List<Process> list,
            StringBuilder output) {

        double totalWaiting = 0;
        double totalTurnaround = 0;

        output.append("\nPROCESS DETAILS\n");
        output.append("------------------------------------------\n");

        output.append("PID\tArrival\tBurst\tWaiting\tTurnaround\n");

        for (Process p : list) {

            totalWaiting += p.waiting;
            totalTurnaround += p.turnaround;

            output.append(p.id).append("\t")
                    .append(p.arrival).append("\t")
                    .append(p.burst).append("\t")
                    .append(p.waiting).append("\t")
                    .append(p.turnaround).append("\n");
        }

        output.append("\nAverage Waiting Time: ")
                .append(String.format("%.2f",
                        totalWaiting / list.size()));

        output.append("\nAverage Turnaround Time: ")
                .append(String.format("%.2f",
                        totalTurnaround / list.size()));
    }

    // =====================================================
    // 2. BANKER'S ALGORITHM
    // =====================================================

    private JScrollPane createBanker() {

        JPanel page = createPage(
                "Check whether the system is in a safe state using Banker's Algorithm."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField allocation = addField(
                inputs, gbc, 0,
                "Allocation Matrix:",
                "0 1 0;2 0 0;3 0 2"
        );

        JTextField maximum = addField(
                inputs, gbc, 1,
                "Maximum Matrix:",
                "7 5 3;3 2 2;9 0 2"
        );

        JTextField available = addField(
                inputs, gbc, 2,
                "Available Resources:",
                "3 3 2"
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("CHECK SAFE STATE");

        calculate.addActionListener(e -> {

            try {

                int[][] alloc = parseMatrix(allocation.getText());
                int[][] max = parseMatrix(maximum.getText());
                int[] avail = parseInts(available.getText());

                if (alloc.length == 0
                        || max.length != alloc.length
                        || alloc[0].length != max[0].length
                        || avail.length != alloc[0].length) {

                    throw new IllegalArgumentException(
                            "Allocation, maximum, and available dimensions must match."
                    );
                }

                int n = alloc.length;
                int m = avail.length;

                int[][] need = new int[n][m];

                for (int i = 0; i < n; i++) {

                    for (int j = 0; j < m; j++) {

                        if (alloc[i][j] < 0
                                || max[i][j] < 0
                                || avail[j] < 0) {

                            throw new IllegalArgumentException(
                                    "Resource values cannot be negative."
                            );
                        }

                        if (max[i][j] < alloc[i][j]) {

                            throw new IllegalArgumentException(
                                    "Maximum cannot be less than allocation."
                            );
                        }

                        need[i][j] = max[i][j] - alloc[i][j];
                    }
                }

                boolean[] finish = new boolean[n];

                int[] work = avail.clone();

                List<Integer> safe = new ArrayList<>();

                boolean progress = true;

                while (safe.size() < n && progress) {

                    progress = false;

                    for (int i = 0; i < n; i++) {

                        if (finish[i]) {
                            continue;
                        }

                        boolean canRun = true;

                        for (int j = 0; j < m; j++) {

                            if (need[i][j] > work[j]) {
                                canRun = false;
                                break;
                            }
                        }

                        if (canRun) {

                            for (int j = 0; j < m; j++) {
                                work[j] += alloc[i][j];
                            }

                            finish[i] = true;
                            safe.add(i);
                            progress = true;
                        }
                    }
                }

                StringBuilder out = new StringBuilder();

                out.append("BANKER'S ALGORITHM\n\n");
                out.append("NEED MATRIX\n");

                for (int i = 0; i < n; i++) {

                    out.append("P").append(i)
                            .append(": ")
                            .append(Arrays.toString(need[i]))
                            .append("\n");
                }

                if (safe.size() == n) {

                    out.append("\nSYSTEM IS IN A SAFE STATE\n");
                    out.append("Safe Sequence: ");

                    for (int i = 0; i < safe.size(); i++) {

                        out.append("P").append(safe.get(i));

                        if (i < safe.size() - 1) {
                            out.append(" -> ");
                        }
                    }

                } else {

                    out.append("\nSYSTEM IS NOT IN A SAFE STATE.");
                    out.append("\nNo complete safe sequence was found.");
                }

                result.setText(out.toString());

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 3. PAGING
    // =====================================================

    private JScrollPane createPaging() {

        JPanel page = createPage(
                "Translate a logical address into a physical address using a page table."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField pageTable = addField(
                inputs, gbc, 0,
                "Page Table (Frame Numbers):",
                "5,2,8,1"
        );

        JTextField pageSize = addField(
                inputs, gbc, 1,
                "Page Size:",
                "100"
        );

        JTextField logicalAddress = addField(
                inputs, gbc, 2,
                "Logical Address:",
                "250"
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("TRANSLATE ADDRESS");

        calculate.addActionListener(e -> {

            try {

                int[] table = parseInts(pageTable.getText());

                int size = Integer.parseInt(
                        pageSize.getText().trim()
                );

                int logical = Integer.parseInt(
                        logicalAddress.getText().trim()
                );

                if (size <= 0 || logical < 0) {

                    throw new IllegalArgumentException(
                            "Page size must be positive and address nonnegative."
                    );
                }

                int pageNumber = logical / size;
                int offset = logical % size;

                if (pageNumber >= table.length) {

                    throw new IllegalArgumentException(
                            "Page number is outside the page table."
                    );
                }

                if (table[pageNumber] < 0) {

                    throw new IllegalArgumentException(
                            "Frame numbers cannot be negative."
                    );
                }

                int physical = table[pageNumber] * size + offset;

                result.setText(
                        "PAGING ADDRESS TRANSLATION\n\n"
                        + "Logical Address: " + logical + "\n"
                        + "Page Size: " + size + "\n"
                        + "Page Number: " + pageNumber + "\n"
                        + "Offset: " + offset + "\n"
                        + "Frame Number: " + table[pageNumber] + "\n\n"
                        + "Physical Address = Frame x Page Size + Offset\n"
                        + "Physical Address = " + table[pageNumber]
                        + " x " + size + " + " + offset + "\n\n"
                        + "PHYSICAL ADDRESS: " + physical
                );

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 4. PAGE REPLACEMENT
    // =====================================================

    private JScrollPane createPageReplacement() {

        JPanel page = createPage(
                "Compare FIFO, LRU, and Optimal page replacement algorithms."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField reference = addField(
                inputs, gbc, 0,
                "Reference String:",
                "7,0,1,2,0,3,0,4,2,3,0,3,2"
        );

        JTextField frames = addField(
                inputs, gbc, 1,
                "Number of Frames:",
                "3"
        );

        JComboBox<String> algorithm = addCombo(
                inputs, gbc, 2,
                "Replacement Algorithm:",
                new String[]{"FIFO", "LRU", "Optimal"}
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("RUN REPLACEMENT");

        calculate.addActionListener(e -> {

            try {

                int[] refs = parseInts(reference.getText());

                int frameCount = Integer.parseInt(
                        frames.getText().trim()
                );

                if (frameCount <= 0 || refs.length == 0) {

                    throw new IllegalArgumentException(
                            "Enter references and a positive frame count."
                    );
                }

                checkNonNegative(refs, "Reference string");

                String selected =
                        (String) algorithm.getSelectedItem();

                List<Integer> memory = new ArrayList<>();

                Queue<Integer> fifo = new LinkedList<>();

                Map<Integer, Integer> lastUsed = new HashMap<>();

                int faults = 0;
                int hits = 0;

                StringBuilder out = new StringBuilder();

                out.append(selected).append(" PAGE REPLACEMENT\n\n");

                for (int i = 0; i < refs.length; i++) {

                    int pageNumber = refs[i];

                    boolean hit = memory.contains(pageNumber);

                    if (hit) {

                        hits++;

                    } else {

                        faults++;

                        if (memory.size() < frameCount) {

                            memory.add(pageNumber);
                            fifo.add(pageNumber);

                        } else {

                            int victim;

                            if ("FIFO".equals(selected)) {

                                victim = fifo.poll();

                                memory.remove(Integer.valueOf(victim));
                                memory.add(pageNumber);
                                fifo.add(pageNumber);

                            } else if ("LRU".equals(selected)) {

                                victim = memory.get(0);

                                int oldest = Integer.MAX_VALUE;

                                for (int value : memory) {

                                    int used = lastUsed.containsKey(value)
                                            ? lastUsed.get(value) : -1;

                                    if (used < oldest) {

                                        oldest = used;
                                        victim = value;
                                    }
                                }

                                memory.remove(Integer.valueOf(victim));
                                memory.add(pageNumber);

                            } else {

                                victim = memory.get(0);

                                int farthest = -1;

                                for (int value : memory) {

                                    int next = Integer.MAX_VALUE;

                                    for (int j = i + 1; j < refs.length; j++) {

                                        if (refs[j] == value) {
                                            next = j;
                                            break;
                                        }
                                    }

                                    if (next > farthest) {

                                        farthest = next;
                                        victim = value;
                                    }
                                }

                                memory.remove(Integer.valueOf(victim));
                                memory.add(pageNumber);
                            }
                        }
                    }

                    lastUsed.put(pageNumber, i);

                    out.append("Page ").append(pageNumber)
                            .append(" | Frames: ").append(memory)
                            .append(" | ")
                            .append(hit ? "HIT" : "FAULT")
                            .append("\n");
                }

                out.append("\nTotal Page Faults: ").append(faults);

                out.append("\nTotal Page Hits: ").append(hits);

                out.append("\nPage Fault Rate: ")
                        .append(String.format("%.2f",
                                (faults * 100.0) / refs.length))
                        .append("%");

                result.setText(out.toString());

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 5. SEGMENTATION
    // =====================================================

    private JScrollPane createSegmentation() {

        JPanel page = createPage(
                "Translate a logical address using segment base and limit values."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField bases = addField(
                inputs, gbc, 0,
                "Segment Base Addresses:",
                "1000,2000,3000"
        );

        JTextField limits = addField(
                inputs, gbc, 1,
                "Segment Limits:",
                "500,400,600"
        );

        JTextField segment = addField(
                inputs, gbc, 2,
                "Segment Number:",
                "1"
        );

        JTextField offset = addField(
                inputs, gbc, 3,
                "Offset:",
                "100"
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("TRANSLATE SEGMENT");

        calculate.addActionListener(e -> {

            try {

                int[] base = parseInts(bases.getText());
                int[] limit = parseInts(limits.getText());

                int seg = Integer.parseInt(
                        segment.getText().trim()
                );

                int off = Integer.parseInt(
                        offset.getText().trim()
                );

                if (base.length != limit.length) {

                    throw new IllegalArgumentException(
                            "Base and limit arrays must have equal lengths."
                    );
                }

                if (seg < 0 || seg >= base.length) {

                    throw new IllegalArgumentException(
                            "Invalid segment number."
                    );
                }

                if (base[seg] < 0 || limit[seg] <= 0 || off < 0) {

                    throw new IllegalArgumentException(
                            "Base and offset must be nonnegative; limit must be positive."
                    );
                }

                if (off >= limit[seg]) {

                    throw new IllegalArgumentException(
                            "SEGMENTATION FAULT: Offset exceeds segment limit."
                    );
                }

                int physical = base[seg] + off;

                result.setText(
                        "SEGMENTATION ADDRESS TRANSLATION\n\n"
                        + "Segment Number: " + seg + "\n"
                        + "Base Address: " + base[seg] + "\n"
                        + "Segment Limit: " + limit[seg] + "\n"
                        + "Offset: " + off + "\n\n"
                        + "Physical Address = Base + Offset\n"
                        + "Physical Address = " + base[seg]
                        + " + " + off + "\n\n"
                        + "PHYSICAL ADDRESS: " + physical
                );

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 6. FRAGMENTATION
    // =====================================================

    private JScrollPane createFragmentation() {

        JPanel page = createPage(
                "Allocate processes to memory partitions using First Fit, Best Fit, or Worst Fit."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField blocks = addField(
                inputs, gbc, 0,
                "Memory Partitions:",
                "100,500,200,300,600"
        );

        JTextField processes = addField(
                inputs, gbc, 1,
                "Process Sizes:",
                "212,417,112,426"
        );

        JComboBox<String> algorithm = addCombo(
                inputs, gbc, 2,
                "Allocation Algorithm:",
                new String[]{"First Fit", "Best Fit", "Worst Fit"}
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("ALLOCATE MEMORY");

        calculate.addActionListener(e -> {

            try {

                int[] originalBlocks = parseInts(blocks.getText());
                int[] processSizes = parseInts(processes.getText());

                checkNonNegative(originalBlocks, "Partitions");
                checkNonNegative(processSizes, "Processes");

                for (int size : originalBlocks) {

                    if (size == 0) {
                        throw new IllegalArgumentException(
                                "Partition sizes must be greater than zero."
                        );
                    }
                }

                for (int size : processSizes) {

                    if (size == 0) {
                        throw new IllegalArgumentException(
                                "Process sizes must be greater than zero."
                        );
                    }
                }

                int[] remaining = originalBlocks.clone();

                String selected =
                        (String) algorithm.getSelectedItem();

                int allocated = 0;
                int internal = 0;

                StringBuilder out = new StringBuilder();

                out.append(selected.toUpperCase())
                        .append(" MEMORY ALLOCATION\n\n");

                out.append("Process\tSize\tPartition\tStatus\n");

                for (int i = 0; i < processSizes.length; i++) {

                    int chosen = -1;

                    for (int j = 0; j < remaining.length; j++) {

                        if (remaining[j] < processSizes[i]) {
                            continue;
                        }

                        if (chosen == -1) {

                            chosen = j;

                        } else if ("Best Fit".equals(selected)
                                && remaining[j] < remaining[chosen]) {

                            chosen = j;

                        } else if ("Worst Fit".equals(selected)
                                && remaining[j] > remaining[chosen]) {

                            chosen = j;
                        }

                        if ("First Fit".equals(selected)) {
                            break;
                        }
                    }

                    if (chosen == -1) {

                        out.append("P").append(i + 1)
                                .append("\t")
                                .append(processSizes[i])
                                .append("\t--\tNot Allocated\n");

                    } else {

                        int waste =
                                remaining[chosen] - processSizes[i];

                        internal += waste;
                        allocated++;

                        out.append("P").append(i + 1)
                                .append("\t")
                                .append(processSizes[i])
                                .append("\t")
                                .append("Block ").append(chosen + 1)
                                .append("\tAllocated\n");

                        remaining[chosen] = 0;
                    }
                }

                int free = 0;
                int largest = 0;

                for (int size : remaining) {

                    free += size;
                    largest = Math.max(largest, size);
                }

                out.append("\nAllocated Processes: ")
                        .append(allocated)
                        .append("/")
                        .append(processSizes.length);

                out.append("\nTotal Internal Fragmentation: ")
                        .append(internal);

                out.append("\nRemaining Free Memory: ")
                        .append(free);

                out.append("\nLargest Available Partition: ")
                        .append(largest);

                result.setText(out.toString());

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 7. DISK SCHEDULING
    // =====================================================

    private JScrollPane createDiskScheduling() {

        JPanel page = createPage(
                "Calculate disk head movement using FCFS, SSTF, SCAN, or C-SCAN."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField requests = addField(
                inputs, gbc, 0,
                "Disk Requests:",
                "98,183,37,122,14,124,65,67"
        );

        JTextField head = addField(
                inputs, gbc, 1,
                "Initial Head Position:",
                "53"
        );

        JTextField diskSize = addField(
                inputs, gbc, 2,
                "Disk Size:",
                "200"
        );

        JComboBox<String> algorithm = addCombo(
                inputs, gbc, 3,
                "Disk Scheduling Algorithm:",
                new String[]{"FCFS", "SSTF", "SCAN", "C-SCAN"}
        );

        JComboBox<String> direction = addCombo(
                inputs, gbc, 4,
                "Direction:",
                new String[]{"Right", "Left"}
        );

        JTextArea result = createResultArea();

        JButton calculate = createButton("CALCULATE DISK MOVEMENT");

        calculate.addActionListener(e -> {

            try {

                int[] req = parseInts(requests.getText());

                int start = Integer.parseInt(
                        head.getText().trim()
                );

                int size = Integer.parseInt(
                        diskSize.getText().trim()
                );

                if (req.length == 0 || size <= 0
                        || start < 0 || start >= size) {

                    throw new IllegalArgumentException(
                            "Enter valid requests, disk size, and head position."
                    );
                }

                for (int r : req) {

                    if (r < 0 || r >= size) {

                        throw new IllegalArgumentException(
                                "Every request must be within the disk range."
                        );
                    }
                }

                String selected =
                        (String) algorithm.getSelectedItem();

                boolean right =
                        "Right".equals(direction.getSelectedItem());

                List<Integer> order = new ArrayList<>();

                if ("FCFS".equals(selected)) {

                    for (int r : req) {
                        order.add(r);
                    }

                } else if ("SSTF".equals(selected)) {

                    List<Integer> pending = new ArrayList<>();

                    for (int r : req) {
                        pending.add(r);
                    }

                    int current = start;

                    while (!pending.isEmpty()) {

                        int best = pending.get(0);

                        for (int r : pending) {

                            if (Math.abs(r - current)
                                    < Math.abs(best - current)) {

                                best = r;
                            }
                        }

                        order.add(best);

                        pending.remove(Integer.valueOf(best));

                        current = best;
                    }

                } else {

                    List<Integer> lower = new ArrayList<>();
                    List<Integer> higher = new ArrayList<>();
                    List<Integer> equal = new ArrayList<>();

                    for (int r : req) {

                        if (r < start) {
                            lower.add(r);

                        } else if (r > start) {
                            higher.add(r);

                        } else {
                            equal.add(r);
                        }
                    }

                    Collections.sort(lower);
                    Collections.sort(higher);

                    order.addAll(equal);

                    if (right) {

                        order.addAll(higher);

                        if ("SCAN".equals(selected)) {

                            if (order.isEmpty()
                                    || order.get(order.size() - 1) != size - 1) {
                                order.add(size - 1);
                            }

                            Collections.reverse(lower);
                            order.addAll(lower);

                        } else {

                            if (order.isEmpty()
                                    || order.get(order.size() - 1) != size - 1) {
                                order.add(size - 1);
                            }

                            if (!lower.isEmpty()) {
                                order.add(0);
                                order.addAll(lower);
                            }
                        }

                    } else {

                        Collections.reverse(lower);
                        order.addAll(lower);

                        if ("SCAN".equals(selected)) {

                            if (order.isEmpty()
                                    || order.get(order.size() - 1) != 0) {
                                order.add(0);
                            }

                            order.addAll(higher);

                        } else {

                            if (order.isEmpty()
                                    || order.get(order.size() - 1) != 0) {
                                order.add(0);
                            }

                            if (!higher.isEmpty()) {
                                order.add(size - 1);
                                order.addAll(higher);
                            }
                        }
                    }
                }

                int total = 0;
                int current = start;

                StringBuilder out = new StringBuilder();

                out.append(selected)
                        .append(" DISK SCHEDULING\n\n");

                out.append("Initial Head Position: ")
                        .append(start)
                        .append("\n\n");

                out.append("Head Movement:\n");
                out.append(start);

                for (int next : order) {

                    total += Math.abs(next - current);

                    out.append(" -> ").append(next);

                    current = next;
                }

                out.append("\n\nTotal Head Movement: ")
                        .append(total)
                        .append(" cylinders");

                result.setText(out.toString());

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // =====================================================
    // 8. MULTIPROGRAMMING
    // =====================================================

    private JScrollPane createMultiprogramming() {

        JPanel page = createPage(
                "Simulate how many processes can fit into available main memory."
        );

        JPanel inputs = createInputPanel();
        GridBagConstraints gbc = constraints();

        JTextField totalMemory = addField(
                inputs, gbc, 0,
                "Total Available Memory:",
                "1000"
        );

        JTextField osMemory = addField(
                inputs, gbc, 1,
                "Memory Used by Operating System:",
                "200"
        );

        JTextField processSizes = addField(
                inputs, gbc, 2,
                "Process Memory Requirements:",
                "100,250,300,150,200"
        );

        JTextArea result = createResultArea();

        JButton calculate =
                createButton("SIMULATE MULTIPROGRAMMING");

        calculate.addActionListener(e -> {

            try {

                int total = Integer.parseInt(
                        totalMemory.getText().trim()
                );

                int os = Integer.parseInt(
                        osMemory.getText().trim()
                );

                int[] sizes = parseInts(processSizes.getText());

                if (total <= 0 || os < 0 || os >= total) {

                    throw new IllegalArgumentException(
                            "Total memory must be positive; OS memory must be smaller."
                    );
                }

                checkNonNegative(sizes, "Process sizes");

                for (int value : sizes) {

                    if (value == 0) {
                        throw new IllegalArgumentException(
                                "Process sizes must be greater than zero."
                        );
                    }
                }

                int available = total - os;

                int used = 0;
                int loaded = 0;

                StringBuilder out = new StringBuilder();

                out.append("MULTIPROGRAMMING SIMULATION\n\n");

                out.append("Total Memory: ")
                        .append(total).append("\n");

                out.append("OS Memory: ")
                        .append(os).append("\n");

                out.append("Available Memory: ")
                        .append(available).append("\n\n");

                out.append("PROCESS\tREQUIRED\tSTATUS\n");

                for (int i = 0; i < sizes.length; i++) {

                    if (sizes[i] <= available - used) {

                        used += sizes[i];
                        loaded++;

                        out.append("P").append(i + 1)
                                .append("\t")
                                .append(sizes[i])
                                .append("\tLoaded\n");

                    } else {

                        out.append("P").append(i + 1)
                                .append("\t")
                                .append(sizes[i])
                                .append("\tNot Loaded\n");
                    }
                }

                out.append("\nLoaded Processes: ")
                        .append(loaded)
                        .append("/")
                        .append(sizes.length);

                out.append("\nMemory Used by Processes: ")
                        .append(used);

                out.append("\nRemaining Memory: ")
                        .append(available - used);

                out.append("\n\nMultiprogramming Level: ")
                        .append(loaded);

                result.setText(out.toString());

            } catch (Exception ex) {
                showError(result, ex);
            }
        });

        addModule(page, inputs, calculate, result);

        return wrapPage(page);
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getCrossPlatformLookAndFeelClassName()
                );

                UIManager.put("TabbedPane.background", PANEL);
                UIManager.put("TabbedPane.foreground", WHITE);
                UIManager.put("TabbedPane.selected", SELECTED);

                UIManager.put("Button.background", PURPLE);
                UIManager.put("Button.foreground", DARK_TEXT);

            } catch (Exception ex) {
                ex.printStackTrace();
            }

            Calculator app = new Calculator();
            app.setVisible(true);
        });
    }
}

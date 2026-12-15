/*
 * OSSimulator.java
 * ---------------------------------------------------------------------------
 * Operating System Simulator (Java Swing, single file, no external libraries)
 *
 * Modules (one tab each):
 *   1. CPU Scheduling       FCFS, SJF, SRTF, Priority (NP + P), Round Robin
 *   2. Banker's Algorithm   Need matrix, safety check, safe sequence, resource request
 *   3. Paging               page table, logical -> physical address translation
 *   4. Page Replacement     FIFO, LRU, Optimal (frame changes, hits, faults)
 *   5. Segmentation         segment table, limit validation, translation
 *   6. Fragmentation        First/Best/Worst/Next Fit, internal + external fragmentation
 *   7. Disk Scheduling      FCFS, SSTF, SCAN, C-SCAN, LOOK, C-LOOK
 *   8. Multiprogramming     memory sharing, degree of multiprogramming, utilization
 *
 * Every module accepts a user-defined number of items (no fixed limits),
 * validates input, and has a "Random N" button for large-dataset testing.
 *
 * Build : javac OSSimulator.java
 * Run   : java OSSimulator            (GUI)
 *         java OSSimulator --test     (headless self-test against known results)
 * JAR   : jar cfe OSSimulator.jar OSSimulator *.class   then   java -jar OSSimulator.jar
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;

public class OSSimulator extends JFrame {

    static final Random RNG = new Random();

    static final Color ACCENT = new Color(37, 99, 235), ACCENT_DARK = new Color(30, 64, 175),
        HEADER_BG = new Color(30, 41, 59), ZEBRA = new Color(241, 245, 252), GRID = new Color(222, 227, 237);

    static final String[] HINTS = {
        "CPU Scheduling: add processes (or Load Sample / Random N), pick an algorithm, press Run Simulation.",
        "Banker's Algorithm: set the process and resource counts, fill the tables, then Check Safety or Check Request.",
        "Paging: define the page table and logical addresses, then press Translate.",
        "Page Replacement: enter a reference string and frame count, choose FIFO / LRU / Optimal or Compare All.",
        "Segmentation: define segments (base, limit) and logical addresses, then press Translate.",
        "Fragmentation: enter memory blocks and processes, pick a fit strategy, press Allocate.",
        "Disk Scheduling: enter the request queue, head position and disk size, then press Run.",
        "Multiprogramming: set memory and programs, press Simulate to see utilization over time.",
        "Help: instructions and algorithm descriptions for every module."
    };

    /** Builds the whole window content (banner, tabs, status bar). */
    static JPanel createRoot() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("1. CPU Scheduling", new CpuPanel());
        tabs.addTab("2. Banker's Algorithm", new BankerPanel());
        tabs.addTab("3. Paging", new PagingPanel());
        tabs.addTab("4. Page Replacement", new PageReplacementPanel());
        tabs.addTab("5. Segmentation", new SegmentationPanel());
        tabs.addTab("6. Fragmentation", new FragmentationPanel());
        tabs.addTab("7. Disk Scheduling", new DiskPanel());
        tabs.addTab("8. Multiprogramming", new MultiprogrammingPanel());
        tabs.addTab("Help / About", helpPanel());
        JLabel status = new JLabel(HINTS[0]);
        status.setBorder(new EmptyBorder(5, 12, 5, 12));
        status.setForeground(new Color(71, 85, 105));
        tabs.addChangeListener(e -> status.setText(HINTS[tabs.getSelectedIndex()]));
        JPanel root = new JPanel(new BorderLayout());
        root.add(new Banner(), BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        return root;
    }

    public OSSimulator() {
        super("Operating System Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(appIcon());
        JPanel root = createRoot();
        setContentPane(root);
        JTabbedPane tabs = (JTabbedPane) ((BorderLayout) root.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File"), help = new JMenu("Help");
        JMenuItem exit = new JMenuItem("Exit"), guide = new JMenuItem("User Guide"), about = new JMenuItem("About");
        exit.addActionListener(e -> System.exit(0));
        guide.addActionListener(e -> tabs.setSelectedIndex(tabs.getTabCount() - 1));
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Operating System Simulator\nCPU scheduling, Banker's algorithm, paging, page replacement,\n"
          + "segmentation, fragmentation, disk scheduling and multiprogramming.\nBuilt with Java Swing.",
            "About", JOptionPane.INFORMATION_MESSAGE));
        file.add(exit); help.add(guide); help.add(about);
        bar.add(file); bar.add(help);
        setJMenuBar(bar);
        setSize(1280, 860);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
    }

    static Image appIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, HEADER_BG, 64, 64, ACCENT));
        g.fillRoundRect(2, 2, 60, 60, 16, 16);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        g.drawString("OS", 12, 43);
        g.dispose();
        return img;
    }

    /** Applies a consistent look: Nimbus (if present), one base font, accent colours. */
    static void applyTheme() {
        try {
            UIManager.put("nimbusSelectionBackground", ACCENT);
            UIManager.put("nimbusFocus", ACCENT);
            boolean set = false;
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels())
                if ("Nimbus".equals(i.getName())) { UIManager.setLookAndFeel(i.getClassName()); set = true; break; }
            if (!set) UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        javax.swing.plaf.FontUIResource base = new javax.swing.plaf.FontUIResource(new Font("SansSerif", Font.PLAIN, 13));
        for (Object k : Collections.list(UIManager.getDefaults().keys()))
            if (UIManager.get(k) instanceof javax.swing.plaf.FontUIResource) UIManager.put(k, base);
    }

    /** Program entry point: opens the GUI, or runs the self-test with --test. */
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--test")) {
            System.exit(SelfTest.run() ? 0 : 1);
        }
        applyTheme();
        SwingUtilities.invokeLater(() -> new OSSimulator().setVisible(true));
    }

    /** Gradient title banner shown above the tabs. */
    static class Banner extends JPanel {
        Banner() { setPreferredSize(new Dimension(100, 74)); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, HEADER_BG, getWidth(), 0, ACCENT));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 25));
            g.drawString("Operating System Simulator", 24, 34);
            g.setColor(new Color(203, 213, 225));
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.drawString("CPU Scheduling  \u00B7  Banker's Algorithm  \u00B7  Paging  \u00B7  Page Replacement  \u00B7  Segmentation  \u00B7  Fragmentation  \u00B7  Disk Scheduling  \u00B7  Multiprogramming", 26, 58);
        }
    }

    /** Rounded accent-coloured button used for the main action of each module. */
    static class AccentButton extends JButton {
        AccentButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD));
            setBorder(new EmptyBorder(6, 16, 6, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel m = getModel();
            g.setColor(m.isPressed() ? ACCENT_DARK : m.isRollover() ? ACCENT.brighter() : ACCENT);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Shared table look: dark header, light grid, comfortable rows. */
    static void styleTable(JTable t) {
        t.setRowHeight(24);
        t.setFillsViewportHeight(true);
        t.setShowGrid(true);
        t.setGridColor(GRID);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 28));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(CENTER); setOpaque(true); }
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(HEADER_BG);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD));
                setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(71, 85, 105)));
                return this;
            }
        });
    }

    // =====================================================================
    //  COMMON HELPERS (input parsing / validation, tables, layout)
    // =====================================================================

    /** Thrown for any invalid user input; the message is shown in a dialog. */
    static class InputException extends Exception {
        InputException(String m) { super(m); }
    }

    /** Parses an integer field, rejecting blanks, non-numbers and values below min. */
    static int toInt(String s, String field, int min) throws InputException {
        if (s == null || s.trim().isEmpty()) throw new InputException(field + " is blank.");
        int v;
        try { v = Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) {
            throw new InputException(field + " \"" + s.trim() + "\" is not a valid whole number.");
        }
        if (v < min) throw new InputException(field + " must be at least " + min + " (got " + v + ").");
        return v;
    }

    /** Parses a list separated by commas, semicolons or whitespace. Any length is allowed. */
    static int[] toIntList(String text, String field, int min) throws InputException {
        if (text == null || text.trim().isEmpty()) throw new InputException(field + " is blank.");
        String[] parts = text.trim().split("[,;\\s]+");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) out[i] = toInt(parts[i], field + " item #" + (i + 1), min);
        return out;
    }

    static String f2(double v) { return String.format("%.2f", v); }
    static String str(int[] a) { return Arrays.toString(a); }

    static String joinInts(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length; i++) { if (i > 0) sb.append(' '); sb.append(a[i]); }
        return sb.toString();
    }

    static JScrollPane scroll(Component c) { return new JScrollPane(c); }

    static JTextField field(String text, int cols) { return new JTextField(text, cols); }

    static JPanel flow(Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        for (Component c : cs) p.add(c);
        return p;
    }

    static final Set<String> PRIMARY = new HashSet<>(Arrays.asList(
        "Run Simulation", "Run", "Simulate", "Translate", "Allocate", "Check Safety", "Check Request"));

    static JButton button(String label, ActionListener al) {
        JButton b = PRIMARY.contains(label) ? new AccentButton(label) : new JButton(label);
        b.addActionListener(e -> {
            try { al.actionPerformed(e); }
            catch (OutOfMemoryError oom) {
                JOptionPane.showMessageDialog(b, "The data set is too large for the memory available to Java.\nUse smaller values or start with java -Xmx2g OSSimulator.", "Out of Memory", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(b, "Unexpected problem: " + ex + "\nPlease check your input values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return b;
    }

    static JTextArea newLog() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        a.setMargin(new Insets(6, 8, 6, 8));
        a.setBackground(new Color(248, 250, 252));
        return a;
    }

    /** Colours "good" and "bad" status words so results are easy to read. */
    static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            setHorizontalAlignment(CENTER);
            if (!sel) {
                String s = v == null ? "" : v.toString().toUpperCase();
                Color col = t.getForeground();
                comp.setBackground(r % 2 == 0 ? Color.WHITE : ZEBRA);
                if (s.contains("FAULT") || s.startsWith("INVALID") || s.startsWith("UNALLOCATED")
                        || s.startsWith("ERROR") || s.startsWith("NOT IN MEMORY")) col = new Color(190, 30, 30);
                else if (s.equals("HIT") || s.equals("OK") || s.startsWith("ALLOCATED") || s.equals("LOADED"))
                    col = new Color(20, 130, 40);
                comp.setForeground(col);
            }
            return comp;
        }
    }

    /** Read-only results table. */
    static JTable tableOf(String[] cols, List<Object[]> rows) {
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Object[] r : rows) m.addRow(r);
        JTable t = new JTable(m);
        styleTable(t);
        t.setDefaultRenderer(Object.class, new CellRenderer());
        if (cols.length > 9) {
            t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < cols.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(i < 2 ? 60 : 70);
        }
        return t;
    }

    /** Editable input table that grows/shrinks freely (dynamic input, no item limit). */
    static class DataTable extends JPanel {
        final DefaultTableModel model;
        final JTable table;
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));

        DataTable(String title, String[] cols, Supplier<Object[]> newRow) {
            super(new BorderLayout());
            model = new DefaultTableModel(cols, 0);
            table = new JTable(model);
            styleTable(table);
            table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            setBorder(BorderFactory.createTitledBorder(title));
            add(new JScrollPane(table), BorderLayout.CENTER);
            addButton("Add Row", e -> {
                stop();
                model.addRow(newRow.get());
                table.scrollRectToVisible(table.getCellRect(model.getRowCount() - 1, 0, true));
            });
            addButton("Remove Selected", e -> {
                stop();
                int[] sel = table.getSelectedRows();
                for (int i = sel.length - 1; i >= 0; i--) model.removeRow(sel[i]);
            });
            addButton("Clear All", e -> { stop(); model.setRowCount(0); });
            add(buttons, BorderLayout.SOUTH);
        }

        void addButton(String label, ActionListener al) { buttons.add(button(label, al)); }
        void stop() { if (table.isEditing()) table.getCellEditor().stopCellEditing(); }
        int rows() { return model.getRowCount(); }
        String get(int r, int c) { Object o = model.getValueAt(r, c); return o == null ? "" : o.toString(); }
        void setRows(Object[][] data) {
            stop();
            model.setRowCount(0);
            for (Object[] r : data) model.addRow(r);
        }
    }

    /** Base class: input area on top, result tabs + text log below. */
    static class ModulePanel extends JPanel {
        protected final JTabbedPane tabs = new JTabbedPane();
        protected final JTextArea log = newLog();
        protected final JPanel inputPanel = new JPanel(new BorderLayout(6, 6));

        ModulePanel() {
            super(new BorderLayout());
            inputPanel.setBorder(new EmptyBorder(8, 10, 4, 10));
            JScrollPane logScroll = scroll(log);
            logScroll.setBorder(BorderFactory.createTitledBorder("Summary"));
            tabs.setBorder(new EmptyBorder(0, 6, 0, 6));
            JSplitPane bottom = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, logScroll);
            bottom.setBorder(null);
            bottom.setDividerSize(7);
            bottom.setResizeWeight(0.7);
            JSplitPane main = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputPanel, bottom);
            main.setBorder(null);
            main.setDividerSize(7);
            main.setResizeWeight(0.35);
            this.mainSplit = main;
            this.bottomSplit = bottom;
            add(main, BorderLayout.CENTER);
        }

        private final JSplitPane mainSplit, bottomSplit;
        private boolean dividersSet;

        /** Sets the divider positions proportionally the first time the panel gets a real size. */
        @Override
        public void doLayout() {
            if (!dividersSet && getHeight() > 200) {
                dividersSet = true;
                mainSplit.setDividerLocation((int) (getHeight() * 0.38));
                bottomSplit.setDividerLocation((int) (getHeight() * 0.62 * 0.68));
            }
            super.doLayout();
        }

        void showError(String msg) {
            JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
        }

        void clearOutput() { tabs.removeAll(); log.setText(""); }
        void addTab(String title, Component c) { tabs.addTab(title, c); tabs.setSelectedIndex(0); }
    }

    // =====================================================================
    //  MODULE 1: CPU SCHEDULING
    // =====================================================================

    static final String[] CPU_NAMES = {
        "FCFS", "SJF (Non-Preemptive)", "SRTF (Preemptive SJF)",
        "Priority (Non-Preemptive)", "Priority (Preemptive)", "Round Robin"
    };

    static class Proc {
        String id; int at, bt, pr, rem, ct, tat, wt, rt = -1, order;
        Proc(String id, int at, int bt, int pr) { this.id = id; this.at = at; this.bt = bt; this.pr = pr; this.rem = bt; }
        Proc copy() { Proc p = new Proc(id, at, bt, pr); p.order = order; return p; }
    }

    static class Seg {
        String id; int s, e;
        Seg(String id, int s, int e) { this.id = id; this.s = s; this.e = e; }
    }

    static class SchedResult {
        String name;
        List<Seg> gantt = new ArrayList<>();
        List<Proc> procs = new ArrayList<>();
        double avgWT() { double t = 0; for (Proc p : procs) t += p.wt; return t / procs.size(); }
        double avgTAT() { double t = 0; for (Proc p : procs) t += p.tat; return t / procs.size(); }
        double avgRT() { double t = 0; for (Proc p : procs) t += p.rt; return t / procs.size(); }
        int makespan() { int m = 0; for (Proc p : procs) m = Math.max(m, p.ct); return m; }
        double cpuUtil() { double busy = 0; for (Proc p : procs) busy += p.bt; return 100.0 * busy / makespan(); }
        double throughput() { return (double) procs.size() / makespan(); }
    }

    static void addSeg(List<Seg> g, String id, int s, int e) {
        if (e <= s) return;
        if (!g.isEmpty()) {
            Seg l = g.get(g.size() - 1);
            if (l.id.equals(id) && l.e == s) { l.e = e; return; }
        }
        g.add(new Seg(id, s, e));
    }

    /** True if a should run before b. mode: 0 FCFS, 1/2 shortest remaining, 3/4 priority. */
    static boolean better(int mode, Proc a, Proc b) {
        int ka, kb;
        if (mode == 0) { ka = a.at; kb = b.at; }
        else if (mode == 1 || mode == 2) { ka = a.rem; kb = b.rem; }
        else { ka = a.pr; kb = b.pr; }
        if (ka != kb) return ka < kb;
        if (a.at != b.at) return a.at < b.at;
        return a.order < b.order;
    }

    /** algo = index in CPU_NAMES. Returns Gantt chart and per-process metrics. */
    static SchedResult schedule(int algo, List<Proc> input, int quantum) {
        List<Proc> ps = new ArrayList<>();
        for (Proc p : input) ps.add(p.copy());
        SchedResult r = new SchedResult();
        r.name = CPU_NAMES[algo] + (algo == 5 ? " (Q=" + quantum + ")" : "");
        if (algo == 5) roundRobin(ps, quantum, r.gantt);
        else if (algo == 2 || algo == 4) preemptive(ps, algo == 2 ? 2 : 4, r.gantt);
        else nonPreemptive(ps, algo, r.gantt);
        for (Proc p : ps) { p.tat = p.ct - p.at; p.wt = p.tat - p.bt; }
        r.procs = ps;
        return r;
    }

    private static void nonPreemptive(List<Proc> ps, int mode, List<Seg> g) {
        int n = ps.size(), done = 0, t = 0;
        boolean[] fin = new boolean[n];
        while (done < n) {
            int pick = -1;
            for (int i = 0; i < n; i++) {
                Proc p = ps.get(i);
                if (fin[i] || p.at > t) continue;
                if (pick < 0 || better(mode, p, ps.get(pick))) pick = i;
            }
            if (pick < 0) { // CPU idle until the next arrival
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) if (!fin[i]) next = Math.min(next, ps.get(i).at);
                addSeg(g, "IDLE", t, next);
                t = next;
                continue;
            }
            Proc p = ps.get(pick);
            p.rt = t - p.at;
            addSeg(g, p.id, t, t + p.bt);
            t += p.bt;
            p.ct = t;
            fin[pick] = true;
            done++;
        }
    }

    private static void preemptive(List<Proc> ps, int mode, List<Seg> g) {
        int n = ps.size(), done = 0, t = 0;
        while (done < n) {
            Proc pick = null;
            for (Proc p : ps) if (p.rem > 0 && p.at <= t && (pick == null || better(mode, p, pick))) pick = p;
            int nextArr = Integer.MAX_VALUE;
            for (Proc p : ps) if (p.at > t) nextArr = Math.min(nextArr, p.at);
            if (pick == null) { addSeg(g, "IDLE", t, nextArr); t = nextArr; continue; }
            if (pick.rt < 0) pick.rt = t - pick.at;
            int run = pick.rem;
            if (nextArr != Integer.MAX_VALUE) run = Math.min(run, nextArr - t); // re-evaluate at next arrival
            addSeg(g, pick.id, t, t + run);
            t += run;
            pick.rem -= run;
            if (pick.rem == 0) { pick.ct = t; done++; }
        }
    }

    private static void roundRobin(List<Proc> ps, int q, List<Seg> g) {
        List<Proc> list = new ArrayList<>(ps);
        list.sort(Comparator.comparingInt((Proc p) -> p.at).thenComparingInt(p -> p.order));
        Deque<Proc> queue = new ArrayDeque<>();
        int n = list.size(), idx = 0, t = 0, done = 0;
        while (done < n) {
            if (queue.isEmpty() && t < list.get(idx).at) { addSeg(g, "IDLE", t, list.get(idx).at); t = list.get(idx).at; }
            while (idx < n && list.get(idx).at <= t) queue.add(list.get(idx++));
            Proc p = queue.poll();
            if (p.rt < 0) p.rt = t - p.at;
            int run = Math.min(q, p.rem);
            addSeg(g, p.id, t, t + run);
            t += run;
            p.rem -= run;
            while (idx < n && list.get(idx).at <= t) queue.add(list.get(idx++)); // new arrivals first
            if (p.rem > 0) queue.add(p); else { p.ct = t; done++; }
        }
    }

    static String ganttText(List<Seg> g) {
        StringBuilder sb = new StringBuilder();
        int lim = Math.min(g.size(), 80);
        for (int i = 0; i < lim; i++) {
            Seg s = g.get(i);
            sb.append('[').append(s.id).append(' ').append(s.s).append('-').append(s.e).append("] ");
        }
        if (g.size() > lim) sb.append("... (+").append(g.size() - lim).append(" more segments)");
        return sb.toString();
    }

    static Color colorFor(String id) {
        return Color.getHSBColor((Math.abs(id.hashCode()) % 360) / 360f, 0.35f, 0.95f);
    }

    /** Draws one Gantt chart row per algorithm. */
    static class GanttPanel extends JPanel {
        static final int LEFT = 20, ROW = 95;
        final List<SchedResult> data;
        final double unit;

        GanttPanel(List<SchedResult> d) {
            data = d;
            int m = 1;
            for (SchedResult r : d) for (Seg s : r.gantt) m = Math.max(m, s.e);
            unit = Math.max(1.5, Math.min(40, 1100.0 / m));
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension((int) Math.min(200000.0, LEFT + m * unit + 40), 20 + d.size() * ROW));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int y = 28;
            for (SchedResult r : data) {
                g.setColor(Color.BLACK);
                g.setFont(g.getFont().deriveFont(Font.BOLD));
                g.drawString(r.name, LEFT, y - 8);
                g.setFont(g.getFont().deriveFont(Font.PLAIN));
                FontMetrics fm = g.getFontMetrics();
                int lastTick = -1000;
                for (Seg s : r.gantt) {
                    int x = LEFT + (int) Math.round(s.s * unit);
                    int w = Math.max(1, (int) Math.round((s.e - s.s) * unit));
                    g.setColor(s.id.equals("IDLE") ? new Color(215, 215, 215) : colorFor(s.id));
                    g.fillRect(x, y, w, 34);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, w, 34);
                    if (fm.stringWidth(s.id) + 6 <= w) g.drawString(s.id, x + (w - fm.stringWidth(s.id)) / 2, y + 22);
                    String t = String.valueOf(s.s);
                    if (x - lastTick > fm.stringWidth(t) + 8) { g.drawString(t, x, y + 50); lastTick = x; }
                }
                if (!r.gantt.isEmpty()) {
                    Seg l = r.gantt.get(r.gantt.size() - 1);
                    String t = String.valueOf(l.e);
                    int x = LEFT + (int) Math.round(l.e * unit);
                    if (x - lastTick > fm.stringWidth(t) + 8) g.drawString(t, x, y + 50);
                }
                y += ROW;
            }
        }
    }

    static class CpuPanel extends ModulePanel {
        DataTable table;
        JComboBox<String> algoBox;
        JTextField quantum = field("2", 4), nField = field("20", 4);

        CpuPanel() {
            table = new DataTable("Processes (add as many rows as you need)",
                new String[]{"Process ID", "Arrival Time", "Burst Time", "Priority (lower # = higher)"},
                () -> new Object[]{"P" + (this.table.rows() + 1), "", "", ""});
            String[] items = Arrays.copyOf(CPU_NAMES, CPU_NAMES.length + 1);
            items[CPU_NAMES.length] = "Compare All";
            algoBox = new JComboBox<>(items);
            inputPanel.add(flow(new JLabel("Algorithm:"), algoBox, new JLabel("Time Quantum (RR):"), quantum,
                button("Run Simulation", e -> run()), button("Load Sample", e -> sample()),
                new JLabel("   N:"), nField, button("Random N", e -> random())), BorderLayout.NORTH);
            inputPanel.add(table, BorderLayout.CENTER);
            sample();
        }

        void sample() {
            table.setRows(new Object[][]{{"P1", 0, 5, 2}, {"P2", 1, 3, 1}, {"P3", 2, 8, 4}, {"P4", 3, 6, 3}, {"P5", 4, 2, 5}});
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                Object[][] d = new Object[n][];
                for (int i = 0; i < n; i++) d[i] = new Object[]{"P" + (i + 1), RNG.nextInt(Math.max(5, n)), 1 + RNG.nextInt(20), 1 + RNG.nextInt(5)};
                table.setRows(d);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        List<Proc> parse(boolean needPr) throws InputException {
            if (table.rows() == 0) throw new InputException("Add at least one process.");
            List<Proc> ps = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (int r = 0; r < table.rows(); r++) {
                String row = "Row " + (r + 1);
                String id = table.get(r, 0).trim();
                if (id.isEmpty()) throw new InputException(row + ": Process ID is blank.");
                if (!ids.add(id)) throw new InputException(row + ": duplicate Process ID \"" + id + "\".");
                int at = toInt(table.get(r, 1), row + " Arrival Time", 0);
                int bt = toInt(table.get(r, 2), row + " Burst Time", 1);
                int pr = (!needPr && table.get(r, 3).trim().isEmpty()) ? 0 : toInt(table.get(r, 3), row + " Priority", 0);
                Proc p = new Proc(id, at, bt, pr);
                p.order = r;
                ps.add(p);
            }
            long maxAt = 0, sum = 0;
            for (Proc p : ps) { maxAt = Math.max(maxAt, p.at); sum += p.bt; }
            if (maxAt + sum > 1_000_000_000L)
                throw new InputException("Arrival and burst times are too large (their total must stay below 1,000,000,000).");
            return ps;
        }

        void run() {
            table.stop();
            clearOutput();
            try {
                int sel = algoBox.getSelectedIndex();
                boolean all = sel == CPU_NAMES.length;
                List<Proc> ps = parse(all || sel == 3 || sel == 4);
                int q = (all || sel == 5) ? toInt(quantum.getText(), "Time Quantum", 1) : 1;
                List<SchedResult> rs = new ArrayList<>();
                if (all) for (int i = 0; i < CPU_NAMES.length; i++) rs.add(schedule(i, ps, q));
                else rs.add(schedule(sel, ps, q));
                show(rs, all);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        List<Object[]> resultRows(SchedResult r) {
            List<Object[]> rows = new ArrayList<>();
            for (Proc p : r.procs) rows.add(new Object[]{p.id, p.at, p.bt, p.pr, p.ct, p.tat, p.wt, p.rt});
            rows.add(new Object[]{"AVERAGE", "", "", "", "", f2(r.avgTAT()), f2(r.avgWT()), f2(r.avgRT())});
            return rows;
        }

        void show(List<SchedResult> rs, boolean all) {
            String[] cols = {"Process ID", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"};
            StringBuilder sb = new StringBuilder();
            SchedResult best = rs.get(0);
            for (SchedResult r : rs) {
                if (r.avgWT() < best.avgWT()) best = r;
                sb.append("=== ").append(r.name).append(" ===\nGantt: ").append(ganttText(r.gantt)).append('\n')
                  .append("Turnaround = Completion - Arrival | Waiting = Turnaround - Burst\n")
                  .append("Avg Waiting: ").append(f2(r.avgWT())).append("   Avg Turnaround: ").append(f2(r.avgTAT()))
                  .append("   Avg Response: ").append(f2(r.avgRT())).append("\nCPU Utilization: ").append(f2(r.cpuUtil()))
                  .append(" %   Throughput: ").append(String.format("%.4f", r.throughput())).append(" processes/unit\n\n");
            }
            if (all) {
                List<Object[]> cmp = new ArrayList<>();
                for (SchedResult r : rs) cmp.add(new Object[]{r.name, f2(r.avgWT()), f2(r.avgTAT()), f2(r.avgRT()), f2(r.cpuUtil()) + " %", String.format("%.4f", r.throughput())});
                addTab("Comparison", scroll(tableOf(new String[]{"Algorithm", "Avg Waiting", "Avg Turnaround", "Avg Response", "CPU Utilization", "Throughput"}, cmp)));
                addTab("Gantt Charts", scroll(new GanttPanel(rs)));
                for (SchedResult r : rs) tabs.addTab(r.name, scroll(tableOf(cols, resultRows(r))));
                sb.append("Best (lowest average waiting time): ").append(best.name).append('\n');
                tabs.setSelectedIndex(0);
            } else {
                addTab("Results", scroll(tableOf(cols, resultRows(rs.get(0)))));
                tabs.addTab("Gantt Chart", scroll(new GanttPanel(rs)));
            }
            log.setText(sb.toString());
            log.setCaretPosition(0);
        }
    }

    // =====================================================================
    //  MODULE 2: BANKER'S ALGORITHM
    // =====================================================================

    static class SafetyResult {
        boolean safe;
        List<Integer> sequence = new ArrayList<>();
        List<Integer> stuck = new ArrayList<>();
        List<Object[]> steps = new ArrayList<>();
        int[][] need;
    }

    static int[][] needMatrix(int[][] alloc, int[][] max) {
        int[][] need = new int[alloc.length][alloc[0].length];
        for (int i = 0; i < alloc.length; i++)
            for (int j = 0; j < alloc[0].length; j++) need[i][j] = max[i][j] - alloc[i][j];
        return need;
    }

    static boolean le(int[] a, int[] b) {
        for (int j = 0; j < a.length; j++) if (a[j] > b[j]) return false;
        return true;
    }

    /** Safety algorithm: repeatedly finish any process whose Need <= Work, then release its Allocation. */
    static SafetyResult safety(int[][] alloc, int[][] max, int[] avail) {
        int n = alloc.length, m = avail.length;
        SafetyResult r = new SafetyResult();
        r.need = needMatrix(alloc, max);
        int[] work = avail.clone();
        boolean[] fin = new boolean[n];
        int count = 0, step = 0;
        boolean progress = true;
        while (count < n && progress) {
            progress = false;
            for (int i = 0; i < n; i++) {
                if (!fin[i] && le(r.need[i], work)) {
                    int[] before = work.clone();
                    for (int j = 0; j < m; j++) work[j] += alloc[i][j];
                    r.steps.add(new Object[]{++step, "P" + i, str(r.need[i]), str(before), str(alloc[i]), str(work)});
                    fin[i] = true;
                    r.sequence.add(i);
                    count++;
                    progress = true;
                }
            }
        }
        r.safe = count == n;
        for (int i = 0; i < n; i++) if (!fin[i]) r.stuck.add(i);
        return r;
    }

    static class RequestResult {
        String status; // GRANTED, WAIT, ERROR, UNSAFE
        String message;
        SafetyResult safety;
    }

    /** Resource-Request algorithm for process pid. */
    static RequestResult request(int[][] alloc, int[][] max, int[] avail, int pid, int[] req) {
        RequestResult rr = new RequestResult();
        int[][] need = needMatrix(alloc, max);
        if (!le(req, need[pid])) {
            rr.status = "ERROR";
            rr.message = "P" + pid + " asked for more than its declared maximum claim (Request > Need).";
            return rr;
        }
        if (!le(req, avail)) {
            rr.status = "WAIT";
            rr.message = "Resources not available (Request > Available). P" + pid + " must wait.";
            return rr;
        }
        int[][] a2 = new int[alloc.length][];
        for (int i = 0; i < alloc.length; i++) a2[i] = alloc[i].clone();
        int[] av2 = avail.clone();
        for (int j = 0; j < req.length; j++) { av2[j] -= req[j]; a2[pid][j] += req[j]; }
        rr.safety = safety(a2, max, av2);
        if (rr.safety.safe) {
            rr.status = "GRANTED";
            rr.message = "Request can be GRANTED. Resulting state is safe; sequence: " + seqText(rr.safety);
        } else {
            rr.status = "UNSAFE";
            rr.message = "Request DENIED: granting it would lead to an UNSAFE state.";
        }
        return rr;
    }

    static String seqText(SafetyResult r) {
        StringBuilder sb = new StringBuilder("<");
        for (int i = 0; i < r.sequence.size(); i++) { if (i > 0) sb.append(", "); sb.append('P').append(r.sequence.get(i)); }
        return sb.append('>').toString();
    }

    /** Editable matrix with fixed row labels (P0, P1, ...) and columns R0..R(m-1). */
    static class MatrixTable extends JPanel {
        final DefaultTableModel model;
        final JTable table;
        final String title;

        MatrixTable(String title, int rows, int cols, String prefix) {
            super(new BorderLayout());
            this.title = title;
            String[] names = new String[cols + 1];
            names[0] = prefix == null ? "" : "Process";
            for (int j = 0; j < cols; j++) names[j + 1] = "R" + j;
            model = new DefaultTableModel(names, rows) {
                @Override public boolean isCellEditable(int r, int c) { return c > 0; }
            };
            for (int r = 0; r < rows; r++) {
                model.setValueAt(prefix == null ? "Avail" : prefix + r, r, 0);
                for (int c = 0; c < cols; c++) model.setValueAt("0", r, c + 1);
            }
            table = new JTable(model);
            styleTable(table);
            table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            if (cols > 6) table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            setBorder(BorderFactory.createTitledBorder(title));
            add(scroll(table), BorderLayout.CENTER);
        }

        int[][] read() throws InputException {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            int rows = model.getRowCount(), cols = model.getColumnCount() - 1;
            int[][] d = new int[rows][cols];
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++)
                    d[r][c] = toInt(String.valueOf(model.getValueAt(r, c + 1)), title + " [" + model.getValueAt(r, 0) + ", R" + c + "]", 0);
            return d;
        }

        void set(int[][] d) {
            for (int r = 0; r < d.length; r++)
                for (int c = 0; c < d[r].length; c++) model.setValueAt(String.valueOf(d[r][c]), r, c + 1);
        }
    }

    static class BankerPanel extends ModulePanel {
        JTextField nField = field("5", 4), mField = field("3", 4), reqProc = field("1", 4), reqVec = field("1,0,2", 12);
        MatrixTable alloc, max, avail;
        final JPanel matrices = new JPanel(new GridLayout(1, 3, 8, 0));

        BankerPanel() {
            inputPanel.add(flow(new JLabel("Processes:"), nField, new JLabel("Resource types:"), mField,
                button("Generate Tables", e -> generate()), button("Load Sample", e -> sample()),
                button("Random Fill", e -> randomFill()), button("Check Safety", e -> checkSafety())), BorderLayout.NORTH);
            inputPanel.add(matrices, BorderLayout.CENTER);
            inputPanel.add(flow(new JLabel("Resource request - Process #:"), reqProc, new JLabel("Request vector:"), reqVec,
                button("Check Request", e -> checkRequest())), BorderLayout.SOUTH);
            sample();
        }

        void build(int n, int m) {
            alloc = new MatrixTable("Allocation", n, m, "P");
            max = new MatrixTable("Max Demand", n, m, "P");
            avail = new MatrixTable("Available", 1, m, null);
            matrices.removeAll();
            matrices.add(alloc); matrices.add(max); matrices.add(avail);
            matrices.revalidate(); matrices.repaint();
        }

        void generate() {
            try {
                build(toInt(nField.getText(), "Number of processes", 1), toInt(mField.getText(), "Number of resource types", 1));
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void sample() {
            nField.setText("5"); mField.setText("3"); build(5, 3);
            alloc.set(new int[][]{{0, 1, 0}, {2, 0, 0}, {3, 0, 2}, {2, 1, 1}, {0, 0, 2}});
            max.set(new int[][]{{7, 5, 3}, {3, 2, 2}, {9, 0, 2}, {2, 2, 2}, {4, 3, 3}});
            avail.set(new int[][]{{3, 3, 2}});
            reqProc.setText("1"); reqVec.setText("1,0,2");
        }

        void randomFill() {
            int n = alloc.model.getRowCount(), m = avail.model.getColumnCount() - 1;
            int[][] a = new int[n][m], mx = new int[n][m], av = new int[1][m];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < m; j++) { mx[i][j] = RNG.nextInt(10); a[i][j] = RNG.nextInt(mx[i][j] + 1); }
            for (int j = 0; j < m; j++) av[0][j] = RNG.nextInt(10);
            alloc.set(a); max.set(mx); avail.set(av);
        }

        void validate(int[][] a, int[][] mx) throws InputException {
            for (int i = 0; i < a.length; i++)
                for (int j = 0; j < a[i].length; j++)
                    if (a[i][j] > mx[i][j])
                        throw new InputException("Inconsistent input: Allocation of P" + i + ", R" + j + " (" + a[i][j] + ") exceeds its Max (" + mx[i][j] + ").");
        }

        void displaySafety(SafetyResult r, int[][] a, int[][] mx, int[] av, String header) {
            List<Object[]> rows = new ArrayList<>();
            for (int i = 0; i < a.length; i++) rows.add(new Object[]{"P" + i, str(a[i]), str(mx[i]), str(r.need[i])});
            addTab("Need Matrix", scroll(tableOf(new String[]{"Process", "Allocation", "Max", "Need = Max - Allocation"}, rows)));
            tabs.addTab("Safety Steps", scroll(tableOf(new String[]{"Step", "Process", "Need", "Available (Work) Before", "Allocation Released", "Available (Work) After"}, r.steps)));
            StringBuilder sb = new StringBuilder(header);
            sb.append("Initial Available: ").append(str(av)).append('\n');
            if (r.safe) sb.append("RESULT: SAFE STATE\nSafe sequence: ").append(seqText(r)).append('\n');
            else {
                sb.append("RESULT: UNSAFE STATE - deadlock is possible.\nProcesses that cannot finish: ");
                for (int i = 0; i < r.stuck.size(); i++) { if (i > 0) sb.append(", "); sb.append('P').append(r.stuck.get(i)); }
                sb.append('\n');
                if (!r.sequence.isEmpty()) sb.append("Partial sequence before getting stuck: ").append(seqText(r)).append('\n');
            }
            log.setText(sb.toString());
        }

        void checkSafety() {
            clearOutput();
            try {
                int[][] a = alloc.read(), mx = max.read();
                int[] av = avail.read()[0];
                validate(a, mx);
                displaySafety(safety(a, mx, av), a, mx, av, "Safety Algorithm: Work = Available; a process can finish if Need <= Work.\n");
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void checkRequest() {
            clearOutput();
            try {
                int[][] a = alloc.read(), mx = max.read();
                int[] av = avail.read()[0];
                validate(a, mx);
                int pid = toInt(reqProc.getText(), "Request process number", 0);
                if (pid >= a.length) throw new InputException("Process number must be between 0 and " + (a.length - 1) + ".");
                int[] req = toIntList(reqVec.getText(), "Request vector", 0);
                if (req.length != av.length) throw new InputException("Request vector must have exactly " + av.length + " values.");
                RequestResult rr = request(a, mx, av, pid, req);
                String header = "Resource-Request: P" + pid + " requests " + str(req) + "\n" + rr.status + ": " + rr.message + "\n\n";
                if (rr.safety != null) {
                    int[][] a2 = new int[a.length][];
                    for (int i = 0; i < a.length; i++) a2[i] = a[i].clone();
                    int[] av2 = av.clone();
                    for (int j = 0; j < req.length; j++) { av2[j] -= req[j]; a2[pid][j] += req[j]; }
                    displaySafety(rr.safety, a2, mx, av2, header + "State AFTER tentatively granting the request:\n");
                } else log.setText(header);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 3: PAGING
    // =====================================================================

    /** Returns {status, page, offset, frame, physical}. status: 0 OK, 1 page fault, 2 invalid (beyond process). */
    static long[] pageTranslate(int pageSize, long procSize, int[] frameOfPage, long addr) {
        long page = addr / pageSize, off = addr % pageSize;
        if (addr >= procSize || page >= frameOfPage.length) return new long[]{2, page, off, -1, -1};
        int frame = frameOfPage[(int) page];
        if (frame < 0) return new long[]{1, page, off, -1, -1};
        return new long[]{0, page, off, frame, (long) frame * pageSize + off};
    }

    static class PagingPanel extends ModulePanel {
        JTextField pageSize = field("1024", 6), frames = field("8", 6), procSize = field("5000", 8),
            addrs = field("0 1023 1024 2500 3000 4999 5000 9999", 40), nField = field("20", 4);
        DataTable pt;

        PagingPanel() {
            pt = new DataTable("Page Table  (Frame = -1 means page is not in memory)", new String[]{"Page #", "Frame #"},
                () -> new Object[]{this.pt.rows(), ""});
            inputPanel.add(flow(new JLabel("Page size:"), pageSize, new JLabel("Physical frames:"), frames,
                new JLabel("Process size:"), procSize, button("Auto-Generate Page Table", e -> autoGen())), BorderLayout.NORTH);
            inputPanel.add(pt, BorderLayout.CENTER);
            inputPanel.add(flow(new JLabel("Logical addresses:"), addrs, button("Translate", e -> translate()),
                button("Load Sample", e -> sample()), new JLabel("N:"), nField, button("Random N", e -> random())), BorderLayout.SOUTH);
            sample();
        }

        void sample() {
            pageSize.setText("1024"); frames.setText("8"); procSize.setText("5000");
            addrs.setText("0 1023 1024 2500 3000 4999 5000 9999");
            pt.setRows(new Object[][]{{0, 5}, {1, 2}, {2, 7}, {3, -1}, {4, 0}});
        }

        void autoGen() {
            try {
                int ps = toInt(pageSize.getText(), "Page size", 1), f = toInt(frames.getText(), "Physical frames", 1);
                long sz = toInt(procSize.getText(), "Process size", 1);
                long pages = (sz + ps - 1) / ps;
                if (pages > 1_000_000) throw new InputException("That would need " + pages + " pages - too many to list in the table. Use a larger page size.");
                List<Integer> fl = new ArrayList<>();
                for (int i = 0; i < f; i++) fl.add(i);
                Collections.shuffle(fl, RNG);
                Object[][] d = new Object[(int) pages][];
                for (int p = 0; p < pages; p++) d[p] = new Object[]{p, p < f ? fl.get(p) : -1};
                pt.setRows(d);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                if (n > 1_000_000) throw new InputException("N is too large for the page-table view (maximum 1,000,000 pages).");
                pageSize.setText("256");
                procSize.setText(String.valueOf(n * 256));
                frames.setText(String.valueOf(n + n / 2 + 1));
                autoGen();
                int[] a = new int[n * 2];
                for (int i = 0; i < a.length; i++) a[i] = RNG.nextInt(n * 256 + 256);
                addrs.setText(joinInts(a));
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void translate() {
            pt.stop();
            clearOutput();
            try {
                int ps = toInt(pageSize.getText(), "Page size", 1), f = toInt(frames.getText(), "Physical frames", 1);
                int sz = toInt(procSize.getText(), "Process size", 1);
                int pages = (int) (((long) sz + ps - 1) / ps);
                int[] frameOf = new int[pages];
                Arrays.fill(frameOf, -1);
                boolean[] seenPage = new boolean[pages];
                Map<Integer, Integer> frameOwner = new HashMap<>();
                for (int r = 0; r < pt.rows(); r++) {
                    String row = "Page table row " + (r + 1);
                    int p = toInt(pt.get(r, 0), row + " Page #", 0);
                    int fr = toInt(pt.get(r, 1), row + " Frame #", -1);
                    if (p >= pages) throw new InputException(row + ": page " + p + " does not exist (process has " + pages + " pages: 0.." + (pages - 1) + ").");
                    if (fr >= f) throw new InputException(row + ": frame " + fr + " does not exist (physical memory has " + f + " frames: 0.." + (f - 1) + ").");
                    if (seenPage[p]) throw new InputException(row + ": page " + p + " is listed twice.");
                    seenPage[p] = true;
                    if (fr >= 0) {
                        if (frameOwner.containsKey(fr)) throw new InputException("Frame " + fr + " is mapped by both page " + frameOwner.get(fr) + " and page " + p + ".");
                        frameOwner.put(fr, p);
                    }
                    frameOf[p] = fr;
                }
                int[] list = toIntList(addrs.getText(), "Logical addresses", 0);
                List<Object[]> rows = new ArrayList<>();
                int ok = 0, faults = 0, invalid = 0;
                for (int a : list) {
                    long[] t = pageTranslate(ps, sz, frameOf, a);
                    String status = t[0] == 0 ? "OK" : t[0] == 1 ? "PAGE FAULT (not in memory)" : "INVALID (beyond process size)";
                    if (t[0] == 0) ok++; else if (t[0] == 1) faults++; else invalid++;
                    rows.add(new Object[]{a, t[1], t[2], t[3] < 0 ? "-" : t[3], t[4] < 0 ? "-" : t[4], status});
                }
                addTab("Address Translation", scroll(tableOf(new String[]{"Logical Address", "Page #", "Offset", "Frame #", "Physical Address", "Status"}, rows)));
                List<Object[]> pr = new ArrayList<>();
                for (int p = 0; p < pages; p++) pr.add(new Object[]{p, frameOf[p] < 0 ? "-" : frameOf[p], frameOf[p] < 0 ? "-" : (long) frameOf[p] * ps, frameOf[p] < 0 ? "NOT IN MEMORY" : "LOADED"});
                tabs.addTab("Page Table", scroll(tableOf(new String[]{"Page #", "Frame #", "Frame Start Address", "State"}, pr)));
                log.setText("Page # = address / page size      Offset = address mod page size\n"
                    + "Physical address = Frame # x page size + offset\n\n"
                    + "Process size: " + sz + "   Pages: " + pages + "   Page size: " + ps + "   Frames: " + f
                    + "\nPhysical memory: " + (long) f * ps + "   Internal fragmentation in last page: " + ((long) pages * ps - sz)
                    + "\nTranslated " + list.length + " address(es): " + ok + " OK, " + faults + " page fault(s), " + invalid + " invalid.\n");
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 4: PAGE REPLACEMENT
    // =====================================================================

    static final String[] PR_NAMES = {"FIFO", "LRU", "Optimal"};

    static class PRResult {
        String name;
        int frames, faults, hits;
        List<Object[]> rows = new ArrayList<>();
        double hitRatio() { return 100.0 * hits / (hits + faults); }
    }

    /** algo: 0 FIFO, 1 LRU, 2 Optimal. Records the frame contents after every reference. */
    static PRResult replace(int algo, int[] ref, int F) {
        int n = ref.length;
        PRResult res = new PRResult();
        res.name = PR_NAMES[algo];
        res.frames = F;
        int[] fr = new int[F];
        Arrays.fill(fr, -1);
        int[] lastUsed = new int[F];     // LRU bookkeeping
        int[] frameNext = new int[F];    // Optimal: next index at which the frame's page is used
        int[] nextUse = new int[n];
        Map<Integer, Integer> last = new HashMap<>();
        for (int i = n - 1; i >= 0; i--) { nextUse[i] = last.getOrDefault(ref[i], Integer.MAX_VALUE); last.put(ref[i], i); }
        int fifoPtr = 0;
        for (int i = 0; i < n; i++) {
            int page = ref[i], pos = -1;
            for (int f = 0; f < F; f++) if (fr[f] == page) { pos = f; break; }
            String result, victim = "-";
            if (pos >= 0) {
                res.hits++; result = "HIT";
                lastUsed[pos] = i; frameNext[pos] = nextUse[i];
            } else {
                res.faults++; result = "FAULT";
                int target = -1;
                for (int f = 0; f < F; f++) if (fr[f] == -1) { target = f; break; }
                if (target < 0) {
                    if (algo == 0) { target = fifoPtr; fifoPtr = (fifoPtr + 1) % F; }
                    else if (algo == 1) { target = 0; for (int f = 1; f < F; f++) if (lastUsed[f] < lastUsed[target]) target = f; }
                    else { target = 0; for (int f = 1; f < F; f++) if (frameNext[f] > frameNext[target]) target = f; }
                    victim = String.valueOf(fr[target]);
                }
                fr[target] = page; lastUsed[target] = i; frameNext[target] = nextUse[i];
            }
            Object[] row = new Object[F + 4];
            row[0] = i + 1; row[1] = page;
            for (int f = 0; f < F; f++) row[2 + f] = fr[f] < 0 ? "-" : String.valueOf(fr[f]);
            row[F + 2] = result; row[F + 3] = victim;
            res.rows.add(row);
        }
        return res;
    }

    static String[] prColumns(int F) {
        String[] c = new String[F + 4];
        c[0] = "Step"; c[1] = "Page";
        for (int f = 0; f < F; f++) c[2 + f] = "Frame " + (f + 1);
        c[F + 2] = "Result"; c[F + 3] = "Replaced";
        return c;
    }

    static class PageReplacementPanel extends ModulePanel {
        JTextField refField = field("7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1", 50), framesField = field("3", 4), nField = field("200", 5);
        JComboBox<String> algoBox = new JComboBox<>(new String[]{"FIFO", "LRU", "Optimal", "Compare All"});

        PageReplacementPanel() {
            JPanel p = new JPanel(new GridLayout(0, 1));
            p.add(flow(new JLabel("Reference string (any length):"), refField));
            p.add(flow(new JLabel("Number of frames:"), framesField, new JLabel("Algorithm:"), algoBox,
                button("Run", e -> run()), button("Load Sample", e -> sample()), new JLabel("   N:"), nField, button("Random N", e -> random())));
            inputPanel.add(p, BorderLayout.NORTH);
        }

        void sample() { refField.setText("7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1"); framesField.setText("3"); }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                int range = Math.max(5, n / 10);
                int[] a = new int[n];
                for (int i = 0; i < n; i++) a[i] = RNG.nextInt(range);
                refField.setText(joinInts(a));
                framesField.setText(String.valueOf(Math.max(3, range / 3)));
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void run() {
            clearOutput();
            try {
                int[] ref = toIntList(refField.getText(), "Reference string", 0);
                int requestedF = toInt(framesField.getText(), "Number of frames", 1);
                int F = Math.min(requestedF, ref.length); // more frames than references can never matter
                int sel = algoBox.getSelectedIndex();
                List<PRResult> rs = new ArrayList<>();
                if (sel == 3) for (int i = 0; i < 3; i++) rs.add(replace(i, ref, F)); else rs.add(replace(sel, ref, F));
                StringBuilder sb = new StringBuilder("References: " + ref.length + "   Frames: " + requestedF + "\n");
                if (F < requestedF) sb.append("(Only ").append(F).append(" frame columns are shown: extra frames beyond the reference count are never needed.)\n");
                if (sel == 3) {
                    List<Object[]> cmp = new ArrayList<>();
                    for (PRResult r : rs) cmp.add(new Object[]{r.name, r.faults, r.hits, f2(r.hitRatio()) + " %", f2(100 - r.hitRatio()) + " %"});
                    addTab("Comparison", scroll(tableOf(new String[]{"Algorithm", "Page Faults", "Page Hits", "Hit Ratio", "Fault Ratio"}, cmp)));
                }
                for (PRResult r : rs) {
                    addTab(r.name, scroll(tableOf(prColumns(F), r.rows)));
                    sb.append(r.name).append(": faults = ").append(r.faults).append(", hits = ").append(r.hits)
                      .append(", hit ratio = ").append(f2(r.hitRatio())).append(" %\n");
                }
                tabs.setSelectedIndex(0);
                log.setText(sb.toString());
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 5: SEGMENTATION
    // =====================================================================

    /** Returns {status, physical}. status: 0 OK, 1 undefined segment, 2 offset >= limit. */
    static long[] segTranslate(Map<Integer, int[]> table, int seg, int off) {
        int[] bl = table.get(seg);
        if (bl == null) return new long[]{1, -1};
        if (off >= bl[1]) return new long[]{2, -1};
        return new long[]{0, (long) bl[0] + off};
    }

    static class SegmentationPanel extends ModulePanel {
        DataTable segs, addrs;
        JTextField nField = field("20", 4);

        SegmentationPanel() {
            segs = new DataTable("Segment Table", new String[]{"Segment #", "Base Address", "Limit"},
                () -> new Object[]{this.segs.rows(), "", ""});
            addrs = new DataTable("Logical Addresses (segment, offset)", new String[]{"Segment #", "Offset"},
                () -> new Object[]{"", ""});
            JPanel two = new JPanel(new GridLayout(1, 2, 8, 0));
            two.add(segs); two.add(addrs);
            inputPanel.add(flow(button("Translate", e -> translate()), button("Load Sample", e -> sample()),
                new JLabel("   N:"), nField, button("Random N", e -> random())), BorderLayout.NORTH);
            inputPanel.add(two, BorderLayout.CENTER);
            sample();
        }

        void sample() {
            segs.setRows(new Object[][]{{0, 1400, 1000}, {1, 6300, 400}, {2, 4300, 400}, {3, 3200, 1100}, {4, 4700, 1000}});
            addrs.setRows(new Object[][]{{2, 53}, {3, 852}, {0, 1222}, {1, 0}, {4, 999}, {4, 1000}, {5, 10}});
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                Object[][] s = new Object[n][];
                int base = RNG.nextInt(100);
                for (int i = 0; i < n; i++) {
                    int limit = 100 + RNG.nextInt(900);
                    s[i] = new Object[]{i, base, limit};
                    base += limit + RNG.nextInt(50);
                }
                segs.setRows(s);
                Object[][] a = new Object[n * 2][];
                for (int i = 0; i < a.length; i++) {
                    int sg = RNG.nextInt(n + 1);
                    int lim = sg < n ? (Integer) s[sg][2] : 500;
                    a[i] = new Object[]{sg, RNG.nextInt(lim + lim / 5)};
                }
                addrs.setRows(a);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void translate() {
            segs.stop(); addrs.stop();
            clearOutput();
            try {
                if (segs.rows() == 0) throw new InputException("Define at least one segment.");
                if (addrs.rows() == 0) throw new InputException("Enter at least one logical address.");
                Map<Integer, int[]> table = new TreeMap<>();
                for (int r = 0; r < segs.rows(); r++) {
                    String row = "Segment row " + (r + 1);
                    int s = toInt(segs.get(r, 0), row + " Segment #", 0);
                    int base = toInt(segs.get(r, 1), row + " Base", 0);
                    int lim = toInt(segs.get(r, 2), row + " Limit", 1);
                    if (table.containsKey(s)) throw new InputException(row + ": segment " + s + " is defined twice.");
                    table.put(s, new int[]{base, lim});
                }
                List<Object[]> sr = new ArrayList<>();
                for (Map.Entry<Integer, int[]> e : table.entrySet())
                    sr.add(new Object[]{e.getKey(), e.getValue()[0], e.getValue()[1], (long) e.getValue()[0] + e.getValue()[1] - 1});
                StringBuilder sb = new StringBuilder("Physical address = Base + Offset, valid only if 0 <= Offset < Limit.\n");
                List<int[]> byBase = new ArrayList<>();
                for (Map.Entry<Integer, int[]> e : table.entrySet()) byBase.add(new int[]{e.getKey(), e.getValue()[0], e.getValue()[1]});
                byBase.sort(Comparator.comparingInt(a -> a[1]));
                for (int i = 0; i + 1 < byBase.size(); i++)
                    if ((long) byBase.get(i)[1] + byBase.get(i)[2] > byBase.get(i + 1)[1])
                        sb.append("WARNING: segments ").append(byBase.get(i)[0]).append(" and ").append(byBase.get(i + 1)[0]).append(" overlap in physical memory.\n");
                List<Object[]> rows = new ArrayList<>();
                int ok = 0, bad = 0;
                for (int r = 0; r < addrs.rows(); r++) {
                    String row = "Address row " + (r + 1);
                    int s = toInt(addrs.get(r, 0), row + " Segment #", 0);
                    int off = toInt(addrs.get(r, 1), row + " Offset", 0);
                    long[] t = segTranslate(table, s, off);
                    int[] bl = table.get(s);
                    String status = t[0] == 0 ? "OK" : t[0] == 1 ? "SEGMENTATION FAULT (undefined segment)" : "SEGMENTATION FAULT (offset >= limit)";
                    if (t[0] == 0) ok++; else bad++;
                    rows.add(new Object[]{s, off, bl == null ? "-" : bl[0], bl == null ? "-" : bl[1], t[1] < 0 ? "-" : t[1], status});
                }
                addTab("Translations", scroll(tableOf(new String[]{"Segment #", "Offset", "Base", "Limit", "Physical Address", "Status"}, rows)));
                tabs.addTab("Segment Table", scroll(tableOf(new String[]{"Segment #", "Base", "Limit", "End Address"}, sr)));
                sb.append(ok + bad).append(" address(es): ").append(ok).append(" valid, ").append(bad).append(" fault(s).\n");
                log.setText(sb.toString());
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 6: FRAGMENTATION (fixed partitions)
    // =====================================================================

    static final String[] FRAG_NAMES = {"First Fit", "Best Fit", "Worst Fit", "Next Fit"};

    static class FragResult {
        String name;
        int[] blockOf, holder;
        int[] blocks, procs;
        long internal, freeTotal, allocatedSize;
        int allocated, unallocated;
        double utilization() { long t = 0; for (int b : blocks) t += b; return 100.0 * allocatedSize / t; }
    }

    static FragResult allocate(int algo, int[] blocks, int[] procs) {
        int B = blocks.length;
        FragResult r = new FragResult();
        r.name = FRAG_NAMES[algo]; r.blocks = blocks; r.procs = procs;
        r.holder = new int[B]; Arrays.fill(r.holder, -1);
        r.blockOf = new int[procs.length]; Arrays.fill(r.blockOf, -1);
        int nextStart = 0;
        for (int p = 0; p < procs.length; p++) {
            int chosen = -1;
            if (algo == 3) {
                for (int k = 0; k < B; k++) {
                    int b = (nextStart + k) % B;
                    if (r.holder[b] < 0 && blocks[b] >= procs[p]) { chosen = b; break; }
                }
            } else {
                for (int b = 0; b < B; b++) {
                    if (r.holder[b] >= 0 || blocks[b] < procs[p]) continue;
                    if (chosen < 0 || (algo == 1 && blocks[b] < blocks[chosen]) || (algo == 2 && blocks[b] > blocks[chosen])) chosen = b;
                    if (algo == 0) break;
                }
            }
            if (chosen >= 0) { r.holder[chosen] = p; r.blockOf[p] = chosen; nextStart = (chosen + 1) % B; }
        }
        for (int b = 0; b < B; b++) {
            if (r.holder[b] >= 0) { r.internal += blocks[b] - procs[r.holder[b]]; r.allocatedSize += procs[r.holder[b]]; r.allocated++; }
            else r.freeTotal += blocks[b];
        }
        r.unallocated = procs.length - r.allocated;
        return r;
    }

    static class FragmentationPanel extends ModulePanel {
        DataTable blocks, procs;
        JComboBox<String> algoBox = new JComboBox<>(new String[]{"First Fit", "Best Fit", "Worst Fit", "Next Fit", "Compare All"});
        JTextField nField = field("20", 4);

        FragmentationPanel() {
            blocks = new DataTable("Memory Blocks (partition sizes)", new String[]{"Block", "Size"},
                () -> new Object[]{"B" + (this.blocks.rows() + 1), ""});
            procs = new DataTable("Processes (memory requests)", new String[]{"Process", "Size"},
                () -> new Object[]{"P" + (this.procs.rows() + 1), ""});
            JPanel two = new JPanel(new GridLayout(1, 2, 8, 0));
            two.add(blocks); two.add(procs);
            inputPanel.add(flow(new JLabel("Algorithm:"), algoBox, button("Allocate", e -> run()), button("Load Sample", e -> sample()),
                new JLabel("   N:"), nField, button("Random N", e -> random())), BorderLayout.NORTH);
            inputPanel.add(two, BorderLayout.CENTER);
            sample();
        }

        void sample() {
            int[] b = {100, 500, 200, 300, 600}, p = {212, 417, 112, 426};
            Object[][] bd = new Object[b.length][], pd = new Object[p.length][];
            for (int i = 0; i < b.length; i++) bd[i] = new Object[]{"B" + (i + 1), b[i]};
            for (int i = 0; i < p.length; i++) pd[i] = new Object[]{"P" + (i + 1), p[i]};
            blocks.setRows(bd); procs.setRows(pd);
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                Object[][] bd = new Object[n][], pd = new Object[n][];
                for (int i = 0; i < n; i++) {
                    bd[i] = new Object[]{"B" + (i + 1), 50 + RNG.nextInt(950)};
                    pd[i] = new Object[]{"P" + (i + 1), 20 + RNG.nextInt(700)};
                }
                blocks.setRows(bd); procs.setRows(pd);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        int[] readSizes(DataTable t, String what) throws InputException {
            t.stop();
            if (t.rows() == 0) throw new InputException("Enter at least one " + what + ".");
            int[] a = new int[t.rows()];
            for (int r = 0; r < a.length; r++) {
                if (t.get(r, 0).trim().isEmpty()) throw new InputException(what + " row " + (r + 1) + ": name is blank.");
                a[r] = toInt(t.get(r, 1), what + " row " + (r + 1) + " size", 1);
            }
            return a;
        }

        void run() {
            clearOutput();
            try {
                int[] b = readSizes(blocks, "memory block"), p = readSizes(procs, "process");
                int sel = algoBox.getSelectedIndex();
                List<FragResult> rs = new ArrayList<>();
                if (sel == 4) for (int i = 0; i < 4; i++) rs.add(allocate(i, b, p)); else rs.add(allocate(sel, b, p));
                StringBuilder sb = new StringBuilder("Internal fragmentation = block size - process size (wasted inside an allocated block).\n"
                    + "External fragmentation = free blocks that are too small for a waiting process.\n\n");
                if (sel == 4) {
                    List<Object[]> cmp = new ArrayList<>();
                    for (FragResult r : rs) cmp.add(new Object[]{r.name, r.allocated, r.unallocated, r.internal, r.unallocated > 0 ? r.freeTotal : 0, f2(r.utilization()) + " %"});
                    addTab("Comparison", scroll(tableOf(new String[]{"Algorithm", "Allocated", "Unallocated", "Internal Frag.", "External Frag.", "Memory in Use"}, cmp)));
                }
                for (FragResult r : rs) {
                    List<Object[]> rows = new ArrayList<>();
                    for (int i = 0; i < p.length; i++) {
                        int bk = r.blockOf[i];
                        String name = procs.get(i, 0).trim();
                        if (bk < 0) rows.add(new Object[]{name, p[i], "-", "-", "-", "UNALLOCATED"});
                        else rows.add(new Object[]{name, p[i], blocks.get(bk, 0).trim(), b[bk], b[bk] - p[i], "ALLOCATED"});
                    }
                    addTab(sel == 4 ? r.name : "Process Allocation", scroll(tableOf(new String[]{"Process", "Size", "Block", "Block Size", "Internal Frag.", "Status"}, rows)));
                    if (sel != 4) {
                        List<Object[]> mm = new ArrayList<>();
                        for (int k = 0; k < b.length; k++) {
                            int h = r.holder[k];
                            mm.add(new Object[]{blocks.get(k, 0).trim(), b[k], h < 0 ? "(free)" : procs.get(h, 0).trim(), h < 0 ? 0 : p[h], h < 0 ? "-" : b[k] - p[h]});
                        }
                        tabs.addTab("Memory Map", scroll(tableOf(new String[]{"Block", "Size", "Holds", "Used", "Internal Frag."}, mm)));
                    }
                    sb.append("=== ").append(r.name).append(" ===\nAllocated: ").append(r.allocated).append("   Unallocated: ").append(r.unallocated)
                      .append("\nTotal internal fragmentation: ").append(r.internal).append('\n');
                    if (r.unallocated > 0 && r.freeTotal > 0) {
                        long small = Long.MAX_VALUE;
                        for (int i = 0; i < p.length; i++) if (r.blockOf[i] < 0) small = Math.min(small, p[i]);
                        sb.append("EXTERNAL FRAGMENTATION: ").append(r.freeTotal).append(" free in separate unused block(s), but no single block can fit the waiting process(es)");
                        sb.append(r.freeTotal >= small ? " (combined free space WOULD fit the smallest waiting process - compaction would help).\n" : " (even combined, free space is smaller than the smallest waiting process).\n");
                    } else sb.append("No external fragmentation (every process was allocated, or no free block remains).\n");
                    sb.append("Memory in use by processes: ").append(f2(r.utilization())).append(" %\n\n");
                }
                tabs.setSelectedIndex(0);
                log.setText(sb.toString());
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 7: DISK SCHEDULING
    // =====================================================================

    static final String[] DISK_NAMES = {"FCFS", "SSTF", "SCAN", "C-SCAN", "LOOK", "C-LOOK"};

    static class DiskResult {
        String name; int head, maxC; boolean countJump;
        List<int[]> moves = new ArrayList<>(); // {from, to, isRequest, isJump}
        int cur;
        int movement(int[] m) { return (m[3] == 1 && !countJump) ? 0 : Math.abs(m[1] - m[0]); }
        long total() { long t = 0; for (int[] m : moves) t += movement(m); return t; }
        List<Integer> order() { List<Integer> o = new ArrayList<>(); for (int[] m : moves) if (m[2] == 1) o.add(m[1]); return o; }
        void go(int to, boolean req, boolean jump) { moves.add(new int[]{cur, to, req ? 1 : 0, jump ? 1 : 0}); cur = to; }
    }

    static DiskResult disk(int algo, int[] req, int head, int maxC, boolean right, boolean countJump) {
        DiskResult r = new DiskResult();
        r.name = DISK_NAMES[algo]; r.head = head; r.maxC = maxC; r.countJump = countJump; r.cur = head;
        int[] s = req.clone();
        Arrays.sort(s);
        if (algo == 0) { for (int q : req) r.go(q, true, false); return r; }
        if (algo == 1) {
            boolean[] done = new boolean[req.length];
            for (int k = 0; k < req.length; k++) {
                int best = -1;
                for (int i = 0; i < req.length; i++)
                    if (!done[i] && (best < 0 || Math.abs(req[i] - r.cur) < Math.abs(req[best] - r.cur))) best = i;
                done[best] = true;
                r.go(req[best], true, false);
            }
            return r;
        }
        // first = requests ahead of the head in the sweep direction (nearest first); second = requests behind it
        List<Integer> first = new ArrayList<>(), second = new ArrayList<>();
        if (right) {
            for (int v : s) if (v >= head) first.add(v);
            for (int i = s.length - 1; i >= 0; i--) if (s[i] < head) second.add(s[i]);
        } else {
            for (int i = s.length - 1; i >= 0; i--) if (s[i] <= head) first.add(s[i]);
            for (int v : s) if (v > head) second.add(v);
        }
        int end = right ? maxC : 0, other = right ? 0 : maxC;
        List<Integer> secondRev = new ArrayList<>(second);
        Collections.reverse(secondRev);
        switch (algo) {
            case 2: // SCAN: always travels to the disk end, then reverses
                for (int v : first) r.go(v, true, false);
                if (r.cur != end) r.go(end, false, false);
                for (int v : second) r.go(v, true, false);
                break;
            case 3: // C-SCAN: travels to the end, jumps to the other end, sweeps the same direction again
                for (int v : first) r.go(v, true, false);
                if (r.cur != end) r.go(end, false, false);
                if (!secondRev.isEmpty()) {
                    r.go(other, false, true);
                    for (int v : secondRev) r.go(v, true, false);
                }
                break;
            case 4: // LOOK: reverses at the last request
                for (int v : first) r.go(v, true, false);
                for (int v : second) r.go(v, true, false);
                break;
            default: // C-LOOK: jumps to the farthest request on the other side
                for (int v : first) r.go(v, true, false);
                for (int i = 0; i < secondRev.size(); i++) r.go(secondRev.get(i), true, i == 0);
        }
        return r;
    }

    /** Head-path chart: x = cylinder, y = service step (downwards). */
    static class DiskChart extends JPanel {
        final DiskResult r;
        static final int L = 40, R = 40, T = 40;
        final int STEP;

        DiskChart(DiskResult r) {
            this.r = r;
            STEP = Math.max(1, Math.min(22, 30000 / (r.moves.size() + 1)));
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(820, T + (r.moves.size() + 1) * STEP + 30));
        }

        int x(int c) { return L + (int) ((getWidth() - L - R) * (double) c / Math.max(1, r.maxC)); }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.BLACK);
            g.drawString("Cylinder 0", L - 10, 20);
            String mx = "Cylinder " + r.maxC;
            g.drawString(mx, x(r.maxC) - g.getFontMetrics().stringWidth(mx) + 10, 20);
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(x(0), 28, x(r.maxC), 28);
            boolean labels = r.moves.size() <= 60;
            int px = x(r.head), py = T;
            g.setColor(new Color(30, 90, 200));
            g.fillOval(px - 4, py - 4, 8, 8);
            if (labels) g.drawString(String.valueOf(r.head), px + 6, py - 4);
            for (int i = 0; i < r.moves.size(); i++) {
                int[] m = r.moves.get(i);
                int nx = x(m[1]), ny = T + (i + 1) * STEP;
                boolean dashed = m[3] == 1 && !r.countJump;
                g.setColor(m[3] == 1 ? new Color(200, 120, 0) : new Color(30, 90, 200));
                g.setStroke(dashed ? new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f) : new BasicStroke(1.5f));
                g.drawLine(px, py, nx, ny);
                g.setStroke(new BasicStroke(1f));
                g.fillOval(nx - 3, ny - 3, 6, 6);
                if (labels) { g.setColor(Color.BLACK); g.drawString(String.valueOf(m[1]), nx + 6, ny + 4); }
                px = nx; py = ny;
            }
        }
    }

    static class DiskPanel extends ModulePanel {
        JTextField reqField = field("98 183 37 122 14 124 65 67", 36), headField = field("53", 5), maxField = field("199", 6), nField = field("100", 5);
        JComboBox<String> dirBox = new JComboBox<>(new String[]{"Toward 0 (left)", "Toward max (right)"});
        JComboBox<String> algoBox = new JComboBox<>(new String[]{"FCFS", "SSTF", "SCAN", "C-SCAN", "LOOK", "C-LOOK", "Compare All"});
        JCheckBox countJump = new JCheckBox("Count C-SCAN/C-LOOK return jump", true);

        DiskPanel() {
            JPanel p = new JPanel(new GridLayout(0, 1));
            p.add(flow(new JLabel("Request queue (any length):"), reqField, new JLabel("Head:"), headField, new JLabel("Max cylinder:"), maxField));
            p.add(flow(new JLabel("Algorithm:"), algoBox, new JLabel("Direction:"), dirBox, countJump,
                button("Run", e -> run()), button("Load Sample", e -> sample()), new JLabel("N:"), nField, button("Random N", e -> random())));
            inputPanel.add(p, BorderLayout.NORTH);
            sample();
        }

        void sample() {
            reqField.setText("98 183 37 122 14 124 65 67"); headField.setText("53"); maxField.setText("199");
            dirBox.setSelectedIndex(0);
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1), mx = toInt(maxField.getText(), "Max cylinder", 1);
                int[] a = new int[n];
                for (int i = 0; i < n; i++) a[i] = RNG.nextInt(mx + 1);
                reqField.setText(joinInts(a));
                headField.setText(String.valueOf(RNG.nextInt(mx + 1)));
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void run() {
            clearOutput();
            try {
                int mx = toInt(maxField.getText(), "Max cylinder", 1);
                int head = toInt(headField.getText(), "Initial head position", 0);
                int[] req = toIntList(reqField.getText(), "Request queue", 0);
                if (head > mx) throw new InputException("Head position " + head + " is beyond the disk limit (max cylinder " + mx + ").");
                for (int v : req) if (v > mx) throw new InputException("Request " + v + " is beyond the disk limit (max cylinder " + mx + ").");
                boolean right = dirBox.getSelectedIndex() == 1;
                int sel = algoBox.getSelectedIndex();
                List<DiskResult> rs = new ArrayList<>();
                if (sel == 6) for (int i = 0; i < 6; i++) rs.add(disk(i, req, head, mx, right, countJump.isSelected()));
                else rs.add(disk(sel, req, head, mx, right, countJump.isSelected()));
                StringBuilder sb = new StringBuilder("Head starts at " + head + ", disk range 0.." + mx + ", " + req.length + " request(s), sweep direction: " + (right ? "right" : "left") + "\n\n");
                if (sel == 6) {
                    List<Object[]> cmp = new ArrayList<>();
                    DiskResult best = rs.get(0);
                    for (DiskResult r : rs) {
                        cmp.add(new Object[]{r.name, r.total(), f2((double) r.total() / req.length)});
                        if (r.total() < best.total()) best = r;
                    }
                    addTab("Comparison", scroll(tableOf(new String[]{"Algorithm", "Total Head Movement", "Avg per Request"}, cmp)));
                    sb.append("Lowest total head movement: ").append(best.name).append(" (").append(best.total()).append(")\n\n");
                }
                for (DiskResult r : rs) {
                    List<Object[]> rows = new ArrayList<>();
                    int step = 1;
                    for (int[] m : r.moves) {
                        String note = m[2] == 1 ? (m[3] == 1 ? "Return jump, then serve request" : "Serve request")
                            : (m[3] == 1 ? "Return jump to other end" + (r.countJump ? "" : " (not counted)") : "Travel to end of disk");
                        rows.add(new Object[]{step++, m[0], m[1], r.movement(m), note});
                    }
                    JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll(tableOf(new String[]{"Step", "From", "To", "Movement", "Action"}, rows)), scroll(new DiskChart(r)));
                    sp.setResizeWeight(0.45);
                    sp.setDividerLocation(430);
                    addTab(r.name, sp);
                    String order = r.order().toString();
                    if (order.length() > 600) order = order.substring(0, 600) + " ...";
                    sb.append(r.name).append(": total head movement = ").append(r.total()).append("\n  Service order: ").append(order).append("\n\n");
                }
                tabs.setSelectedIndex(0);
                log.setText(sb.toString());
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  MODULE 8: MULTIPROGRAMMING
    // =====================================================================

    static class MPResult {
        List<Object[]> timeline = new ArrayList<>();
        double avgMem, avgDegree, avgCpu;
        int totalTime, maxDegree;
        int[] admitTime, finishTime;
    }

    /**
     * Jobs wait in a job pool (all arrive at t=0). A job is admitted when its memory fits in the
     * usable memory. Admitted jobs share the CPU in round-robin slices. Theoretical CPU utilization
     * = 1 - (product of each resident job's I/O-wait fraction).
     */
    static MPResult multi(int totalMem, int osMem, int q, String[] ids, int[] mem, int[] burst, int[] ioPct) {
        int usable = totalMem - osMem, n = ids.length;
        MPResult res = new MPResult();
        res.admitTime = new int[n]; res.finishTime = new int[n];
        int[] rem = burst.clone();
        List<Integer> pending = new ArrayList<>();
        for (int i = 0; i < n; i++) pending.add(i);
        Deque<Integer> ready = new ArrayDeque<>();
        int memUsed = 0, t = 0;
        double wMem = 0, wDeg = 0, wCpu = 0;
        // admit as many pending jobs as fit (in queue order)
        for (Iterator<Integer> it = pending.iterator(); it.hasNext(); ) {
            int i = it.next();
            if (mem[i] <= usable - memUsed) { memUsed += mem[i]; ready.add(i); res.admitTime[i] = 0; it.remove(); }
        }
        while (!ready.isEmpty()) {
            int p = ready.poll();
            int run = ready.isEmpty() ? rem[p] : Math.min(q, rem[p]);
            int degree = ready.size() + 1;
            double prod = ioPct[p] / 100.0;
            for (int o : ready) prod *= ioPct[o] / 100.0;
            double cpu = 100.0 * (1 - prod);
            double memPct = 100.0 * memUsed / usable;
            res.maxDegree = Math.max(res.maxDegree, degree);
            res.timeline.add(new Object[]{t, ids[p], run, degree, memUsed + " / " + usable + " (" + f2(memPct) + " %)", pending.size(), f2(cpu) + " %"});
            wMem += run * memPct; wDeg += (double) run * degree; wCpu += run * cpu;
            t += run;
            rem[p] -= run;
            if (rem[p] == 0) {
                memUsed -= mem[p];
                res.finishTime[p] = t;
                for (Iterator<Integer> it = pending.iterator(); it.hasNext(); ) {
                    int i = it.next();
                    if (mem[i] <= usable - memUsed) { memUsed += mem[i]; ready.add(i); res.admitTime[i] = t; it.remove(); }
                }
            } else ready.add(p);
        }
        res.totalTime = t;
        res.avgMem = wMem / t; res.avgDegree = wDeg / t; res.avgCpu = wCpu / t;
        return res;
    }

    static class MultiprogrammingPanel extends ModulePanel {
        JTextField totalMem = field("1024", 6), osMem = field("128", 6), quantum = field("2", 4), nField = field("20", 4);
        DataTable procs;

        MultiprogrammingPanel() {
            procs = new DataTable("Programs (memory in KB, CPU burst in time units, I/O wait 0-99 %)",
                new String[]{"Program", "Memory Needed", "CPU Burst", "I/O Wait %"},
                () -> new Object[]{"J" + (this.procs.rows() + 1), "", "", ""});
            inputPanel.add(flow(new JLabel("Total memory:"), totalMem, new JLabel("OS reserved:"), osMem, new JLabel("Time slice:"), quantum,
                button("Simulate", e -> run()), button("Load Sample", e -> sample()), new JLabel("   N:"), nField, button("Random N", e -> random())), BorderLayout.NORTH);
            inputPanel.add(procs, BorderLayout.CENTER);
            sample();
        }

        void sample() {
            totalMem.setText("1024"); osMem.setText("128"); quantum.setText("2");
            procs.setRows(new Object[][]{{"J1", 400, 6, 50}, {"J2", 300, 4, 60}, {"J3", 250, 5, 40}, {"J4", 350, 3, 70}, {"J5", 200, 4, 50}});
        }

        void random() {
            try {
                int n = toInt(nField.getText(), "N", 1);
                totalMem.setText("4096"); osMem.setText("256");
                Object[][] d = new Object[n][];
                for (int i = 0; i < n; i++) d[i] = new Object[]{"J" + (i + 1), 50 + RNG.nextInt(900), 1 + RNG.nextInt(15), RNG.nextInt(90)};
                procs.setRows(d);
            } catch (InputException ex) { showError(ex.getMessage()); }
        }

        void run() {
            procs.stop();
            clearOutput();
            try {
                int total = toInt(totalMem.getText(), "Total memory", 1), os = toInt(osMem.getText(), "OS reserved memory", 0);
                int q = toInt(quantum.getText(), "Time slice", 1);
                if (os >= total) throw new InputException("OS reserved memory (" + os + ") must be smaller than total memory (" + total + ").");
                int n = procs.rows();
                if (n == 0) throw new InputException("Add at least one program.");
                String[] ids = new String[n];
                int[] mem = new int[n], burst = new int[n], io = new int[n];
                Set<String> seen = new HashSet<>();
                for (int r = 0; r < n; r++) {
                    String row = "Row " + (r + 1);
                    ids[r] = procs.get(r, 0).trim();
                    if (ids[r].isEmpty()) throw new InputException(row + ": program name is blank.");
                    if (!seen.add(ids[r])) throw new InputException(row + ": duplicate program name \"" + ids[r] + "\".");
                    mem[r] = toInt(procs.get(r, 1), row + " Memory", 1);
                    burst[r] = toInt(procs.get(r, 2), row + " CPU Burst", 1);
                    io[r] = toInt(procs.get(r, 3), row + " I/O Wait %", 0);
                    if (io[r] > 99) throw new InputException(row + ": I/O Wait % must be between 0 and 99.");
                    if (mem[r] > total - os) throw new InputException(row + ": " + ids[r] + " needs " + mem[r] + " KB but only " + (total - os) + " KB is usable - it can never be loaded.");
                }
                long slices = 0;
                for (int b : burst) slices += (b + q - 1L) / q;
                if (slices > 3_000_000L) throw new InputException("That would create " + slices + " time slices. Increase the time slice or reduce the CPU bursts.");
                MPResult r = multi(total, os, q, ids, mem, burst, io);
                addTab("System Timeline", scroll(tableOf(new String[]{"Start Time", "Running", "Slice", "Degree of MP", "Memory Used / Usable", "Jobs Waiting", "CPU Utilization (theory)"}, r.timeline)));
                List<Object[]> pr = new ArrayList<>();
                for (int i = 0; i < n; i++) pr.add(new Object[]{ids[i], mem[i], burst[i], io[i] + " %", r.admitTime[i], r.finishTime[i], r.finishTime[i]});
                tabs.addTab("Program Summary", scroll(tableOf(new String[]{"Program", "Memory", "CPU Burst", "I/O Wait", "Loaded at", "Finished at", "Turnaround"}, pr)));
                log.setText("Usable memory = total - OS = " + (total - os) + " KB.  Jobs are loaded when they fit and share the CPU round-robin.\n"
                    + "Theoretical CPU utilization = 1 - product of (I/O wait fraction) of all resident jobs.\n\n"
                    + "Total time: " + r.totalTime + "\nMax degree of multiprogramming: " + r.maxDegree
                    + "\nAverage degree of multiprogramming: " + f2(r.avgDegree)
                    + "\nAverage memory utilization: " + f2(r.avgMem) + " %"
                    + "\nAverage theoretical CPU utilization: " + f2(r.avgCpu) + " %\n");
            } catch (InputException ex) { showError(ex.getMessage()); }
        }
    }

    // =====================================================================
    //  HELP / DOCUMENTATION TAB
    // =====================================================================

    static JComponent helpPanel() {
        JTextArea a = new JTextArea(
            "OPERATING SYSTEM SIMULATOR - USER GUIDE\n"
          + "=======================================\n\n"
          + "General\n"
          + "  * Every module has an input area (top) and results (tables, charts and a text log below).\n"
          + "  * Tables grow with 'Add Row'; there is NO fixed limit on items. 'Random N' fills a module with N random\n"
          + "    items - use it for large-dataset testing. 'Load Sample' restores a small textbook example.\n"
          + "  * Lists (reference strings, addresses, requests) are separated by spaces, commas or semicolons.\n"
          + "  * Blank cells, non-numbers, negative values and inconsistent data produce an error message, never a crash.\n\n"
          + "1. CPU Scheduling   Input: process ID, arrival, burst, priority (lower number = higher priority).\n"
          + "   FCFS, SJF, SRTF (preemptive SJF), Priority non-preemptive / preemptive, Round Robin (time quantum).\n"
          + "   Output: Gantt chart, completion/turnaround/waiting/response times, averages, CPU utilization, 'Compare All'.\n"
          + "   Turnaround = Completion - Arrival.  Waiting = Turnaround - Burst.\n\n"
          + "2. Banker's Algorithm   Input: number of processes and resource types, then Allocation, Max and Available.\n"
          + "   Need = Max - Allocation.  Safety algorithm repeatedly finishes any process with Need <= Work and releases\n"
          + "   its Allocation. Output: Need matrix, step table, safe sequence or the processes stuck in an unsafe state.\n"
          + "   'Check Request' runs the resource-request algorithm (grant only if the resulting state is safe).\n\n"
          + "3. Paging   Input: page size, frames, process size, page table (Page -> Frame, -1 = not in memory), addresses.\n"
          + "   Page = address / page size, Offset = address mod page size, Physical = Frame x page size + offset.\n"
          + "   Reports page faults and addresses beyond the process size.\n\n"
          + "4. Page Replacement   Input: reference string, number of frames. FIFO, LRU, Optimal, 'Compare All'.\n"
          + "   Output: frame contents after each reference, HIT/FAULT, replaced page, fault count and hit ratio.\n\n"
          + "5. Segmentation   Input: segment table (segment #, base, limit) and logical addresses (segment, offset).\n"
          + "   Physical = Base + Offset if Offset < Limit; otherwise a segmentation fault. Undefined segments and\n"
          + "   overlapping segments are detected.\n\n"
          + "6. Fragmentation   Input: memory block sizes and process sizes. First, Best, Worst and Next Fit.\n"
          + "   Internal fragmentation = block size - process size. External fragmentation = free blocks too small for\n"
          + "   a waiting process.\n\n"
          + "7. Disk Scheduling   Input: request queue, head position, max cylinder, direction.\n"
          + "   FCFS, SSTF, SCAN (goes to the disk end), C-SCAN, LOOK (reverses at the last request), C-LOOK.\n"
          + "   Output: service order, per-step movement, total head movement and a head-path chart.\n"
          + "   The checkbox decides whether the C-SCAN/C-LOOK return jump counts as head movement.\n\n"
          + "8. Multiprogramming   Input: total memory, OS memory, programs (memory, CPU burst, I/O wait %).\n"
          + "   Programs are loaded while memory allows and share the CPU round-robin. Shows degree of multiprogramming,\n"
          + "   memory utilization and theoretical CPU utilization = 1 - (I/O wait)^n.\n\n"
          + "Verification\n"
          + "  Run   java OSSimulator --test   to check the algorithms against known textbook results.\n");
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        a.setMargin(new Insets(12, 14, 12, 14));
        a.setCaretPosition(0);
        return scroll(a);
    }

    // =====================================================================
    //  SELF TEST (headless): compares results with known/manual answers
    // =====================================================================

    static class SelfTest {
        static int pass = 0, fail = 0;

        static void check(String name, Object expected, Object actual) {
            boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
            if (ok) pass++; else fail++;
            System.out.println((ok ? "PASS  " : "FAIL  ") + name + (ok ? "" : "   expected=" + expected + " actual=" + actual));
        }

        static List<Proc> cpuSet() {
            int[][] d = {{0, 5, 2}, {1, 3, 1}, {2, 8, 4}, {3, 6, 3}};
            List<Proc> l = new ArrayList<>();
            for (int i = 0; i < d.length; i++) { Proc p = new Proc("P" + (i + 1), d[i][0], d[i][1], d[i][2]); p.order = i; l.add(p); }
            return l;
        }

        static String cts(SchedResult r) { StringBuilder sb = new StringBuilder(); for (Proc p : r.procs) sb.append(p.ct).append(' '); return sb.toString().trim(); }

        static long disk(int a, boolean right, boolean jump) {
            return OSSimulator.disk(a, new int[]{98, 183, 37, 122, 14, 124, 65, 67}, 53, 199, right, jump).total();
        }

        static boolean run() {
            System.out.println("--- CPU Scheduling (P1 0/5, P2 1/3, P3 2/8, P4 3/6) ---");
            List<Proc> l = cpuSet();
            check("FCFS completion", "5 8 16 22", cts(schedule(0, l, 1)));
            check("FCFS avg waiting", "5.75", f2(schedule(0, l, 1).avgWT()));
            check("SJF avg waiting", "5.25", f2(schedule(1, l, 1).avgWT()));
            check("SRTF completion", "8 4 22 14", cts(schedule(2, l, 1)));
            check("SRTF avg waiting", "5.00", f2(schedule(2, l, 1).avgWT()));
            check("Priority NP avg waiting", "5.25", f2(schedule(3, l, 1).avgWT()));
            check("Priority P completion", "8 4 22 14", cts(schedule(4, l, 1)));
            check("Round Robin Q=2 completion", "14 11 22 20", cts(schedule(5, l, 2)));
            List<Proc> idle = new ArrayList<>();
            idle.add(new Proc("A", 5, 2, 1));
            check("FCFS idle gap Gantt", "[IDLE 0-5] [A 5-7] ", ganttText(schedule(0, idle, 1).gantt));

            System.out.println("--- Banker's Algorithm (classic 5x3 example) ---");
            int[][] a = {{0, 1, 0}, {2, 0, 0}, {3, 0, 2}, {2, 1, 1}, {0, 0, 2}};
            int[][] mx = {{7, 5, 3}, {3, 2, 2}, {9, 0, 2}, {2, 2, 2}, {4, 3, 3}};
            SafetyResult s = safety(a, mx, new int[]{3, 3, 2});
            check("Safe state", true, s.safe);
            check("Safe sequence", "<P1, P3, P4, P0, P2>", seqText(s));
            check("Need of P0", "[7, 4, 3]", str(s.need[0]));
            check("Unsafe when Available = 0", false, safety(a, mx, new int[]{0, 0, 0}).safe);
            check("Request P1 [1,0,2] granted", "GRANTED", request(a, mx, new int[]{3, 3, 2}, 1, new int[]{1, 0, 2}).status);
            check("Request above Need rejected", "ERROR", request(a, mx, new int[]{3, 3, 2}, 0, new int[]{9, 0, 0}).status);
            check("Request above Available waits", "WAIT", request(a, mx, new int[]{3, 3, 2}, 0, new int[]{0, 4, 0}).status);

            System.out.println("--- Paging (page size 1024, process 3500 B, table [5,2,7,-1]) ---");
            int[] pt = {5, 2, 7, -1};
            check("Addr 3000 physical", 8120L, pageTranslate(1024, 3500, pt, 3000)[4]);
            check("Addr 3000 page/offset", "2/952", pageTranslate(1024, 3500, pt, 3000)[1] + "/" + pageTranslate(1024, 3500, pt, 3000)[2]);
            check("Addr 3300 page fault", 1L, pageTranslate(1024, 3500, pt, 3300)[0]);
            check("Addr 4000 invalid", 2L, pageTranslate(1024, 3500, pt, 4000)[0]);

            System.out.println("--- Page Replacement ---");
            int[] ref = {7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2, 1, 2, 0, 1, 7, 0, 1};
            check("FIFO faults (3 frames)", 15, replace(0, ref, 3).faults);
            check("LRU faults (3 frames)", 12, replace(1, ref, 3).faults);
            check("Optimal faults (3 frames)", 9, replace(2, ref, 3).faults);
            int[] belady = {1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5};
            check("FIFO Belady 3 frames", 9, replace(0, belady, 3).faults);
            check("FIFO Belady 4 frames", 10, replace(0, belady, 4).faults);

            System.out.println("--- Segmentation ---");
            Map<Integer, int[]> st = new HashMap<>();
            st.put(0, new int[]{1400, 1000}); st.put(1, new int[]{6300, 400}); st.put(2, new int[]{4300, 400});
            st.put(3, new int[]{3200, 1100}); st.put(4, new int[]{4700, 1000});
            check("Seg 2 offset 53", 4353L, segTranslate(st, 2, 53)[1]);
            check("Seg 3 offset 852", 4052L, segTranslate(st, 3, 852)[1]);
            check("Seg 0 offset 1222 faults", 2L, segTranslate(st, 0, 1222)[0]);
            check("Undefined segment 5", 1L, segTranslate(st, 5, 1)[0]);

            System.out.println("--- Fragmentation (blocks 100 500 200 300 600; procs 212 417 112 426) ---");
            int[] blocks = {100, 500, 200, 300, 600}, procs = {212, 417, 112, 426};
            FragResult ff = allocate(0, blocks, procs), bf = allocate(1, blocks, procs), wf = allocate(2, blocks, procs);
            check("First Fit blocks", "[1, 4, 2, -1]", Arrays.toString(ff.blockOf));
            check("First Fit internal", 559L, ff.internal);
            check("First Fit unallocated", 1, ff.unallocated);
            check("Best Fit blocks", "[3, 1, 2, 4]", Arrays.toString(bf.blockOf));
            check("Best Fit internal", 433L, bf.internal);
            check("Worst Fit blocks", "[4, 1, 3, -1]", Arrays.toString(wf.blockOf));

            System.out.println("--- Disk Scheduling (53; 98 183 37 122 14 124 65 67; cylinders 0-199) ---");
            check("FCFS", 640L, disk(0, false, true));
            check("SSTF", 236L, disk(1, false, true));
            check("SCAN toward 0", 236L, disk(2, false, true));
            check("SCAN toward max", 331L, disk(2, true, true));
            check("C-SCAN toward max", 382L, disk(3, true, true));
            check("LOOK toward 0", 208L, disk(4, false, true));
            check("LOOK toward max", 299L, disk(4, true, true));
            check("C-LOOK toward max", 322L, disk(5, true, true));
            check("SSTF service order", "[65, 67, 37, 14, 98, 122, 124, 183]", OSSimulator.disk(1, new int[]{98, 183, 37, 122, 14, 124, 65, 67}, 53, 199, false, true).order());

            System.out.println("--- Multiprogramming (mem 100, OS 20; A 50/4, B 40/3, C 30/2; I/O 50%) ---");
            MPResult m = multi(100, 20, 2, new String[]{"A", "B", "C"}, new int[]{50, 40, 30}, new int[]{4, 3, 2}, new int[]{50, 50, 50});
            check("Total time", 9, m.totalTime);
            check("B loaded when A finishes", 6, m.admitTime[1]);
            check("Max degree", 2, m.maxDegree);

            System.out.println("--- Large dataset stability ---");
            List<Proc> big = new ArrayList<>();
            for (int i = 0; i < 5000; i++) { Proc p = new Proc("P" + i, RNG.nextInt(2000), 1 + RNG.nextInt(20), 1 + RNG.nextInt(5)); p.order = i; big.add(p); }
            boolean okAll = true;
            for (int i = 0; i < CPU_NAMES.length; i++) {
                SchedResult r = schedule(i, big, 4);
                for (Proc p : r.procs) if (p.ct < p.at + p.bt || p.wt < 0) okAll = false;
            }
            check("5000 processes, all 6 CPU algorithms consistent", true, okAll);
            int[] bigRef = new int[20000];
            for (int i = 0; i < bigRef.length; i++) bigRef[i] = RNG.nextInt(100);
            check("Optimal <= LRU and FIFO faults (20000 refs)", true,
                replace(2, bigRef, 20).faults <= replace(1, bigRef, 20).faults && replace(2, bigRef, 20).faults <= replace(0, bigRef, 20).faults);
            int[] bigReq = new int[5000];
            for (int i = 0; i < bigReq.length; i++) bigReq[i] = RNG.nextInt(5000);
            check("5000 disk requests, SSTF <= FCFS", true, OSSimulator.disk(1, bigReq, 2500, 4999, true, true).total() <= OSSimulator.disk(0, bigReq, 2500, 4999, true, true).total());

            System.out.println("\nResult: " + pass + " passed, " + fail + " failed.");
            return fail == 0;
        }
    }
}

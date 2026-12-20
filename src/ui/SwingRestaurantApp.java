package ui;

import entities.Dish;
import entities.EquipmentType;
import entities.Menu;
import restaurant.Coordinator;
import restaurant.RestaurantParameters;
import statistics.ConsoleLog;
import statistics.StatisticsCollectorImpl;
import statistics.StatisticsReport;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

public class SwingRestaurantApp extends JFrame {
    private final JSpinner waiters = number(3, 1, 50);
    private final JSpinner cooks = number(2, 1, 50);
    private final JSpinner queue = number(10, 1, 1000);
    private final JSpinner seconds = number(30, 1, 3600);
    private final Map<EquipmentType, JSpinner> equipment = new HashMap<>();
    private final JTextArea log = new JTextArea();
    private final JTextArea report = new JTextArea();
    private final JLabel status = new JLabel("Ресторан не запущен");
    private final JButton start = new JButton("Начать");
    private final JButton stop = new JButton("Закрыть досрочно");
    private final JButton show = new JButton("Текущая статистика");
    private final JButton menu = new JButton("Посмотреть меню");

    private Coordinator coordinator;
    private RestaurantParameters params;
    private StatisticsCollectorImpl stats;
    private Thread runThread;
    private long startedAt;
    private volatile long finishedAt;
    private boolean halfReport;
    private javax.swing.Timer refresh;

    public SwingRestaurantApp() {
        super("Моделирование работы ресторана");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 650);
        setLocationRelativeTo(null);
        buildWindow();
        setControls(false);
        stop.setEnabled(false);
        show.setEnabled(false);
        refresh = new javax.swing.Timer(1000, e -> updateStatus());
        refresh.start();
    }

    private static JSpinner number(int value, int min, int max) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    }

    private void buildWindow() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JPanel settings = new JPanel(new GridLayout(0, 4, 8, 6));
        settings.setBorder(BorderFactory.createTitledBorder("Параметры ресторана"));
        addField(settings, "Официанты", waiters);
        addField(settings, "Повара", cooks);
        addField(settings, "Размер очереди", queue);
        addField(settings, "Время работы, сек.", seconds);
        for (EquipmentType type : EquipmentType.values()) {
            JSpinner field = number(defaultCount(type), 1, 100);
            equipment.put(type, field);
            addField(settings, type.getTitle(), field);
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(start);
        buttons.add(stop);
        buttons.add(show);
        buttons.add(menu);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(settings, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        top.add(status, BorderLayout.NORTH);
        root.add(top, BorderLayout.NORTH);

        log.setEditable(false);
        report.setEditable(false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Работа ресторана", new JScrollPane(log));
        tabs.addTab("Статистика", new JScrollPane(report));
        root.add(tabs, BorderLayout.CENTER);

        start.addActionListener(e -> startRestaurant());
        stop.addActionListener(e -> stopRestaurant());
        show.addActionListener(e -> showReport());
        menu.addActionListener(e -> showMenu());
    }

    private int defaultCount(EquipmentType type) {
        switch (type) {
            case STOVE: return 2;
            case FRYER: return 1;
            case MIXER: return 2;
            case CUTTING_BOARD: return 3;
            case POT: return 2;
            default: return 1;
        }
    }

    private void addField(JPanel panel, String name, JComponent field) {
        panel.add(new JLabel(name));
        panel.add(field);
    }

    private void setControls(boolean running) {
        waiters.setEnabled(!running);
        cooks.setEnabled(!running);
        queue.setEnabled(!running);
        seconds.setEnabled(!running);
        for (JSpinner field : equipment.values()) field.setEnabled(!running);
        start.setEnabled(!running);
        stop.setEnabled(running);
        show.setEnabled(running || stats != null);
    }

    private void startRestaurant() {
        HashMap<EquipmentType, Integer> counts = new HashMap<>();
        for (EquipmentType type : EquipmentType.values()) {
            counts.put(type, (Integer) equipment.get(type).getValue());
        }
        params = new RestaurantParameters((Integer) waiters.getValue(),
                (Integer) cooks.getValue(), (Integer) queue.getValue(), counts);
        stats = new StatisticsCollectorImpl();
        log.setText("");
        report.setText("");
        halfReport = false;
        startedAt = System.currentTimeMillis();
        finishedAt = 0;
        coordinator = new Coordinator(params, new ConsoleLog(false), stats,
                new SwingRestaurantObserver(log));
        int duration = (Integer) seconds.getValue();
        setControls(true);
        status.setText("Ресторан работает");

        runThread = new Thread(() -> {
            coordinator.runSimulation(duration * 1000L, 80, 180);
            finishedAt = System.currentTimeMillis();
            long total = finishedAt - startedAt;
            SwingUtilities.invokeLater(() -> {
                appendReport(total, "Итоговый отчёт");
                status.setText("Ресторан закрыт");
                setControls(false);
            });
        });
        runThread.start();
    }

    private void stopRestaurant() {
        if (runThread != null && runThread.isAlive()) {
            runThread.interrupt();
            status.setText("Закрытие ресторана: выполняются принятые заказы");
            stop.setEnabled(false);
        }
    }

    private void updateStatus() {
        if (coordinator == null || runThread == null || !runThread.isAlive()) return;
        long passed = System.currentTimeMillis() - startedAt;
        long total = (Integer) seconds.getValue() * 1000L;
        StringBuilder state = new StringBuilder();
        state.append("В очереди: ").append(coordinator.getQueueSize())
                .append(" | Прошло: ").append(passed / 1000).append(" сек. | ");
        java.util.List<String> cooksNow = coordinator.getCookActivities();
        for (int i = 0; i < cooksNow.size(); i++) {
            state.append("Повар-").append(i + 1).append(": ")
                    .append(cooksNow.get(i)).append(" | ");
        }
        status.setText(state.toString());
        if (!halfReport && passed >= total / 2) {
            halfReport = true;
            appendReport(passed, "Промежуточный отчёт");
        }
    }

    private void showReport() {
        if (stats != null) {
            appendReport(getReportTime(), "Текущая статистика");
        }
    }

    private long getReportTime() {
        long end = finishedAt;
        if (end == 0) {
            end = System.currentTimeMillis();
        }
        return Math.max(0, end - startedAt);
    }

    private void appendReport(long time, String title) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(bytes);
        StatisticsReport.print(stats, params, time, stream);
        stream.flush();
        report.append("\n--- " + title + " ---\n");
        report.append(bytes.toString());
    }

    private void showMenu() {
        StringBuilder text = new StringBuilder();
        Menu menu = new Menu();
        for (Dish dish : menu.getDishes()) {
            text.append(dish.getName()).append(" — ")
                    .append(dish.getCookingTimeMs() / 1000.0).append(" сек.\n")
                    .append("Оборудование: ");
            for (EquipmentType type : dish.getRequiredEquipment()) {
                text.append(type.getTitle()).append(", ");
            }
            text.append("\n\n");
        }
        JTextArea area = new JTextArea(text.toString(), 18, 45);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Меню ресторана", JOptionPane.INFORMATION_MESSAGE);
    }
}

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TimerAppGUI extends JFrame {
    private JTextArea logArea;
    private JTextField delayField, exactField, periodicField;
    private final List<Timer> activeTimers = new ArrayList<>();

    public TimerAppGUI() {
        setTitle("Программа с таймерами");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(800, 210)); // ~35% от высоты

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));

        JButton delayButton = new JButton("Таймер задержки (секунды)");
        JButton exactButton = new JButton("Таймер по минутам");
        JButton periodicButton = new JButton("Периодический таймер");

        delayButton.setFont(new Font("Arial", Font.BOLD, 14));
        exactButton.setFont(new Font("Arial", Font.BOLD, 14));
        periodicButton.setFont(new Font("Arial", Font.BOLD, 14));

        buttonPanel.add(delayButton);
        buttonPanel.add(exactButton);
        buttonPanel.add(periodicButton);

        JPanel inputPanel = new JPanel(new GridLayout(3, 1, 10, 10));

        delayField = new JTextField("3");
        exactField = new JTextField("2");
        periodicField = new JTextField("5");

        inputPanel.add(labeledField("Задержка (сек):", delayField));
        inputPanel.add(labeledField("Минуты:", exactField));
        inputPanel.add(labeledField("Период (сек):", periodicField));

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(800, 390)); // ~65%

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        JButton stopButton = new JButton("СТОП (остановить все таймеры)");
        stopButton.setFont(new Font("Arial", Font.BOLD, 14));
        stopButton.setBackground(Color.RED);
        stopButton.setForeground(Color.WHITE);
        stopButton.setFocusPainted(false);

        bottomPanel.add(stopButton, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);

        delayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int seconds = Integer.parseInt(delayField.getText());
                    Timer delayTimer = new Timer();
                    activeTimers.add(delayTimer);
                    delayTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            log("[DelayTimer] Сообщение через " + seconds + " секунд");
                        }
                    }, seconds * 1000L);
                    log("Запущен таймер задержки на " + seconds + " секунд");
                } catch (Exception ex) {
                    log("Ошибка: введите число секунд!");
                }
            }
        });

        exactButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int minutes = Integer.parseInt(exactField.getText());
                    Timer exactTimer = new Timer();
                    activeTimers.add(exactTimer);
                    exactTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            log("[ExactTimer] Сообщение через " + minutes + " минут");
                        }
                    }, minutes * 60 * 1000L);
                    log("Запущен таймер: сообщение через " + minutes + " минут");
                } catch (Exception ex) {
                    log("Ошибка: введите число минут!");
                }
            }
        });

        periodicButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int seconds = Integer.parseInt(periodicField.getText());
                    Timer periodicTimer = new Timer();
                    activeTimers.add(periodicTimer);
                    periodicTimer.scheduleAtFixedRate(new TimerTask() {
                        @Override
                        public void run() {
                            Toolkit.getDefaultToolkit().beep();
                            log("[PeriodicTimer] Сработал (каждые " + seconds + " секунд)");
                        }
                    }, 0, seconds * 1000L);
                    log("Запущен периодический таймер с интервалом " + seconds + " секунд");
                } catch (Exception ex) {
                    log("Ошибка: введите число секунд!");
                }
            }
        });

        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                for (Timer t : activeTimers) {
                    t.cancel();
                }
                activeTimers.clear();
                log("=== Все таймеры остановлены ===");
            }
        });
    }

    private JPanel labeledField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel jLabel = new JLabel(label);
        jLabel.setPreferredSize(new Dimension(120, 30));
        panel.add(jLabel, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TimerAppGUI app = new TimerAppGUI();
            app.setVisible(true);
        });
    }
}

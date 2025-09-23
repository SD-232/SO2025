import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Простой GUI с тремя таймерами:
 *  1) fixed-delay  — реагирует через интервалы (schedule)
 *  2) fixed-rate   — с фиксированной частотой (scheduleAtFixedRate)
 *  3) at-time      — срабатывает в конкретный момент времени (через 15 секунд от запуска)
 *
 * Всё максимально просто и наглядно для отчёта.
 */
public class Timers extends JFrame {

    // Метки для отображения состояния
    private final JLabel lblFixedDelay = new JLabel("Fixed-Delay: 0");
    private final JLabel lblFixedRate = new JLabel("Fixed-Rate:  0");
    private final JLabel lblAtTime = new JLabel("At-Time:     (ожидание)");

    // Кнопки управления
    private final JButton btnStart = new JButton("Start All");
    private final JButton btnStop = new JButton("Stop All");

    // Счётчики
    private int cntDelay = 0;
    private int cntRate = 0;

    // Таймеры (java.util.Timer)
    private Timer timerFixedDelay;
    private Timer timerFixedRate;
    private Timer timerAtTime;

    public Timers() {
        super("Timers Demo (java.util.Timer)");

        // Простой вертикальный layout
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 10, 8, 10);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        add(lblFixedDelay, c);

        c.gridy++;
        add(lblFixedRate, c);

        c.gridy++;
        add(lblAtTime, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.add(btnStart);
        buttons.add(btnStop);

        c.gridy++;
        add(buttons, c);

        // Кнопки
        btnStart.addActionListener(e -> startAll());
        btnStop.addActionListener(e -> stopAll());

        // Корректное закрытие окна
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);
    }

    /**
     * Запуск всех трёх таймеров.
     */
    private void startAll() {
        // На всякий случай остановим старые, если уже запускали
        stopAll();

        // Сброс счётчиков и меток
        cntDelay = 0;
        cntRate = 0;
        lblFixedDelay.setText("Fixed-Delay: 0");
        lblFixedRate.setText("Fixed-Rate:  0");
        lblAtTime.setText("At-Time:     (ожидание)");

        // 1) Планирование с фиксированной задержкой (fixed-delay)
        timerFixedDelay = new Timer();
        timerFixedDelay.schedule(new TimerTask() {
            @Override
            public void run() {
                cntDelay++;
                // Обновляем GUI на EDT
                SwingUtilities.invokeLater(() ->
                        lblFixedDelay.setText("Fixed-Delay: " + cntDelay));
            }
        }, /*initial delay*/ 1000, /*period*/ 1000);

        // 2) Планирование с фиксированной частотой (fixed-rate)
        timerFixedRate = new Timer();
        timerFixedRate.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                cntRate++;
                SwingUtilities.invokeLater(() ->
                        lblFixedRate.setText("Fixed-Rate:  " + cntRate));
            }
        }, /*initial delay*/ 1000, /*period*/ 1000);

        // 3) Сработка в конкретный момент времени (через 15 секунд от запуска)
        //    Для наглядности берём "через 15 секунд", но это именно конкретное Date/время.
        Date trigger = new Date(System.currentTimeMillis() + 15_000);
        timerAtTime = new Timer();
        timerAtTime.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() ->
                        lblAtTime.setText("At-Time:     СРАБОТАЛО в " + new Date()));
            }
        }, trigger);

        // Блокируем кнопку Start, пока всё работает (чтобы не запустить повторно)
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
    }

    /**
     * Остановка всех таймеров.
     */
    private void stopAll() {
        if (timerFixedDelay != null) {
            timerFixedDelay.cancel();
            timerFixedDelay = null;
        }
        if (timerFixedRate != null) {
            timerFixedRate.cancel();
            timerFixedRate = null;
        }
        if (timerAtTime != null) {
            timerAtTime.cancel();
            timerAtTime = null;
        }
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
    }

    public static void main(String[] args) {
        // Запуск GUI на Event Dispatch Thread (правильно для Swing)
        SwingUtilities.invokeLater(() -> {
            Timers app = new Timers();
            app.setVisible(true);
        });
    }
}
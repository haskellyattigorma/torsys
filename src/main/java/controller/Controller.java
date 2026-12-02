package controller;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import model.Direction;
import model.Model;

public class Controller {
    private final Model model;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Object lock = new Object();
    private ScheduledFuture<?> gravityTask;
    private long intervalMS = 500;
    private boolean isPaused = false;



    public Controller(Model model) {
        this.model = model;
    }

    /**
     * ВАЖНО: Вызывать данную функцию в конце инициализации тетриса (последней), чтобы не было UB.
     * Данная функция запускает таймер, по которому будут происходить gravityTick
     */
    public void start() {
        isPaused = false;
        scheduleGravity();
    }

    /**
     * Пауза таймера при паузе в игре.
     */
    public void togglePause() {
        synchronized (lock) {
            if (model.isGameOver()) return;

            if (isPaused) {
                isPaused = false;
                scheduleGravity();
            } else {
                isPaused = true;
                cancelGravityTask();
            }
        }
    }

    /**
     * Обработка инпута юзера
     * @param direction направление движения полимино
     */
    public void handleInput(Direction direction) {
        synchronized (lock) {
            if (isPaused || model.isGameOver()) return;

            model.userTick(direction);
            model.checkLayer();
            updateSpeedIfNeeded();
        }
    }

    /**
     * Полное уничтожение таймера как потока.
     */
    public void close() {
        cancelGravityTask();
        scheduler.shutdown();
    }

    /**
     * Функция меняет частоту срабатывания таймера.
     * т.е закрывает старую задачу (если она была) и ставит новую
     */
    private void scheduleGravity() {
        cancelGravityTask();
        gravityTask = scheduler.scheduleAtFixedRate(() -> {
            synchronized (lock) {
                if (!model.isGameOver()) {
                    model.gravityTick();
                    model.checkLayer();
                    updateSpeedIfNeeded();
                } else {
                    close();
                }
            }
        }, intervalMS, intervalMS, TimeUnit.MILLISECONDS);
    }

    /**
     * Выключает текущую задачу таймера (скорее всего - чтобы поставить новую).
     */
    private void cancelGravityTask() {
        if (gravityTask != null && !gravityTask.isCancelled()) {
            gravityTask.cancel(false);
        }
    }

    /**
     * Проверяет нужно ли ускорить таймер: на 50 мс за каждые 1000 очков (но не быстрее 100 мс)
     * Если нужно - ускоряет.
     */
    private void updateSpeedIfNeeded() {
        long targetInterval = Math.max(100, 500 - (model.getScore() / 1000) * 50L);
        if (targetInterval != intervalMS) {
            intervalMS = targetInterval;
            if (!isPaused && !model.isGameOver()) {
                scheduleGravity();
            }
        }
    }
}

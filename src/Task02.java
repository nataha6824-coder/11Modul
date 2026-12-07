import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.RejectedExecutionException;

public class Task02 {

    public static void main(String[] args) throws InterruptedException {

        // Создаём пул для выполнения задач.
        // Максимальное количество рабочих потоков — 3.
        // Размер очереди также ограничен тремя задачами.
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                3, 3, 1, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(3),

                // Если очередь заполнена, не отклоняем задачу,
                // а ждём, пока в очереди освободится место.
                (task, pool) -> {
                    try {
                        pool.getQueue().put(task);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RejectedExecutionException(e);
                    }
                }
        );

        // Счётчик количества выполненных задач.
        // AtomicInteger нужен для безопасного изменения из разных потоков.
        AtomicInteger count = new AtomicInteger(0);

        // Счётчик количества задач, которые сейчас выполняются.
        AtomicInteger inProgress = new AtomicInteger(0);

        // Отправляем на выполнение 30 задач.
        for (int i = 0; i < 30; i++) {

            // Сохраняем номер задачи для использования внутри потока.
            final int number = i;

            // Небольшая задержка между созданием задач.
            Thread.sleep(10);

            System.out.println("creating #" + number);

            // Отправляем задачу в пул потоков.
            executor.submit(() -> {

                // Увеличиваем количество выполняющихся задач.
                int working = inProgress.incrementAndGet();

                System.out.println(
                        "start #" + number + ", in progress: " + working
                );

                try {
                    // Имитация долгой и ресурсоёмкой работы.
                    // Каждая задача выполняется от 1 до 3 секунд.
                    Thread.sleep(
                            Math.round(1000 + Math.random() * 2000)
                    );

                } catch (InterruptedException e) {
                    // Восстанавливаем статус прерывания потока.
                    Thread.currentThread().interrupt();

                } finally {

                    // Уменьшаем количество выполняющихся задач.
                    working = inProgress.decrementAndGet();

                    // Увеличиваем количество завершённых задач.
                    int done = count.incrementAndGet();

                    // Выводим информацию о завершении задачи.
                    System.out.println(
                            "end #" + number
                                    + ", in progress: " + working
                                    + ", done tasks: " + done
                    );
                }

                return null;
            });
        }

        // Запрещаем отправку новых задач в пул.
        // Уже отправленные задачи продолжат выполняться.
        executor.shutdown();

        // Ждём завершения всех 30 задач.
        executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

        // Выводим итоговое количество выполненных задач.
        System.out.println("All tasks completed: " + count.get());
    }
}
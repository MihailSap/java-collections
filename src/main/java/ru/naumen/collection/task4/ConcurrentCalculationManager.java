package ru.naumen.collection.task4;

import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 *
 * <b>Класс управления расчётами</b>
 *
 * <ol>
 *     <li>
 *         Для решения этой задачи я использовал ArrayBlockingQueue.
 *         В ArrayBlockingQueue, как и в обычной очереди, элементы вставляются в конец и извлекаются
 *         из начала коллекции, то есть работает принцип FIFO (первым пришёл — первым ушёл)
 *         Особенность этой очереди в том, что она является потокобезопасной.
 *         Когда эта коллекция пуста, она блокирует потоки. Это важно для корректной работы метода getResult()
 *         ArrayBlockingQueue имеет фиксированный размер. Это подходит, чтобы не тратить лишнюю память, так как задач всего 3
 *         Если бы количество задач было неизвестно, тогда стоило бы использовать коллекцию LinkedBlockingQueue.
 *      </li>
 *      <li>
 *          <p><b>Сложность алгоритма по времени:</b> O(T), где T - время ожидания до появления элемента в очереди
 *      </li>
 *      <li>
 *          Операция добавления (add) имеет сложность О(1), так как элемент добавляется в конец очереди.
 *          Для безопасного удаления элемента из очереди используется метод take().
 *          Если очередь не пустая, то этот метод имеет временную сложность О(1), так как извлекается первый элемент
 *          Если очередь пустая, то временная сложность составляет O(T), где T - время ожидания до появления элемента в очереди
 *      </li>
 * </ol>
 */
public class ConcurrentCalculationManager<T> {

    private static final int TASKS_COUNT = 3;
    private final BlockingQueue<FutureTask<T>> queue = new ArrayBlockingQueue<>(TASKS_COUNT);

    /**
     * Добавить задачу на параллельное вычисление
     */
    public void addTask(Supplier<T> task) {
        var futureTask = new FutureTask<>(task::get);
        queue.add(futureTask);
        var newThread = new Thread(futureTask);
        newThread.start();
    }

    /**
     * Получить результат вычисления.
     * Возвращает результаты в том порядке, в котором добавлялись задачи.
     */
    public T getResult() {
        FutureTask<T> futureTask;
        try {
            futureTask = queue.take();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        try {
            return futureTask.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
package ru.naumen.collection.task2;

import java.util.*;

/**
 * Дано:
 * <pre>
 * public class User {
 *     private String username;
 *     private String email;
 *     private byte[] passwordHash;
 *     …
 * }
 * </pre>
 * Нужно реализовать метод
 * <pre>
 * public static List<User> findDuplicates(Collection<User> collA, Collection<User> collB);
 * </pre>
 * <p>который возвращает дубликаты пользователей, которые есть в обеих коллекциях.</p>
 * <p>Одинаковыми считаем пользователей, у которых совпадают все 3 поля: username,
 * email, passwordHash. Дубликаты внутри коллекций collA, collB можно не учитывать.</p>
 * <p>Метод должен быть оптимален по производительности.</p>
 * <p>Пользоваться можно только стандартными классами Java SE.
 * Коллекции collA, collB изменять запрещено.</p>
 *
 * См. {@link User}
 *
 * @author vpyzhyanov
 * @since 19.10.2023
 */
public class Task2
{

    /**
     * <b>Возвращает дубликаты пользователей, которые есть в обеих коллекциях</b>
     * <ol>
     *     <li>
     *         Для решения этой задачи я выбрал HashSet. Эта структура данных позволяет хранить уникальные элементы,
     *         а также эффективно проверять принадлежность элемента к данной коллекции
     *     </li>
     *     <li>
     *          <p><b>Сложность алгоритма по времени:</b> O(n + m), где n - количество элементов в коллекции с меньшим размером,
     *          а m - количество элементов в коллекции с большим размером
     *          <p><b>Сложность алгоритма по памяти:</b> O(n + k), где n - количество элементов в collA,
     *          а k - количество дубликатов пользователей
     *     </li>
     *     <li>
     *          <p>Операции добавления и принадлежности выполняются за О(1), если хэш-функция реализована корректно.
     *          В классе User я переопределил hashCode(). Теперь хэш-функция вычисляется относительно всех трёх полей класса.
     *          Это обеспечивает минимальное возникновение коллизий.
     *          <ul>
     *              <li>
     *                  Сначала я добавляю всех User из коллекции с меньшим размером в uniqueUsersFromA. Добавление всех элементов коллекции в HashSet
     *                  имеет сложность О(n), где n - количество элементов в коллекции с меньшим размером
     *                  <p>Затем я делаю перебор всех элементов из коллекции с большим размером и проверяю, содержатся ли они в моём HashSet.
     *                  Проверка принадлежности (contains) одного элемента имеет сложность O(1).
     *                  Проверка принадлежности всех элементов из коллекции с большим размером, которая необходима для решения данной задачи,
     *                  имеет сложность O(m), где m - количество элементов в коллекции с большим размером
     *                  В итоге, временная сложность получается O(n + m)
     *              </li>
     *              <li>
     *                  По памяти у меня задействуется:
     *                  O(n) для хранения всех элементов из коллекции с меньшим размером в HashSet, где n - количество элементов в коллекции с меньшим размером
     *                  O(k) для хранения дубликатов пользователей в ArrayList, где k - количество дубликатов
     *                  В итоге, сложность по памяти получается (n + k)
     *              </li>
     *          </ul>
     *     </li>
     * </ol>
     */
    public static List<User> findDuplicates(Collection<User> collA, Collection<User> collB) {
        Collection<User> minSizeCollection = getMinSizeCollection(collA, collB);
        Collection<User> maxSizeCollection = getMaxSizeCollection(collA, collB);
        Set<User> uniqueUsersFromA = new HashSet<>(minSizeCollection);
        List<User> result = new ArrayList<>(minSizeCollection.size());
        for(var userFromB : maxSizeCollection){
            if(uniqueUsersFromA.contains(userFromB)){
                result.add(userFromB);
            }
        }
        return result;
    }

    public static Collection<User> getMinSizeCollection(Collection<User> collA, Collection<User> collB){
        if(collA.size() < collB.size()){
            return collA;
        }
        return collB;
    }

    public static Collection<User> getMaxSizeCollection(Collection<User> collA, Collection<User> collB){
        if(collA.size() > collB.size()){
            return collA;
        }
        return collB;
    }
}

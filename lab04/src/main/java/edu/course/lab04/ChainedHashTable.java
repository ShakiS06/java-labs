package edu.course.lab04;

/** Учебная таблица с отдельной цепочкой записей в каждой ячейке. */
public final class ChainedHashTable {
    private static final class Node {
        private final SampleId key;
        private DataSample value;
        private Node next;

        private Node(SampleId key, DataSample value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private final Node[] buckets;
    private int size;

    public ChainedHashTable() {
        this(16);
    }

    public ChainedHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Число ячеек должно быть положительным");
        }
        buckets = new Node[capacity];
    }

    private int index(SampleId key) {
        if (key == null) {
            throw new IllegalArgumentException("Укажите ключ наблюдения");
        }
        // floorMod даёт допустимый индекс даже для самого маленького int.
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    public DataSample put(SampleId key, DataSample value) {
        int i = index(key);
        if (value == null) {
            throw new IllegalArgumentException("Укажите наблюдение");
        }
        for (Node node = buckets[i]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                DataSample previous = node.value;
                node.value = value;
                return previous;
            }
        }

        // Равного ключа в цепочке нет. Добавляем новый узел в её начало.
        buckets[i] = new Node(key, value, buckets[i]);
        size++;
        return null;
    }

    public DataSample get(SampleId key) {
        int i = index(key);
        for (Node node = buckets[i]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                return node.value;
            }
        }
        return null;
    }

    public boolean containsKey(SampleId key) {
        // Метод put запрещает null, поэтому null означает отсутствие ключа.
        return get(key) != null;
    }

    public DataSample remove(SampleId key) {
        int i = index(key);
        Node previous = null;
        Node current = buckets[i];
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[i] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    public int size() {
        return size;
    }
}

package lab3;

class QueueFullException extends RuntimeException {
    QueueFullException(String message) { super(message); }
}

class QueueEmptyException extends RuntimeException {
    QueueEmptyException(String message) { super(message); }
}

public interface Queue<T> {
    void enqueue(T item);
    T dequeue();
    int size();
    boolean isEmpty();
    default boolean isFull() { return false; }
}

class CircularQueue<T> implements Queue<T> {
    private Object[] items;
    private int head = 0, tail = 0, count = 0;

    CircularQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity <= 0");
        items = new Object[capacity];
    }

    @Override
    public void enqueue(T item) {
        if (isFull()) throw new QueueFullException("CircularQueue is full");
        items[tail] = item;
        tail = (tail + 1) % items.length; // wrap around
        count++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) throw new QueueEmptyException("CircularQueue is empty");
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        count--;
        return item;
    }

    @Override public int size() { return count; }
    @Override public boolean isEmpty() { return count == 0; }
    @Override public boolean isFull() { return count == items.length; }
}

class LinkedQueue<T> implements Queue<T> {
    private static class Node<T> {
        T value;
        Node<T> next;
        Node(T value) { this.value = value; }
    }

    private Node<T> head, tail;
    private int count = 0;

    @Override
    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (tail == null) { head = node; tail = node; }
        else { tail.next = node; tail = node; }
        count++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) throw new QueueEmptyException("LinkedQueue is empty");
        T item = head.value;
        head = head.next;
        if (head == null) tail = null;
        count--;
        return item;
    }

    @Override public int size() { return count; }
    @Override public boolean isEmpty() { return count == 0; }
}

// 3rd queue: grows array x2 when full
class DynamicArrayQueue<T> implements Queue<T> {
    private Object[] items;
    private int head = 0, tail = 0, count = 0;

    DynamicArrayQueue() { this(8); }

    DynamicArrayQueue(int initialCapacity) {
        if (initialCapacity <= 0) throw new IllegalArgumentException("capacity <= 0");
        items = new Object[initialCapacity];
    }

    @Override
    public void enqueue(T item) {
        if (count == items.length) {
            Object[] bigger = new Object[items.length * 2];
            for (int i = 0; i < count; i++) bigger[i] = items[(head + i) % items.length];
            items = bigger;
            head = 0;
            tail = count;
        }
        items[tail] = item;
        tail = (tail + 1) % items.length;
        count++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) throw new QueueEmptyException("DynamicArrayQueue is empty");
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        count--;
        return item;
    }

    @Override public int size() { return count; }
    @Override public boolean isEmpty() { return count == 0; }
}

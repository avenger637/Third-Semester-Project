package com.eventsphere.dsa;

import java.util.NoSuchElementException;

/** FIFO queue used to process pending organizer requests in submission order. */
public final class Queue<T> {
    private Node<T> front;
    private Node<T> back;
    private int size;

    public void enqueue(T value) {
        if (value == null) throw new IllegalArgumentException("Queue does not store null values");
        Node<T> node = new Node<>(value);
        if (back == null) front = node;
        else back.next = node;
        back = node;
        size++;
    }

    public T dequeue() {
        if (front == null) throw new NoSuchElementException("Queue is empty");
        T value = front.value;
        front = front.next;
        if (front == null) back = null;
        size--;
        return value;
    }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }

    private static final class Node<T> {
        private final T value;
        private Node<T> next;
        private Node(T value) { this.value = value; }
    }
}

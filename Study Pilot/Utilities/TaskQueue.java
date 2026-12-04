package Utilities;

import Tasks.Task;

public class TaskQueue {

    private class Node {
        Task data;
        Node next;

        Node(Task data) {
            this.data = new Task(data);
            next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public TaskQueue() {
        front = rear = null;
        size = 0;
    }

    public void enqueue(Task task) {
        if (task == null)
            return;

        Node newNode = new Node(task);

        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }

        size++;
    }

    public Task dequeue() {
        if (isEmpty())
            return null;

        Task task = front.data;
        front = front.next;
        size--;

        if (front == null)
            rear = null;

        return task;
    }

    public Task peek() {
        if (isEmpty())
            return null;

        return front.data;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public void displayQueue() {
        if (isEmpty()) {
            System.out.println("Queue is empty!");
            return;
        }

        Node current = front;

        System.out.println("\nFIFO Task Queue:");

        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    public void refreshQueue(Task[] tasks) {
        clear();

        if (tasks == null)
            return;

        for (Task task : tasks) {
            if (task != null)
                enqueue(task);
        }
    }
}

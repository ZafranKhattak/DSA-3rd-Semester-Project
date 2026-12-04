package Utilities;

import Tasks.Task;
public class ActionStack {

    public static class Action {
        String actionType;
        Task oldTask;
        Task newTask;

        public Action(String actionType, Task oldTask, Task newTask) {
            this.actionType = actionType;
            this.oldTask = oldTask == null ? null : new Task(oldTask);
            this.newTask = newTask == null ? null : new Task(newTask);
        }
    }

    private class Node {
        Action data;
        Node next;

        Node(Action data) {
            this.data = data;
            next = null;
        }
    }

    private Node top;
    private int size;

    public void push(Action action) {
        Node newNode = new Node(action);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public Action pop() {
        if (isEmpty())
            return null;

        Action action = top.data;
        top = top.next;
        size--;

        return action;
    }

    public Action peek() {
        if (isEmpty())
            return null;

        return top.data;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }
}

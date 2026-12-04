package Priority;

import Tasks.Task;

public class MaxHeap {

    private Task[] heap;
    private int size;
    public MaxHeap() {
        heap = new Task[10];
        size = 0;
    }

    public void insert(Task task) {
        if (task == null) {
            return;
        }

        if (size == heap.length) {
            resize();
        }

        heap[size] = task;
        int current = size;
        size++;

        while (current > 0) {
            int parent = (current - 1) / 2;

            if (PriorityCalculator.compareTasks(heap[current], heap[parent]) > 0) {
                swap(current, parent);
                current = parent;
            } else {
                break;
            }
        }
    }

    public Task peek() {
        if (isEmpty()) {
            return null;
        }

        return heap[0];
    }

    public Task extractMax() {
        if (isEmpty()) {
            return null;
        }

        Task highestTask = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        heapifyDown(0);

        return highestTask;
    }

    private void heapifyDown(int index) {
        while (true) {
            int left = (2 * index) + 1;
            int right = (2 * index) + 2;
            int largest = index;

            if (left < size &&
                    PriorityCalculator.compareTasks(heap[left], heap[largest]) > 0) {
                largest = left;
            }

            if (right < size &&
                    PriorityCalculator.compareTasks(heap[right], heap[largest]) > 0) {
                largest = right;
            }

            if (largest == index) {
                break;
            }

            swap(index, largest);
            index = largest;
        }
    }

    private void swap(int first, int second) {
        Task temp = heap[first];
        heap[first] = heap[second];
        heap[second] = temp;
    }

    private void resize() {
        Task[] newHeap = new Task[heap.length * 2];

        for (int i = 0; i < heap.length; i++) {
            newHeap[i] = heap[i];
        }

        heap = newHeap;
    }

    public Task[] getTasksInPriorityOrder() {
        MaxHeap copy = new MaxHeap();

        for (int i = 0; i < size; i++) {
            copy.insert(heap[i]);
        }

        Task[] orderedTasks = new Task[size];

        for (int i = 0; i < orderedTasks.length; i++) {
            orderedTasks[i] = copy.extractMax();
        }

        return orderedTasks;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }

        size = 0;
    }
}

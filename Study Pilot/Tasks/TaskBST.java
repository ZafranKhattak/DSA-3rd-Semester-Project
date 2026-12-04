
package Tasks;

public class TaskBST {

    // ============== NODE CLASS ==============

    private static class Node {

        Task task;
        Node left;
        Node right;

        Node(Task task) {

            this.task = task;
            this.left = null;
            this.right = null;
        }
    }

    // ============== BST VARIABLES ==============

    private Node root;
    private int size;

    // ============== CONSTRUCTOR ==============

    public TaskBST() {

        root = null;
        size = 0;
    }

    // ============== INSERT TASK ==============

    public boolean insert(Task task) {

        if (task == null || task.getTaskId() <= 0) {

            return false;
        }

        // Check duplicate ID
        if (search(task.getTaskId()) != null) {

            return false;
        }

        root = insertRecursive(root, task);

        size++;

        return true;
    }

    private Node insertRecursive(Node node, Task task) {

        // Empty position found
        if (node == null) {

            return new Node(task);
        }

        int newId = task.getTaskId();
        int currentId = node.task.getTaskId();

        // Smaller ID goes left
        if (newId < currentId) {

            node.left = insertRecursive(node.left, task);
        }

        // Greater ID goes right
        else if (newId > currentId) {

            node.right = insertRecursive(node.right, task);
        }

        return node;
    }

    // ============== SEARCH TASK ==============

    public Task search(int taskId) {

        if (taskId <= 0) {
            return null;
        }

        Node current = root;

        while (current != null) {

            int currentId = current.task.getTaskId();

            if (taskId == currentId) {

                return current.task;
            }

            else if (taskId < currentId) {

                current = current.left;
            }

            else {

                current = current.right;
            }
        }

        return null;
    }

    // ============== DELETE TASK ==============

    public boolean delete(int taskId) {

        // Check whether task exists
        if (search(taskId) == null) {

            return false;
        }

        root = deleteRecursive(root, taskId);

        size--;

        return true;
    }

    private Node deleteRecursive(Node node, int taskId) {

        if (node == null) {

            return null;
        }

        int currentId = node.task.getTaskId();

        // Search in left subtree
        if (taskId < currentId) {

            node.left = deleteRecursive(node.left, taskId);
        }

        // Search in right subtree
        else if (taskId > currentId) {

            node.right = deleteRecursive(node.right, taskId);
        }

        // Node found
        else {

            // Case 1: No child (Leaf Node)
            if (node.left == null && node.right == null) {

                return null;
            }

            // Case 2: Only right child
            else if (node.left == null) {

                return node.right;
            }

            // Case 2: Only left child
            else if (node.right == null) {

                return node.left;
            }

            // Case 3: Two children

            // Find In-order Successor
            Node successor = findMin(node.right);

            // Replace current task
            node.task = successor.task;

            // Delete successor from right subtree
            node.right = deleteRecursive(
                    node.right,
                    successor.task.getTaskId());
        }

        return node;
    }

    // ============== FIND MINIMUM NODE ==============

    private Node findMin(Node node) {

        while (node.left != null) {

            node = node.left;
        }

        return node;
    }

    // ============== IN-ORDER TRAVERSAL ==============

    public void inOrder() {

        if (root == null) {

            System.out.println("BST is Empty!");

            return;
        }

        System.out.println("\n========== BST IN-ORDER ==========");

        inOrderRecursive(root);
    }

    private void inOrderRecursive(Node node) {

        if (node == null) {

            return;
        }

        // Visit Left
        inOrderRecursive(node.left);

        // Visit Root
        System.out.println(node.task);

        // Visit Right
        inOrderRecursive(node.right);
    }

    // ============== GET SIZE ==============

    public int getSize() {

        return size;
    }

    // ============== CHECK EMPTY ==============

    public boolean isEmpty() {

        return root == null;
    }

}

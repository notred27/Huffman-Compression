class Node {
    public char value;
    public int quantity;
    public Node left;
    public Node right;

    public Node(char value){
        this.value = value;
        this.quantity = 1;
        this.left = null;
        this.right = null;
    }


    public Node(Node a, Node b) {
        this.value = '\u0000';
        this.quantity = a.quantity + b.quantity;
        this.left = a;
        this.right = b;
    }

    public void addValue() {
        this.quantity += 1;
    }
}
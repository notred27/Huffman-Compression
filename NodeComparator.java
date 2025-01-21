import java.util.Comparator;

public class NodeComparator implements Comparator<Node> {

    @Override
    /**
     * Sort nodes by increasing quantity
     */
    public int compare(Node o1, Node o2) {
        return o1.quantity - o2.quantity;
    }
    
}

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Random;

// package-private interfaces (รวมไฟล์เดียวเพื่อความเป็นระเบียบ)
interface Iterator<E> {
    boolean hasNext();
    E next();
}
interface Tree<E> {
    void add(E e);
    Iterator<E> iterator(); // required: preorder
}

public class AVLTree<E extends Comparable<? super E>> implements Tree<E> {

    static class TreeNode<E extends Comparable<? super E>> {
        E val;
        TreeNode<E> left, right;

        public TreeNode(E val) {
            this.val = val;
        }

        public TreeNode(E val, TreeNode<E> left, TreeNode<E> right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }

        public static int height(TreeNode<?> t) {
            if (t == null) return 0;
            int lh = height(t.left);
            int rh = height(t.right);
            return Math.max(lh, rh) + 1;
        }

        public TreeNode<E> insert(E e) {
            // insert recursively
            TreeNode<E> l = left, r = right;
            if (e.compareTo(val) < 0) {
                l = l == null ? new TreeNode<>(e) : l.insert(e);
            } else {
                r = r == null ? new TreeNode<>(e) : r.insert(e);
            }
            // rebalance if needed
            return rebalance(val, l, r);
        }

        private TreeNode<E> rebalance(E val, TreeNode<E> l, TreeNode<E> r) {
            int lh = height(l);
            int rh = height(r);
            if (lh - rh > 1) { // heavy left
                TreeNode<E> ll = l.left, lr = l.right;
                int llh = height(ll), lrh = height(lr);
                if (llh - lrh >= 0) { // case 1
                    r = new TreeNode<>(val, lr, r);
                    val = l.val;
                    l = ll;
                } else { // case 2
                    TreeNode<E> lrl = lr.left, lrr = lr.right;
                    r = new TreeNode<>(val, lrr, r);
                    val = lr.val;
                    l = new TreeNode<>(l.val, ll, lrl);
                }
            } else if (rh - lh > 1) { // heavy right
                TreeNode<E> rl = r.left, rr = r.right;
                int rlh = height(rl), rrh = height(rr);
                if (rlh - rrh > 0) { // case 3
                    TreeNode<E> rll = rl.left, rlr = rl.right;
                    l = new TreeNode<>(val, l, rll);
                    val = rl.val;
                    r = new TreeNode<>(r.val, rlr, rr);
                } else { // case 4
                    l = new TreeNode<>(val, l, rl);
                    val = r.val;
                    r = rr;
                }
            }
            return new TreeNode<>(val, l, r);
        }
    }

    private TreeNode<E> root;

    @Override
    public void add(E e) {
        if (root == null) root = new TreeNode<>(e);
        else root = root.insert(e);
    }

    // ============================
    // REQUIRED: PREORDER ITERATOR
    // ============================
    @Override
    public Iterator<E> iterator() {
        return new PreorderIterator<>(root);
    }

    private static class PreorderIterator<E extends Comparable<? super E>> implements Iterator<E> {
        private final Deque<TreeNode<E>> stack = new ArrayDeque<>();

        PreorderIterator(TreeNode<E> root) {
            if (root != null) stack.push(root);
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public E next() {
            if (!hasNext()) throw new NoSuchElementException();
            TreeNode<E> cur = stack.pop();

            // preorder: node, left, right
            // LIFO -> push right first, then left
            if (cur.right != null) stack.push(cur.right);
            if (cur.left != null) stack.push(cur.left);

            return cur.val;
        }
    }

    // ============================
    // CHALLENGE: POSTORDER ITERATOR
    // ============================
    public Iterator<E> postorderIterator() {
        return new PostorderIterator<>(root);
    }

    private static class PostorderIterator<E extends Comparable<? super E>> implements Iterator<E> {
        private final Deque<TreeNode<E>> stack = new ArrayDeque<>();
        private TreeNode<E> current;
        private TreeNode<E> lastVisited;

        PostorderIterator(TreeNode<E> root) {
            this.current = root;
            this.lastVisited = null;
        }

        @Override
        public boolean hasNext() {
            return current != null || !stack.isEmpty();
        }

        @Override
        public E next() {
            if (!hasNext()) throw new NoSuchElementException();

            while (true) {
                while (current != null) {
                    stack.push(current);
                    current = current.left;
                }

                TreeNode<E> peek = stack.peek();
                if (peek == null) throw new NoSuchElementException();

                // if right subtree exists and not visited, go right
                if (peek.right != null && lastVisited != peek.right) {
                    current = peek.right;
                } else {
                    // visit node
                    stack.pop();
                    lastVisited = peek;
                    return peek.val;
                }
            }
        }
    }

    // helper: สร้างต้นไม้แบบเดียวกับโค้ดอาจารย์ เพื่อให้ได้ expected output เดิม
    public static AVLTree<Integer> buildFixedAVL(int N, int seed) {
        int[] a = new int[N];
        for (int i = 0; i < N; i++) a[i] = i;

        Random rand = new Random(seed);
        for (int i = 0; i < N; i++) {
            int j = rand.nextInt(N - i) + i;
            int tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }

        AVLTree<Integer> t = new AVLTree<>();
        for (int x : a) t.add(x);
        return t;
    }
}

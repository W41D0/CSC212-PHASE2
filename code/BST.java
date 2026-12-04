//Student Name: Nawaf turki alqusair
//Student Number: 446107045
public class BST<K extends Comparable<K>, T>
        implements IBST<K, T> {

    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int size;
    
    public BST() {
    root = null;
    current = null;
    size = 0;
    }
  public boolean empty() {
    return root ==null;
    }
    public int size(){
        return size;
    }
    public T retrieve() {
        return current.data;
    }
    public boolean findKey(K key) {
        
           BSTNode<K, T> temp = root;
            while(temp!=null)
            {
                if(temp.key.compareTo(key)==0)
                {
                    current=temp;
                    return true;
                }
                else if(temp.key.compareTo(key)>0)
                    temp=temp.left;
                else 
                    temp=temp.right;
            }
        return false;
    }
public boolean insert(K key, T data) {

    if (empty()) {
        BSTNode<K, T> b = new BSTNode<>(key, data);
        root = b;
        current = b;
        size++;
        return true;
    }

    BSTNode<K, T> temp = root;
    BSTNode<K, T> parent = null;

    while (temp != null) {
        parent = temp;

        if (temp.key.compareTo(key) > 0)
            temp = temp.left;

        else if (temp.key.compareTo(key) < 0)
            temp = temp.right;

        else
            return false;
    }

    if (parent.key.compareTo(key) > 0) {
        parent.left = new BSTNode<K, T>(key, data);
        current = parent.left;
    }
    else {
        parent.right = new BSTNode<K, T>(key, data);
        current = parent.right;
    }

    size++;
    return true;
}
public LinkedList<T> inOrder() 
{
    LinkedList<T>orderLL=new LinkedList<>();
    inOrderHelper(root, orderLL);
    return orderLL;

}
private void 
inOrderHelper(BSTNode<K, T> n, LinkedList<T> list)
{
        if(n==null)
            return;
        inOrderHelper(n.left, list);
        list.insert(n.data);
        inOrderHelper(n.right, list);
}
    
public int height() {
    return heightHelper(root);
}

private int heightHelper(BSTNode<K, T> node) {
    if (node == null)
        return 0;

    int leftHeight = heightHelper(node.left);
    int rightHeight = heightHelper(node.right);

    if (leftHeight > rightHeight)
        return leftHeight + 1;
    else
        return rightHeight + 1;
}

public int nbKeyComp(K key) {
    if (empty())
        return 0;

    int counter = 0;
    BSTNode<K, T> temp = root;

    while (temp != null) {
        counter++;

        int comp = temp.key.compareTo(key);

        if (comp == 0)
            return counter;
        else if (comp > 0)
            temp = temp.left;
        else
            temp = temp.right;
    }

    return counter;
}
public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> list=new LinkedList<>();
        rangeSearchHelper(root,low,high,list);
        return list;
}   
private void rangeSearchHelper(BSTNode<K,T>node ,K low, K high,LinkedList<T> list)
{
  if(node==null)
    return;
    if (node.key.compareTo(low) > 0)
        rangeSearchHelper(node.left, low, high, list);

    if (node.key.compareTo(low) >= 0 &&
        node.key.compareTo(high) <= 0)
        list.insert(node.data);

    if (node.key.compareTo(high) < 0)
        rangeSearchHelper(node.right, low, high, list);
}

public boolean removeKey(K key) {

    BSTNode<K, T> temp = root;
    BSTNode<K, T> parent = null;


    while (temp != null) {

        int comp = temp.key.compareTo(key);

        if (comp == 0)
            break;

        parent = temp;

        if (comp > 0)
            temp = temp.left;
        else
            temp = temp.right;
    }

    
    if (temp == null)
        return false;

  
    if (temp.left != null && temp.right != null) {

        BSTNode<K, T> successor = temp.right;
        BSTNode<K, T> successorParent = temp;

        while (successor.left != null) {
            successorParent = successor;
            successor = successor.left;
        }

        temp.key = successor.key;
        temp.data = successor.data;

        parent = successorParent;
        temp = successor;
    }

    BSTNode<K, T> child;

    if (temp.left != null)
        child = temp.left;
    else
        child = temp.right;

   
    if (parent == null)
        root = child;

    
    else if (parent.left == temp)
        parent.left = child;

   
    else
        parent.right = child;

    size--;
    current = null;

    return true;
        }
    }

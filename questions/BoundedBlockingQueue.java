class BoundedBlockingQueue { 
    private Semaphore full; 

    private Semaphore empty; 

    private ConcurrentLinkedDeque<Integer> deque; 

    public BoundedBlockingQueue(int capacity) { 
        full = new Semaphore(0); 
        empty = new Semaphore(capacity); 
        deque = new ConcurrentLinkedDeque<>(); 
    } 

    public void enqueue(int element) throws InterruptedException { 
        empty.acquire(); 
        deque.addFirst(element); 
        full.release(); 
    } 

    public int dequeue() throws InterruptedException { 
        int result = -1; 
        full.acquire(); 
        result = deque.pollLast(); 
        empty.release(); 
        return result; 
    } 

    public int size() throws InterruptedException { 
        int result = 0; 
        result = deque.size();
        return result; 
    } 
}
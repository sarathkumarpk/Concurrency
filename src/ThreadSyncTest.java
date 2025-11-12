import java.util.stream.IntStream;

public class ThreadSyncTest {

    public static void main(String[] args) {
        Object object = new Object();
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (object) {
                    IntStream.range(1, 101).forEach(System.out::println);
                    try {
                        Thread.sleep(12000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    object.notifyAll();
                }
            }
        });
        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    synchronized (object) {
                        object.wait();
                        IntStream.range(200, 301).forEach(System.out::println);
                    }
                } catch (InterruptedException e) {
                    System.out.println("Dont interrupt me now");
                }
            }
        });
        t2.start();
        t1.start();
        t2.interrupt();
    }
}

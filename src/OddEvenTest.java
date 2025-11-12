import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

public class OddEvenTest {

    /**
     * Monitor object on which odd and even printing threads synchronize on.
     */
    private static final Object lock = new Object();

    /**
     * The condition for which threads wait on monitor.Initially setting it to false
     * to launch odd printing thread into action and thus starting the count from 1.
     */
    private static boolean oddPrinted = false;

    public static void main(String[] args) throws InterruptedException {

        /**
         * Odd number printing thread executing a lambda which iterate through a range defined by
         * the seed (starting number) and a step function.
         */
        while (true) {
            Thread oddThread = new Thread(() -> IntStream.iterate(1, i -> i + 2).limit(50).forEach(value -> {
                //Odd thread acquiring lock on monitor object here
                synchronized (lock) {
                    try {
                        /**
                         * If last printed number is an odd number , the thread wait and relinquishes the lock,
                         * hence even number printing thread can aquire the lock and do its work
                         */
                        if (oddPrinted)
                            lock.wait();
                        /**
                         * At this point even number printing thread had done its work and notified this thread,
                         * Also the lock is released.Thus printing the odd number.
                         */
                        System.out.println(value);
                        /**
                         * Update the condition field to true to mark an odd number has been printed.
                         */
                        oddPrinted = true;
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    lock.notifyAll();
                }
            }));

            /**
             * Read the comments above.The synchronization mechanism is same for even number printing thread.
             */
            Thread evenThread = new Thread(() -> IntStream.iterate(2, i -> i + 2).limit(50).forEach(value -> {
                synchronized (lock) {
                    try {
                        if (!oddPrinted)
                            lock.wait();
                        System.out.println(value);
                        oddPrinted = false;
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    lock.notifyAll();
                }
            }));

            oddThread.setName("Odd Thread");
            evenThread.setName("Even Thread");

            /**
             * Starting the worker threads
             */
            oddThread.start();
            evenThread.start();
            oddThread.join();
            evenThread.join();
        }
    }

}



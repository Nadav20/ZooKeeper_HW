import org.apache.zookeeper.*;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class ZooKeeperTask2 {

    private static final String ZK_ADDRESS = "127.0.0.1:2181";
    private static final String EPHEMERAL_NODE = "/countdown_node";

    public static void main(String[] args) {
        // Thread 1: The Counter
        Thread counterThread = new Thread(() -> {
            try {
                ZooKeeper zk = new ZooKeeper(ZK_ADDRESS, 3000, null);

                // Create an ephemeral node to signal the start of the task
                zk.create(EPHEMERAL_NODE, "running".getBytes(),
                        ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL);

                int seconds = new Random().nextInt(5) + 3; // Random 3-7 seconds
                System.out.println("[Counter] Starting countdown from " + seconds);

                for (int i = seconds; i > 0; i--) {
                    System.out.println("[Counter] " + i + "...");
                    Thread.sleep(1000);
                }

                System.out.println("[Counter] Task finished. Closing session...");
                zk.close(); // Closing session automatically deletes the ephemeral node
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Thread 2: The Waiter
        Thread waiterThread = new Thread(() -> {
            try {
                // Latch is used to block the thread until the delete event occurs
                CountDownLatch latch = new CountDownLatch(1);

                ZooKeeper zk = new ZooKeeper(ZK_ADDRESS, 3000, event -> {
                    // Triggered when the node is deleted by the other thread
                    if (event.getType() == Watcher.Event.EventType.NodeDeleted) {
                        latch.countDown();
                    }
                });

                // Wait until the ephemeral node is created by Thread 1
                while (zk.exists(EPHEMERAL_NODE, true) == null) {
                    Thread.sleep(100);
                }

                System.out.println("[Waiter] Monitoring node. Waiting for it to be deleted...");
                latch.await(); // Block here until the countdown is done

                System.out.println("program has finished");
                zk.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Execute both threads
        waiterThread.start();
        counterThread.start();
    }
}
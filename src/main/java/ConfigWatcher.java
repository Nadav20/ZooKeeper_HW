import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.nio.charset.StandardCharsets;

public class ConfigWatcher {

    private static final String ZK_ADDRESS = "localhost:2181";
    private static final String CONFIG_PATH = "/config";

    private static ZooKeeper zk;

    public static void main(String[] args) throws Exception {

        zk = new ZooKeeper(ZK_ADDRESS, 3000, event -> {

            if (event.getType() == Watcher.Event.EventType.NodeDataChanged) {
                try {
                    printConfig();
                    watch();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        Stat stat = zk.exists(CONFIG_PATH, false);

        if (stat == null) {
            zk.create(
                    CONFIG_PATH,
                    "initial".getBytes(),
                    ZooDefs.Ids.OPEN_ACL_UNSAFE,
                    CreateMode.PERSISTENT
            );
        }

        printConfig();
        watch();

        Thread.sleep(Long.MAX_VALUE);
    }

    private static void watch() throws Exception {
        zk.exists(CONFIG_PATH, true);
    }

    private static void printConfig() throws Exception {

        byte[] data = zk.getData(CONFIG_PATH, true, null);
        String value = new String(data, StandardCharsets.UTF_8);

        System.out.println("config = " + value);
    }
}
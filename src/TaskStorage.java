import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TaskStorage {
    private final File file;

    public TaskStorage() {
        String home = System.getProperty("user.home");
        file = new File(home + "tasks.dat");
    }

    public List<Task> load() {
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if  (obj instanceof List) {
                //noinspection unchecked
                return (List<Task>) obj;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>();
    }

    public void save(List<Task> tasks) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(tasks);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}

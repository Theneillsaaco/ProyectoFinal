import java.util.ArrayList;
import java.util.List;

public class TaskServices {
    private final TaskStorage storage = new TaskStorage();
    private final List<Task> tasks = new ArrayList<>();

    public TaskServices() {
        tasks.addAll(storage.load());
    }

    public List<Task> getAll() {
        return tasks;
    }

    public void add(Task t) {
        tasks.add(0, t);
        storage.save(tasks);
    }

    public void update(Task t) {
        storage.save(tasks);
    }

    public void delete(Task t) {
        tasks.remove(t);
        storage.save(tasks);
    }

    public void setStatus(Task t, TaskStatus status) {
        t.setStatus(status);
        storage.save(tasks);
    }
}

package classes;

// Abstract TaskManager
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class TaskManager {
    private static final int MAX_XP_POOL = 200;
    private static final int MAX_TASKS = 4;

    // Each subclass defines its own divisor (lower = more XP, higher = less XP)
    protected abstract int getXPDivisor();


    private Map<String, Task> tasks = new HashMap<>();

    // Public methods
    public void addTask(Task task) {
        tasks.put(task.getTaskId(), task);
    }

    public void removeTask(String taskId) {
        tasks.remove(taskId);
    }

    public Map<String, Task> getAllTask() {
        return new HashMap<>(tasks);
    }

    public Map<String, Task> getOverdueTasks() {
        return tasks.entrySet().stream()
                .filter(e -> e.getValue().isOverdue())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public Map<String, Task> getCateTask(String category) {
        return tasks.entrySet().stream()
                .filter(e -> e.getValue().getCateName().equalsIgnoreCase(category))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public void removeCate(String category) {
        tasks.entrySet().removeIf(e -> e.getValue().getCateName().equalsIgnoreCase(category));
    }

    protected void addCate(String category) {
        // Category registration logic — can be extended
        System.out.println("Category added: " + category);
    }

    public void editCate(String oldCategory, String newCategory) {
        tasks.values().forEach(task -> {
            if (task.getCateName().equalsIgnoreCase(oldCategory)) {
                task.setCateName(newCategory);
            }
        });
    }

    // Base XP pool per manager = 200 / 4 = 50
    protected int getBaseXP() {
        return MAX_XP_POOL / MAX_TASKS;
    }
    public int calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;

        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        // XP per task = baseXP / (totalTasks * divisor)
        // Total XP = completedTasks * XP per task
        double xpPerTask = (double) getBaseXP() / (allTasks.size() * getXPDivisor());
        return (int) Math.round(completedTasks * xpPerTask);
    }

}

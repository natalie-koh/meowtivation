package classes;

// WorkoutManager
public class WorkoutManager extends TaskManager {

    @Override
    protected int getXPDivisor() {
        return 3; // Medium XP: (200/4) / (tasks * 2)
    }

    @Override
    public int calculateXP() {
        return super.calculateXP();
    }
}

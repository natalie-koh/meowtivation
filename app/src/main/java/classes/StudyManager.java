package classes;

// StudyManager
public class StudyManager extends TaskManager {

    @Override
    protected int getXPDivisor() {
        return 1; // Full XP: (200/4) / (tasks * 1)
    }

    @Override
    public int calculateXP() {
        return super.calculateXP();
    }
}

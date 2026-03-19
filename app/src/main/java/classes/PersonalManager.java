package classes;

// PersonalManager
public class PersonalManager extends TaskManager {

    @Override
    protected int getXPDivisor() {
        return 2; // Lowest XP: (200/4) / (tasks * 3)
    }

    @Override
    public int calculateXP() {
        return super.calculateXP();
    }
}

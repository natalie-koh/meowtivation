package classes;

// Pet Class
public class Pet {
    private String name;
    private int level;
    private int xp;
    private PetState state;

    // ✅ Required by Firestore toObject()
    public Pet(){}
    public Pet(String name){
    // Required by Firestore toObject()
    public Pet() {}
    public Pet(String name) {
        this.name = name;
        this.level = 1;
        this.xp = 0;
        this.state = PetState.Normal;
    }

    public void gainXP(int amount){
        this.xp += amount;
        levelUp();
        updateState();
    }

    public void levelUp(){
        int xpThreshold = this.level * 100;
        if (this.xp >= xpThreshold){
            this.xp -= xpThreshold;
            this.level++;
            System.out.println(name + " leveled up to level " + this.level + "!");
        }
    }

    public void updateState(){
        // Logic can be customized based on your game rules
        if (this.xp >= 80) {
            this.state = PetState.Happy;
        } else if (this.xp >= 50) {
            this.state = PetState.Normal;
        } else if (this.xp >= 20) {
            this.state = PetState.Tired;
        } else {
            this.state = PetState.Stressed;
        }
    }

    public String getStatus(){
        return "Pet: " + name + " | Level: " + level + " | XP: " + xp + " | State: " + state;
    }

    // Getters and Setters
    public String getName(){
        return name;
    }
    public int getLevel(){
        return level;
    }
    public int getXp(){
        return xp;
    }
    public PetState getState(){
        return state;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setState(PetState state){
        this.state = state;
    }
    public void loseXP(int amount) {
        this.xp = Math.max(0, this.xp - amount); // XP never goes below 0
        updateState();
    }
}

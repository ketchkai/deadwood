package DeadWoodBordGame;
public class SceneCard{
    private String title;
    private int budget;
    private OnCardRole[] onCardRoles;
    private boolean isFaceUp;

    public void flipFaceUp(){
        isFaceUp = true;
    }
    public String getTitle(){
        return title;
    }
    public int getBudget(){
        return budget;
    }
    public OnCardRole[] getOnCardRoles() {
        return onCardRoles;
    }
    public SceneCard(String name, int money, OnCardRole[] roles){
        this.title = name;
        this.budget = money;
        this.onCardRoles = roles;
    }
}
import java.util.EnumSet;

public class Set extends Area {
    private SceneCard sceneCard;
    private int shotMarkers;
    private final int maxShots;
    private OffCardRole[] offCardRoles;
    private java.awt.Rectangle[] takeAreas;

    public Set(String name, int maxShots, OffCardRole[] offCardRoles) {
        super(name);
        this.maxShots = maxShots;
        this.shotMarkers = maxShots;
        this.offCardRoles = offCardRoles;
    }

    @Override
    public java.util.Set<Action> availableActions() {
        // if the scene has wrapped
        if (sceneCard == null) {
            return EnumSet.of(Action.MOVE);
        }
        // otherwise all four actions are legal
        return EnumSet.of(Action.MOVE, Action.WORK, Action.ACT, Action.REHEARSE);
    }

    @Override
    public String onPlayerArrival(Player player) {
        // first player to step on a set with a face-down card flips it
        if (sceneCard != null && !sceneCard.isFaceUp()) {
            sceneCard.flipFaceUp();
            return "Scene card revealed: " + sceneCard.getTitle()
                + " (budget $" + sceneCard.getBudget() + "M).";
        }
        return null;
    }

    public Role[] getAllRoles() {
        OnCardRole[] onCard = (sceneCard == null) ? new OnCardRole[0] : sceneCard.getOnCardRoles();
        OffCardRole[] offCard = (offCardRoles == null) ? new OffCardRole[0] : offCardRoles;
        Role[] all = new Role[onCard.length + offCard.length];
        System.arraycopy(onCard, 0, all, 0, onCard.length);
        System.arraycopy(offCard, 0, all, onCard.length, offCard.length);
        return all;
    }

    public void placeSceneCard(SceneCard card) {
        this.sceneCard = card;
    }

    public void removeSceneCard() {
        this.sceneCard = null;
    }

    public boolean removeShotMarker() {
        shotMarkers--;
        return isWrapped();
    }

    public void resetShotMarkers() {
        this.shotMarkers = this.maxShots;
    }

    public boolean isWrapped() {
        return shotMarkers == 0;
    }

    public boolean hasActiveScene() {
        return sceneCard != null;
    }

    public SceneCard getSceneCard() { return sceneCard; }
    public int getShotMarkers() { return shotMarkers; }
    public int getMaxShots() { return maxShots; }
    public OffCardRole[] getOffCardRoles() { return offCardRoles; }
    public void setOffCardRoles(OffCardRole[] offCardRoles) { this.offCardRoles = offCardRoles; }
    public java.awt.Rectangle[] getTakeAreas() { return takeAreas; }
    public void setTakeAreas(java.awt.Rectangle[] takeAreas) { this.takeAreas = takeAreas; }
}

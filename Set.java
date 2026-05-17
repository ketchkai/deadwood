public class Set extends Area {
    private SceneCard sceneCard;
    private int shotMarkers;
    private final int maxShots;
    private OffCardRole[] offCardRoles;

    public Set(String name, int maxShots, OffCardRole[] offCardRoles) {
        super(name);
        this.maxShots = maxShots;
        this.shotMarkers = maxShots;
        this.offCardRoles = offCardRoles;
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

    public SceneCard getSceneCard() { return sceneCard; }
    public int getShotMarkers() { return shotMarkers; }
    public int getMaxShots() { return maxShots; }
    public OffCardRole[] getOffCardRoles() { return offCardRoles; }
    public void setOffCardRoles(OffCardRole[] offCardRoles) { this.offCardRoles = offCardRoles; }
}
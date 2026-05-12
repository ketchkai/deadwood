public class Set extends Area {
    private SceneCard sceneCard;
    private int shotMarkers;
    private int maxShots;
    private OffCardRole[] offCardRoles;

    public Set(String name, OffCardRole[] offCardRoles, int maxShots) {
        super(name);
        this.offCardRoles = offCardRoles;
        this.maxShots = maxShots;
        this.shotMarkers = maxShots;
    }

    public Role[] getAllRoles() { return null; }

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
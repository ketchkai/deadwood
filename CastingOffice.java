package DeadWoodBordGame;

public class CastingOffice extends Area {
    private Integer[][] upgradeTable;

    public CastingOffice(Integer[][] upgradeTable) {
        super("Casting Office");
        this.upgradeTable = upgradeTable;
    }

    public int getCost(int rank, String currency) {
        // TODO: look up cost in upgradeTable
        return 0;
    }

    public Integer[][] getUpgradeTable() { return upgradeTable; }
    public void setUpgradeTable(Integer[][] upgradeTable) { this.upgradeTable = upgradeTable; }
}
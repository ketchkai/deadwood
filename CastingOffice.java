public class CastingOffice extends Area {
    private Integer[][] upgradeTable;

    public CastingOffice(Integer[][] upgradeTable) {
        super("Casting Office");
        this.upgradeTable = upgradeTable;
    }

    @Override
    public java.util.Set<Action> availableActions() {
        return java.util.EnumSet.of(Action.MOVE, Action.UPGRADE);
    }

    public int getCost(int rank, String currency) {
        int rowIndex = rank - 2;
        if (rowIndex < 0 || rowIndex >= upgradeTable.length) {
            throw new IllegalArgumentException("Invalid upgrade rank: " + rank);
        }
        if ("dollar".equalsIgnoreCase(currency) || "dollars".equalsIgnoreCase(currency)) {
            return upgradeTable[rowIndex][0];
        } else if ("credit".equalsIgnoreCase(currency) || "credits".equalsIgnoreCase(currency)) {
            return upgradeTable[rowIndex][1];
        } else {
            throw new IllegalArgumentException("Unknown currency: " + currency);
        }
    }

    public Integer[][] getUpgradeTable() { return upgradeTable; }
    public void setUpgradeTable(Integer[][] upgradeTable) { this.upgradeTable = upgradeTable; }
}

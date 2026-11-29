package model;

public class MysticNode extends TreeNode {
    public MysticNode(int parentId, int generation, double x, double y) {
        super(parentId, generation, Role.MYSTIC, x, y);
    }

    @Override
    public double getHealPower() {
        return 1.5 * getTier();
    }
}
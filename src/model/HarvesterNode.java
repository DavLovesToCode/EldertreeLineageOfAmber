package model;

public class HarvesterNode extends TreeNode {
    public HarvesterNode(int parentId, int generation, double x, double y) {
        super(parentId, generation, Role.HARVESTER, x, y);
    }

    @Override
    public double getResourceYield() {
        return 2.5 * getTier() * Math.max(1, getGeneration());
    }
}
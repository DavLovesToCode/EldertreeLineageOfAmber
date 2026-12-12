package manager;

import model.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class TreeManager {
    private TreeNode rootNode;
    private final List<TreeNode> nodes = new CopyOnWriteArrayList<>();
    private Difficulty difficulty = Difficulty.ANCIENT;

    // Economy & Progression State
    private double solarEssence = 200.0;
    private double concentratedSap = 0.0;
    private double ancientAmber = 0.0;
    private double totalEnergyAccumulated = 0.0;
    private int griefPoints = 0;
    private double necroticShockTimer = 0.0;

    private int amberRootsLvl = 0;
    private int sapAlchemistLvl = 0;

    public TreeManager() {
        resetTree(400, 300);
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = (difficulty != null) ? difficulty : Difficulty.ANCIENT;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void resetTree(double centerX, double centerY) {
        nodes.clear();
        TreeNode.resetIdCounter();
        solarEssence = difficulty.getStartingEssence() + (amberRootsLvl * 500.0);
        rootNode = new TreeNode(-1, 0, Role.PROTECTOR, centerX, centerY);
        rootNode.setMaxHp(1000.0);
        rootNode.setHp(1000.0);
        nodes.add(rootNode);
    }

    // --- CREATE (Sprout) ---
    public boolean sproutNode(TreeNode parent, Role role) {
        if (parent == null) return false;
        double cost = 100.0 * Math.pow(1.3, parent.getGeneration());
        if (solarEssence < cost) return false;

        solarEssence -= cost;
        double angle = Math.random() * Math.PI * 2;
        double spawnX = parent.getX() + Math.cos(angle) * 80.0;
        double spawnY = parent.getY() + Math.sin(angle) * 80.0;
        int nextGen = parent.getGeneration() + 1;

        TreeNode child;
        if (role == Role.HARVESTER) {
            child = new HarvesterNode(parent.getId(), nextGen, spawnX, spawnY);
        } else if (role == Role.MYSTIC) {
            child = new MysticNode(parent.getId(), nextGen, spawnX, spawnY);
        } else {
            child = new TreeNode(parent.getId(), nextGen, role, spawnX, spawnY);
        }

        nodes.add(child);
        return true;
    }

    // --- UPDATE (Evolve) ---
    public boolean evolveNode(TreeNode node) {
        if (node == null || node.getTier() >= 5) return false;
        double cost = 500.0 * node.getTier();
        if (solarEssence < cost) return false;

        solarEssence -= cost;
        node.evolve();
        return true;
    }

    // --- DELETE (Prune) ---
    public boolean pruneNode(TreeNode node) {
        if (node == null || node == rootNode) return false;

        int pointsAdded = 1;
        if (node.getGeneration() >= 3) pointsAdded = 3;
        if (node.getTier() >= 4) pointsAdded = 10;

        griefPoints += pointsAdded;
        if (griefPoints >= 25 && griefPoints < 35) {
            necroticShockTimer = 30.0;
        }

        double sapEarned = 10.0 * node.getTier() * (1.0 + sapAlchemistLvl * 0.2);
        concentratedSap += sapEarned;

        removeNodeAndDescendants(node);
        return true;
    }

    public void removeNodeAndDescendants(TreeNode parent) {
        nodes.remove(parent);
        for (TreeNode child : nodes) {
            if (child.getParentId() == parent.getId()) {
                removeNodeAndDescendants(child);
            }
        }
    }

    // --- READ / SEARCHING FUNCTIONS (Rubric Requirement) ---
    public TreeNode searchById(int id) {
        for (TreeNode n : nodes) {
            if (n.getId() == id) return n;
        }
        return null;
    }

    public List<TreeNode> searchByRole(Role role) {
        return nodes.stream()
                .filter(n -> n.getRole() == role)
                .collect(Collectors.toList());
    }

    public List<TreeNode> searchByGeneration(int generation) {
        return nodes.stream()
                .filter(n -> n.getGeneration() == generation)
                .collect(Collectors.toList());
    }

    // --- SORTING FUNCTIONS (Rubric Requirement) ---
    public List<TreeNode> sortByTierDescending() {
        List<TreeNode> sorted = new ArrayList<>(nodes);
        sorted.sort((a, b) -> Integer.compare(b.getTier(), a.getTier()));
        return sorted;
    }

    public List<TreeNode> sortByHpAscending() {
        List<TreeNode> sorted = new ArrayList<>(nodes);
        sorted.sort(Comparator.comparingDouble(TreeNode::getHp));
        return sorted;
    }

    public List<TreeNode> sortByYieldDescending() {
        List<TreeNode> sorted = new ArrayList<>(nodes);
        sorted.sort((a, b) -> Double.compare(b.getResourceYield(), a.getResourceYield()));
        return sorted;
    }

    // --- TICK UPDATE ---
    public void updateTick(double dt) {
        if (necroticShockTimer > 0) {
            necroticShockTimer -= dt;
        } else {
            double income = 0.0;
            for (TreeNode node : nodes) {
                income += node.getResourceYield(); // Polymorphic call
            }
            double tick = income * difficulty.getYieldMultiplier() * dt;
            solarEssence += tick;
            totalEnergyAccumulated += tick;
        }

        // Mystic Healing (Polymorphic call)
        for (TreeNode node : nodes) {
            double healPower = node.getHealPower();
            if (healPower > 0) {
                double healAmount = healPower * dt * 5.0;
                for (TreeNode target : nodes) {
                    if (target.getId() == node.getParentId() || target.getParentId() == node.getId()) {
                        target.heal(healAmount);
                    }
                }
            }
        }
    }

    public boolean canAscend() {
        return nodes.size() > 1;
    }

    public boolean ascend(int waveCount, double centerX, double centerY) {
        if (!canAscend()) return false;

        ancientAmber += ((nodes.size() - 1) * 2) + (waveCount * 5);
        griefPoints = 0;
        necroticShockTimer = 0.0;
        resetTree(centerX, centerY);
        return true;
    }

    // Getters & Setters
    public TreeNode getRootNode() { return rootNode; }
    public List<TreeNode> getNodes() { return nodes; }
    public double getSolarEssence() { return solarEssence; }
    public double getConcentratedSap() { return concentratedSap; }
    public double getAncientAmber() { return ancientAmber; }
    public void addAncientAmber(double amount) { this.ancientAmber += amount; }
    public double getTotalEnergyAccumulated() { return totalEnergyAccumulated; }
    public int getGriefPoints() { return griefPoints; }
    public double getNecroticShockTimer() { return necroticShockTimer; }
}
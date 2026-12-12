package ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import manager.TreeManager;
import model.Role;
import model.TreeNode;

import java.util.List;
import java.util.Optional;

public class InspectorPanel extends VBox {
    private final TreeManager treeManager;
    private TreeNode selectedNode;

    private final Label inspectorTitle;
    private final Label inspectorStats;
    private final Button sproutBtn;
    private final Button evolveBtn;
    private final Button pruneBtn;
    private final Button ascendBtn;
    private final TextArea queryOutput;

    public InspectorPanel(TreeManager treeManager, Runnable onAscendAction) {
        super(10);
        this.treeManager = treeManager;

        setPrefWidth(300);
        setPadding(new Insets(15));
        setStyle("-fx-background-color: #09121f; -fx-border-color: #1a2a40; -fx-border-width: 0 0 0 2;");

        Label title = new Label("LINEAGE INSPECTOR");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        title.setTextFill(Color.CYAN);

        inspectorTitle = new Label("Select a Node");
        inspectorTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        inspectorTitle.setTextFill(Color.WHITE);

        inspectorStats = new Label("Click any node on the canvas to view stats and execute CRUD operations.");
        inspectorStats.setWrapText(true);
        inspectorStats.setTextFill(Color.LIGHTGRAY);

        sproutBtn = createStyledBtn("\u2618 Sprout Offspring", "#10b981");
        sproutBtn.setOnAction(e -> handleSprout());

        evolveBtn = createStyledBtn("\u26A1 Nurture / Evolve", "#3b82f6");
        evolveBtn.setOnAction(e -> {
            if (treeManager.evolveNode(selectedNode)) updateInspector();
        });

        pruneBtn = createStyledBtn("\u2702 Prune Node (Gain Sap)", "#ef4444");
        pruneBtn.setOnAction(e -> {
            if (treeManager.pruneNode(selectedNode)) {
                selectedNode = null;
                updateInspector();
            }
        });

        // Sorting & Searching Controls (Demonstrates OOP Rubric Features)
        Label queryLabel = new Label("LINEAGE DIRECTORY (SORT & SEARCH)");
        queryLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        queryLabel.setTextFill(Color.GOLD);

        Button sortTierBtn = createStyledBtn("\u25B2 Sort by Tier (High \u2192 Low)", "#475569");
        sortTierBtn.setOnAction(e -> displayNodeList("Sorted by Tier:", treeManager.sortByTierDescending()));

        Button searchHarvesterBtn = createStyledBtn("\u2315 Search Harvesters", "#475569");
        searchHarvesterBtn.setOnAction(e -> displayNodeList("Harvester Nodes:", treeManager.searchByRole(Role.HARVESTER)));

        queryOutput = new TextArea();
        queryOutput.setEditable(false);
        queryOutput.setPrefRowCount(5);
        VBox.setVgrow(queryOutput, javafx.scene.layout.Priority.ALWAYS);
        queryOutput.setStyle("-fx-control-inner-background: #050b14; -fx-text-fill: #e2e8f0; -fx-font-size: 11px;");

        ascendBtn = createStyledBtn("\u2728 Ascend Eldertree", "#8b5cf6");
        ascendBtn.setOnAction(e -> onAscendAction.run());

        getChildren().addAll(
                title, new Separator(), inspectorTitle, inspectorStats,
                sproutBtn, evolveBtn, pruneBtn,
                new Separator(), queryLabel, sortTierBtn, searchHarvesterBtn, queryOutput,
                new Separator(), ascendBtn
        );

        updateInspector();
    }

    private Button createStyledBtn(String text, String hexColor) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base = String.format(
                "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 10; -fx-background-radius: 6; -fx-cursor: hand;",
                hexColor
        );
        String hover = String.format(
                "-fx-background-color: derive(%s, 15%%); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 10; -fx-background-radius: 6; -fx-cursor: hand;",
                hexColor
        );
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void handleSprout() {
        if (selectedNode == null) return;
        Optional<Role> result = ClassSelectionDialog.show(
                getScene().getWindow(),
                selectedNode.getGeneration() + 1
        );
        result.ifPresent(role -> {
            if (treeManager.sproutNode(selectedNode, role)) {
                updateInspector();
            }
        });
    }

    private void displayNodeList(String header, List<TreeNode> list) {
        StringBuilder sb = new StringBuilder(header + "\n");
        for (TreeNode n : list) {
            sb.append(String.format("#%d %s | Gen %d | T%d | HP %.0f\n",
                    n.getId(), n.getRole().getName(), n.getGeneration(), n.getTier(), n.getHp()));
        }
        queryOutput.setText(sb.toString());
    }

    public void setSelectedNode(TreeNode node) {
        this.selectedNode = node;
        updateInspector();
    }

    public TreeNode getSelectedNode() {
        return selectedNode;
    }

    public void refreshAscendState() {
        ascendBtn.setDisable(!treeManager.canAscend());
    }

    public void updateInspector() {
        if (selectedNode == null || !treeManager.getNodes().contains(selectedNode)) {
            selectedNode = null;
            inspectorTitle.setText("Select a Node");
            inspectorStats.setText("Click any node on the tree canvas to view stats and execute CRUD operations.");
            sproutBtn.setText("\u2618 Sprout Offspring");
            evolveBtn.setText("\u26A1 Nurture / Evolve");
            sproutBtn.setDisable(true);
            evolveBtn.setDisable(true);
            pruneBtn.setDisable(true);
        } else {
            boolean isRoot = (selectedNode == treeManager.getRootNode());
            double sproutCost = 100.0 * Math.pow(1.3, selectedNode.getGeneration());
            double evolveCost = 500.0 * selectedNode.getTier();

            String displayTitle = isRoot
                    ? "\u2740 Eldertree Core (Gen 0)"
                    : selectedNode.getRole().getIcon() + " " + selectedNode.getRole().getName() + " (Gen " + selectedNode.getGeneration() + ")";
            inspectorTitle.setText(displayTitle);

            inspectorStats.setText(String.format("ID: #%d | Tier: %d/5\nHP: %.0f/%.0f\nResource Yield: %.1f/s\nHeal Power: %.1f/s",
                    selectedNode.getId(), selectedNode.getTier(), selectedNode.getHp(), selectedNode.getMaxHp(),
                    selectedNode.getResourceYield(), selectedNode.getHealPower()));

            sproutBtn.setText(String.format("\u2618 Sprout (%.0f Essence)", sproutCost));
            evolveBtn.setText(String.format("\u26A1 Evolve (%.0f Essence)", evolveCost));

            sproutBtn.setDisable(false);
            evolveBtn.setDisable(selectedNode.getTier() >= 5);
            pruneBtn.setDisable(isRoot);
        }        
        refreshAscendState();
    }
}
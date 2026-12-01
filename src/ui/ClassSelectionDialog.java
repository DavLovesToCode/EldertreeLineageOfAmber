package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import model.Role;

import java.util.Optional;

public class ClassSelectionDialog {
    private Role selectedRole = null;

    public static Optional<Role> show(Window owner, int generation) {
        return new ClassSelectionDialog().display(owner, generation);
    }

    private Optional<Role> display(Window owner, int generation) {
        Stage stage = new Stage(StageStyle.TRANSPARENT);
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setPrefWidth(390);
        root.setStyle(
                "-fx-background-color: #09121f;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #1e3a5f;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;"
        );

        Label badge = new Label("SPROUT OFFSPRING • GENERATION " + generation);
        badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        badge.setTextFill(Color.CYAN);

        Label title = new Label("Choose a Specialized Class");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        title.setTextFill(Color.WHITE);

        VBox headerBox = new VBox(2, badge, title);
        headerBox.setPadding(new Insets(0, 0, 4, 0));

        VBox optionsBox = new VBox(8);
        for (Role role : Role.values()) {
            optionsBox.getChildren().add(createRoleCard(role, stage));
        }

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.setPadding(new Insets(8, 14, 8, 14));
        cancelBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        cancelBtn.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #94a3b8; -fx-background-radius: 6; -fx-cursor: hand;");
        cancelBtn.setOnMouseEntered(e -> cancelBtn.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;"));
        cancelBtn.setOnMouseExited(e -> cancelBtn.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #94a3b8; -fx-background-radius: 6; -fx-cursor: hand;"));
        cancelBtn.setOnAction(e -> {
            selectedRole = null;
            stage.close();
        });

        root.getChildren().addAll(headerBox, optionsBox, cancelBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        stage.showAndWait();

        return Optional.ofNullable(selectedRole);
    }

    private HBox createRoleCard(Role role, Stage stage) {
        Color roleColor = role.getColor();
        String hex = String.format("#%02X%02X%02X",
                (int) (roleColor.getRed() * 255),
                (int) (roleColor.getGreen() * 255),
                (int) (roleColor.getBlue() * 255));

        Circle bgCircle = new Circle(16, roleColor.deriveColor(0, 1, 1, 0.25));
        bgCircle.setStroke(roleColor);
        bgCircle.setStrokeWidth(1.5);

        Label iconLbl = new Label(role.getIcon());
        iconLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        iconLbl.setTextFill(Color.WHITE);
        StackPane badgeIcon = new StackPane(bgCircle, iconLbl);

        Label nameLbl = new Label(role.getName().toUpperCase());
        nameLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        nameLbl.setTextFill(Color.WHITE);

        Label descLbl = new Label(getRoleDescription(role));
        descLbl.setFont(Font.font("Segoe UI", 11));
        descLbl.setTextFill(Color.web("#94a3b8"));

        VBox textCol = new VBox(2, nameLbl, descLbl);

        HBox card = new HBox(12, badgeIcon, textCol);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10, 12, 10, 12));

        String baseStyle =
                "-fx-background-color: #0f1c2e;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #1e293b;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: #162840;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: " + hex + ";" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;";

        card.setStyle(baseStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e -> card.setStyle(baseStyle));
        card.setOnMouseClicked(e -> {
            selectedRole = role;
            stage.close();
        });

        return card;
    }

    private String getRoleDescription(Role role) {
        switch (role.name()) {
            case "HARVESTER":
                return "Boosts passive Essence generation for faster expansion";
            case "PROTECTOR":
                return "High max HP vanguard that absorbs incoming wave damage";
            case "MYSTIC":
                return "Restores HP to damaged lineage nodes over time";
            case "CATALYST":
                return "Amplifies resource yield and efficiency of connected nodes";
            case "SENTINEL":
                return "Strikes approaching enemies to defend the Eldertree";
            default:
                return "Specialized lineage evolution class";
        }
    }
}
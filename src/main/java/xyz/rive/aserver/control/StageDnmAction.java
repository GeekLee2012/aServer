package xyz.rive.aserver.control;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * Drag and Move
 */
public final class StageDnmAction {
    private Stage stage;
    private double fromX;
    private double fromY;
    private double fromSceneX;
    private double fromSceneY;

    private boolean enabled = false;
    private boolean propagation = false;
    private boolean alwaysOnTop;
    private boolean dragged;
    private double width = -1;
    private double height = -1;

    public StageDnmAction(Stage stage, Node... triggers) {
        if(stage == null || triggers == null) {
            return;
        }
        this.stage = stage;
        addTriggers(triggers).setEnable(true);
    }

    public StageDnmAction setEnable(boolean value) {
        this.enabled = value;
        return this;
    }

    public StageDnmAction setPropagation(boolean value) {
        this.propagation = value;
        return this;
    }

    private StageDnmAction addTriggers(Node... triggers) {
        for (Node trigger : triggers) {
            addTrigger(trigger);
        }
        return this;
    }

    public void addTrigger(Node trigger) {
        if(trigger == null) {
            return ;
        }
        trigger.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (!propagation) {
                e.consume();
            }
            if(!enabled) {
                return ;
            }
            if (isResizeAction()) {
                return ;
            }

            fromX = stage.getX();
            fromY = stage.getY();
            width = stage.getWidth();
            height = stage.getHeight();
            fromSceneX = e.getSceneX();
            fromSceneY = e.getSceneY();
            alwaysOnTop = stage.isAlwaysOnTop();
        });

        trigger.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if (!propagation) {
                e.consume();
            }
            if(!this.enabled) {
                return ;
            }

            if (isResizeAction()) {
                return ;
            }

            if(e.getTarget() != trigger && !(trigger instanceof Label)) {
                return ;
            }


            dragged = true;

            double toX = e.getScreenX() - fromSceneX;
            double toY = e.getScreenY() - fromSceneY;

            stage.setAlwaysOnTop(true);

            stage.setX(toX);
            stage.setY(toY);

            fromX = toX;
            fromY = toY;
            stage.setAlwaysOnTop(alwaysOnTop);
            //fromSceneX = e.getSceneX();
            //fromSceneY = e.getSceneY();
        });

        trigger.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (!propagation) {
                e.consume();
            }
            if (isResizeAction()) {
                return ;
            }

            if(dragged) {
                dragged = false;
            }

        });
    }

    private boolean isResizeAction() {
        Node root = stage.getScene().getRoot();
        return root.getStyleClass().contains("h_resize")
                || root.getStyleClass().contains("v_resize")
                || root.getStyleClass().contains("se_resize");
    }


}



// HMMirror macOS edition by Bewilds/伴野人. Modified from taxiao213/hnscrcpy v1.0.3.
// Modified for the unofficial macOS foldable edition, based on taxiao213/hnscrcpy.
package com.hmmirror.ui;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/** Bottom overlay. Only the small area behind the buttons is sampled. */
final class FloatingDock extends StackPane {
    private final SideToolbar controls;
    private final ImageView source;
    private final ImageView glass = new ImageView();
    private final Timeline motion = new Timeline();
    private final PauseTransition dismissal = new PauseTransition(Duration.millis(420));
    private boolean expanded;

    FloatingDock(StackPane host, ImageView source, SideToolbar controls) {
        this.controls = controls;
        this.source = source;
        setMinSize(286, 52);
        setPrefSize(286, 52);
        setMaxSize(286, 52);
        setMouseTransparent(true);
        setVisible(false);
        setTranslateY(26);
        setOpacity(0);
        glass.setManaged(false);
        glass.setMouseTransparent(true);
        glass.setFitWidth(286);
        glass.setFitHeight(52);
        glass.setEffect(new GaussianBlur(15));
        Rectangle mask = new Rectangle(286, 52);
        mask.setArcWidth(48);
        mask.setArcHeight(48);
        var frost = new StackPane(glass);
        frost.setClip(mask);
        frost.setMouseTransparent(true);
        getChildren().addAll(frost, controls);
        StackPane.setAlignment(this, Pos.BOTTOM_CENTER);
        StackPane.setMargin(this, new Insets(0, 0, 14, 0));
        host.getChildren().add(this);
        host.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
            var point = host.sceneToLocal(e.getSceneX(), e.getSceneY());
            boolean near = Math.abs(point.getX() - host.getWidth()/2) < 159
                    && point.getY() > host.getHeight() - (expanded ? 90 : 42);
            if (near) reveal(); else scheduleHide();
        });
        host.setOnMouseExited(e -> scheduleHide());
        controls.onMenuClosed(this::scheduleHide);
        dismissal.setOnFinished(e -> {
            if (!controls.isMenuShowing() && !isHover()) animate(false);
        });
        source.layoutBoundsProperty().addListener(obs -> updateGlass());
        layoutYProperty().addListener(obs -> updateGlass());
        layoutXProperty().addListener(obs -> updateGlass());
        source.imageProperty().addListener((obs, old, image) -> {
            if (isVisible()) updateGlass();
        });
    }

    private void updateGlass() {
        if (!isVisible()) return;
        var image = source.getImage();
        var bounds = source.getLayoutBounds();
        if (image == null || bounds.isEmpty()) {
            glass.setImage(null);
            return;
        }
        double sx = image.getWidth()/bounds.getWidth();
        double sy = image.getHeight()/bounds.getHeight();
        var origin = source.sceneToLocal(getParent().localToScene(getLayoutX(), getLayoutY()));
        glass.setViewport(new Rectangle2D(origin.getX()*sx, origin.getY()*sy, 286*sx, 52*sy));
        glass.setImage(image);
    }

    private void reveal() {
        dismissal.stop();
        if (!expanded) animate(true);
    }

    private void scheduleHide() {
        if (expanded && dismissal.getStatus() != Animation.Status.RUNNING) dismissal.playFromStart();
    }

    private KeyFrame pose(int ms, double offset, double scale, double opacity) {
        return new KeyFrame(Duration.millis(ms),
                new KeyValue(translateYProperty(), offset, Interpolator.EASE_BOTH),
                new KeyValue(scaleXProperty(), scale, Interpolator.EASE_BOTH),
                new KeyValue(scaleYProperty(), scale, Interpolator.EASE_BOTH),
                new KeyValue(opacityProperty(), opacity, Interpolator.EASE_OUT));
    }

    private void animate(boolean show) {
        motion.pause();
        var start = pose(0, getTranslateY(), getScaleX(), getOpacity());
        motion.stop();
        expanded = show;
        setMouseTransparent(!show);
        if (show) {
            setVisible(true);
            updateGlass();
            motion.getKeyFrames().setAll(start, pose(150,-4,1.035,1), pose(240,1,0.992,1), pose(325,0,1,1));
        } else {
            motion.getKeyFrames().setAll(start, pose(170,26,0.92,0));
        }
        motion.setOnFinished(e -> {
            if (!expanded) {
                setVisible(false);
                glass.setImage(null);
            }
        });
        motion.playFromStart();
    }
}

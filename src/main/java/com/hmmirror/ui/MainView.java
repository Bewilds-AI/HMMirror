// HMMirror macOS edition by Bewilds/伴野人. Modified from taxiao213/hnscrcpy v1.0.3.
// Modified for the unofficial HarmonyOS foldable / Mac edition, based on taxiao213/hnscrcpy v1.0.3.
package com.hmmirror.ui;

import com.hmmirror.diag.DiagnosticExportService;
import com.hmmirror.diag.DiagnosticRegistry;
import com.hmmirror.device.DeviceInfo;
import com.hmmirror.stream.VideoConfig;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TitledPane;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 连接方式、在线设备和高级设置。
 *
 * @Author: taxiao
 * WeChat：他晓
 * CSDN:http://blog.csdn.net/yin13753884368/article
 * Github:https://github.com/taxiao213
 */

public class MainView {

    private static final String LIST_CSS = """
            .root { -fx-background-color: linear-gradient(to bottom right, #edf5ff, #f6f5fb 54%, #e5eef9); -fx-font-size: 13px; -fx-accent: #1469de; }
            .label { -fx-text-fill: #172942; }
            .title { -fx-font-size: 23px; -fx-font-weight: bold; }
            .hint { -fx-text-fill: #50647e; -fx-font-size: 13px; }
            .credit { -fx-text-fill: #62758b; -fx-font-size: 11px; }
            .button, .toggle-button { -fx-background-color: #ffffffa8; -fx-text-fill: #27415c;
                -fx-padding: 9 15; -fx-background-radius: 12; -fx-cursor: hand; }
            .button:hover, .toggle-button:hover { -fx-background-color: #dce6f5; }
            .primary, .toggle-button:selected { -fx-background-color: linear-gradient(to bottom, #2185fa, #0066dd); -fx-text-fill: white; }
            .primary:hover, .toggle-button:selected:hover { -fx-background-color: #0e56ba; }
            .text-field { -fx-background-color: #ffffffbf; -fx-background-radius: 8; -fx-padding: 8 10;
                -fx-border-color: #cbd6e4; -fx-border-radius: 8; -fx-prompt-text-fill: #687d95; }
            .text-field:focused { -fx-border-color: #1567d7; }
            .list-view, .list-cell { -fx-background-color: transparent; -fx-padding: 0; }
            .list-cell { -fx-padding: 3 0; }
            .device { -fx-padding: 12 14; -fx-background-color: #ffffffbf; -fx-background-radius: 12;
                -fx-border-color: #ffffff; -fx-border-radius: 12; }
            .list-cell:selected .device { -fx-border-color: #78aaf1; }
            .titled-pane > .title, .titled-pane > .content { -fx-background-color: transparent;
                -fx-border-width: 0; -fx-padding: 6 0; -fx-font-size: 13px; }
            .titled-pane > .title { -fx-cursor: hand; }
            """;

    private final BorderPane root = new BorderPane();
    private final ObservableList<DeviceInfo> devices = FXCollections.observableArrayList();
    private final ListView<DeviceInfo> deviceList = new ListView<>(devices);
    private final Label statusLabel = new Label("正在检测设备…");
    private final TextField bitRateField = new TextField("30");
    private final TextField fpsField = new TextField("60");
    private final TextField wirelessField = new TextField();
    private final Button connectBtn = new Button("连接");
    private final Button disconnectBtn = new Button("断开");
    private final Consumer<DeviceInfo> onSelect;
    /** 无线连接回调：输入 ip:port，返回 null 表示成功，否则返回错误信息。在后台线程调用。 */
    private final java.util.function.Function<String, String> wirelessConnector;
    /** 无线断开回调：签名同上（hdc tdisconnect）。 */
    private final java.util.function.Function<String, String> wirelessDisconnector;

    public MainView(Consumer<DeviceInfo> onSelect,
                    java.util.function.Function<String, String> wirelessConnector,
                    java.util.function.Function<String, String> wirelessDisconnector) {
        this.onSelect = onSelect;
        this.wirelessConnector = wirelessConnector;
        this.wirelessDisconnector = wirelessDisconnector;
        root.getStylesheets().add(UiStyles.dataUrl(LIST_CSS));
        root.setPadding(new Insets(22, 24, 16, 24));
        Label title = label("连接手机", "title");
        ToggleButton usb = new ToggleButton("USB 数据线");
        ToggleButton wifi = new ToggleButton("Wi-Fi 无线");
        ToggleGroup modes = new ToggleGroup();
        for (ToggleButton button : List.of(usb, wifi)) {
            button.setToggleGroup(modes);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }
        usb.setSelected(true);
        modes.selectedToggleProperty().addListener((prop, old, current) -> {
            if (current == null) {
                old.setSelected(true);
            }
        });
        Label usbHelp = label("用数据线连接手机和 Mac，解锁手机并允许 USB 调试。", "hint");
        Label wifiHelp = label("手机和 Mac 连上同一 Wi-Fi。在手机「开发者选项」中打开「无线调试」，填入页面上的 IP 地址和端口。", "hint");
        wirelessField.setPromptText("例如 192.168.1.8:39815");
        HBox.setHgrow(wirelessField, Priority.ALWAYS);
        connectBtn.getStyleClass().add("primary");
        connectBtn.setOnAction(e -> wirelessToggle(true));
        disconnectBtn.setOnAction(e -> wirelessToggle(false));
        wirelessField.setOnAction(e -> wirelessToggle(true));
        VBox wireless = new VBox(10, wifiHelp, new HBox(8, wirelessField, connectBtn, disconnectBtn));
        wireless.visibleProperty().bind(wifi.selectedProperty());
        wireless.managedProperty().bind(wireless.visibleProperty());
        usbHelp.visibleProperty().bind(usb.selectedProperty());
        usbHelp.managedProperty().bind(usbHelp.visibleProperty());
        statusLabel.setText("");
        statusLabel.setWrapText(true);
        statusLabel.setMaxHeight(54);
        statusLabel.getStyleClass().add("hint");
        statusLabel.managedProperty().bind(statusLabel.textProperty().isNotEmpty());
        VBox header = new VBox(14, title, new HBox(8, usb, wifi), usbHelp, wireless, statusLabel);
        header.setPadding(new Insets(0, 0, 14, 0));
        root.setTop(header);

        deviceList.setPlaceholder(label("等待手机连接…", "hint"));
        deviceList.setCellFactory(list -> new ListCell<>() {
            private final Label name = new Label();
            private final Label type = label("", "hint");
            private final Button start = new Button("开始投屏");
            private final VBox details = new VBox(4, name, type);
            private final HBox row = new HBox(10, details, start);
            {
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add("device");
                HBox.setHgrow(details, Priority.ALWAYS);
                details.setMinWidth(0);
                start.setMinWidth(Region.USE_PREF_SIZE);
                start.getStyleClass().add("primary");
                start.setOnAction(e -> onSelect.accept(getItem()));
                details.setOnMouseClicked(e -> {
                    if (!isEmpty() && e.getClickCount() == 2) onSelect.accept(getItem());
                });
            }
            @Override protected void updateItem(DeviceInfo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                name.setText(item.model() == null || item.model().isBlank() ? "鸿蒙设备" : item.model());
                type.setText(item.serial().contains(":") ? "Wi-Fi · " + item.serial() : "USB 已连接");

                name.setTooltip(new javafx.scene.control.Tooltip(item.displayName()));
                setGraphic(row);
            }
        });
        deviceList.setOnKeyPressed(event -> {
            DeviceInfo selected = deviceList.getSelectionModel().getSelectedItem();
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER && selected != null
                    && deviceList.isFocused()) onSelect.accept(selected);
        });
        root.setCenter(deviceList);
        setDevices(List.of());
        bitRateField.setPrefColumnCount(4);
        fpsField.setPrefColumnCount(4);
        HBox quality = new HBox(10, new Label("码率 (Mbps)"), bitRateField, new Label("帧率"), fpsField);
        quality.setAlignment(Pos.CENTER_LEFT);
        Button export = new Button("导出诊断日志");
        export.setOnAction(e -> showExportDialog());
        Button logs = new Button("打开日志文件夹");
        logs.setOnAction(e -> openLogsDir());
        var options = new TitledPane("高级设置", new VBox(10, quality,
                label("画质设置在下次开始投屏时生效。", "hint"), new HBox(8, export, logs)));
        options.setAnimated(false);
        options.setExpanded(false);
        root.setBottom(new VBox(8, options, label("鸿蒙折叠屏 Mac 非官方优化版  ·  原作 taxiao（他晓）v1.0.3", "credit")));
    }

    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        label.setWrapText(true);
        return label;
    }

    public Parent getRoot() {
        return root;
    }

    public void setDevices(List<DeviceInfo> list) {
        devices.setAll(list);
        boolean wifiOnline = list.stream().anyMatch(device -> device.serial().contains(":"));
        disconnectBtn.setVisible(wifiOnline);
        disconnectBtn.setManaged(wifiOnline);

    }

    /** 按界面设置构建视频配置；非法输入回落默认。 */
    public VideoConfig videoConfig() {
        VideoConfig cfg = VideoConfig.defaults();
        try {
            cfg = cfg.withBitRate(Integer.parseInt(bitRateField.getText().trim()));
        } catch (NumberFormatException ignored) {
            // 保留默认
        }
        try {
            cfg = cfg.withFps(Integer.parseInt(fpsField.getText().trim()));
        } catch (NumberFormatException ignored) {
            // 保留默认
        }
        return cfg;
    }

    public void applyConfig(int bitRateMbps, int fps) {
        bitRateField.setText(String.valueOf(bitRateMbps));
        fpsField.setText(String.valueOf(fps));
    }

    /** 回填上次使用的无线连接地址（来自用户配置）。 */
    public void setWirelessAddr(String addr) {
        if (addr != null && !addr.isBlank()) {
            wirelessField.setText(addr.trim());
        }
    }

    /** 校验并后台执行无线连接/断开；连接成功后设备轮询会自动把设备加入列表。 */
    private void wirelessToggle(boolean connect) {
        if (connectBtn.isDisabled() || disconnectBtn.isDisabled()) {
            return;
        }
        String addr = wirelessField.getText().trim().replace('：', ':');
        if (addr.isEmpty()) {
            statusLabel.setText("请输入 IP:端口");
            return;
        }
        String err = validateAddr(addr);
        if (err != null) {
            statusLabel.setText(err);
            return;
        }
        var action = connect ? wirelessConnector : wirelessDisconnector;
        connectBtn.setDisable(true);
        disconnectBtn.setDisable(true);
        wirelessField.setDisable(true);
        statusLabel.setText((connect ? "正在连接 " : "正在断开 ") + addr + " …");
        Thread t = new Thread(() -> {
            String result;
            try {
                result = action.apply(addr);
            } catch (RuntimeException ex) {
                result = "无线调试异常，请检查设备连接后重试";
            }
            String failure = result;
            javafx.application.Platform.runLater(() -> {
                connectBtn.setDisable(false);
                disconnectBtn.setDisable(false);
                wirelessField.setDisable(false);
                if (failure == null) {
                    statusLabel.setText((connect ? "已连接 " : "已断开 ") + addr
                            + (connect ? "，设备列表稍后自动刷新" : ""));
                } else {
                    statusLabel.setText((connect ? "连接失败: " : "断开失败: ") + failure);
                }
            });
        }, "wireless-toggle");
        t.setDaemon(true);
        t.start();
    }

    /** 地址校验：host:port，host 允许 IPv4 / 主机名，端口 1-65535。合法返回 null。 */
    static String validateAddr(String addr) {
        int idx = addr.lastIndexOf(':');
        if (idx <= 0 || idx == addr.length() - 1) {
            return "格式应为 IP:端口，如 192.168.1.100:10123";
        }
        String host = addr.substring(0, idx);
        String port = addr.substring(idx + 1);
        if (!host.matches("[A-Za-z0-9.\\-]+")) {
            return "IP 地址格式不正确: " + host;
        }
        try {
            int p = Integer.parseInt(port);
            if (p < 1 || p > 65535) {
                return "端口超出范围 (1-65535): " + port;
            }
        } catch (NumberFormatException e) {
            return "端口格式不正确: " + port;
        }
        return null;
    }

    // ---- 诊断导出 ----

    /** 导出对话框样式：边距、字号与设备列表一致（13px），同一套设计语言。 */
    private static final String DIALOG_CSS = """
            .diag-dialog {
                -fx-background-color: linear-gradient(to bottom right, #edf5ff, #f6f5fb 54%, #e5eef9);
            }
            .diag-dialog .header-panel {
                -fx-background-color: linear-gradient(to bottom right, #edf5ff, #f6f5fb 54%, #e5eef9);
            }
            .diag-dialog .header-panel .label {
                -fx-font-size: 13px;
                -fx-text-fill: #2c2c31;
            }
            .diag-dialog .content {
                -fx-font-size: 13px;
                -fx-text-fill: #2c2c31;
            }
            .diag-dialog .radio {
                -fx-font-size: 13px;
                -fx-text-fill: #2c2c31;
                -fx-padding: 4 8 4 8;
                -fx-background-radius: 6;
            }
            .diag-dialog .radio:hover {
                -fx-background-color: #ececf2;
            }
            /* 单选框结构：.radio-button > .radio（圆圈） > .dot（选中点）。
               注意圆圈类名是 .radio 而非 .box（.box 是 CheckBox 的）；:selected 在 .radio-button 根上 */
            .diag-dialog .radio-button > .radio {
                -fx-background-color: #ffffff;
                -fx-border-color: #b0b0b8;
                -fx-border-width: 1;
                -fx-border-radius: 100;
                -fx-background-radius: 100;
                -fx-min-width: 16;
                -fx-min-height: 16;
                -fx-max-width: 16;
                -fx-max-height: 16;
                -fx-background-insets: 0;
                -fx-padding: 0;
            }
            .diag-dialog .radio > .dot {
                -fx-background-color: transparent;
                -fx-background-insets: 0;
                -fx-background-radius: 100;
                -fx-min-width: 16;
                -fx-min-height: 16;
                -fx-max-width: 16;
                -fx-max-height: 16;
            }
            .diag-dialog .radio-button:selected > .radio {
                -fx-border-color: #2c2c31;
            }
            .diag-dialog .radio-button:selected .dot {
                -fx-background-color: linear-gradient(to bottom, #2185fa, #0066dd);
                -fx-background-insets: 4;
                -fx-background-radius: 100;
            }
            /* 仅默认按钮（确定）用关于页同款深色胶囊；取消保持默认样式 */
            .diag-dialog .button:default {
                -fx-background-color: linear-gradient(to bottom, #2185fa, #0066dd);
                -fx-text-fill: #f7f7f9;
                -fx-background-radius: 8;
                -fx-padding: 6 22 6 22;
                -fx-cursor: hand;
            }
            .diag-dialog .button:default:hover { -fx-background-color: #0e56ba; }
            .diag-dialog .button:default:pressed { -fx-background-color: #1e1e22; }
            """;

    /** 分设备导出对话框：列出本应用运行期所有有过记录的设备，可多选或全选。 */
    private void showExportDialog() {
        var entries = DiagnosticRegistry.all();
        if (entries.isEmpty()) {
            statusLabel.setText("暂无诊断记录");
            return;
        }
        Dialog<Set<String>> dialog = new Dialog<>();
        dialog.setTitle("导出诊断日志");
        dialog.setHeaderText("选择要导出的设备（包含该设备的异常事件记录与运行日志）");
        var pane = dialog.getDialogPane();
        pane.getStyleClass().add("diag-dialog");
        pane.getStylesheets().add(UiStyles.dataUrl(DIALOG_CSS));
        pane.setMinWidth(400);
        pane.setPadding(new Insets(8, 12, 8, 12));
        ToggleGroup group = new ToggleGroup();
        VBox box = new VBox(6);
        box.setPadding(new Insets(10, 6, 10, 6));
        for (var d : entries) {
            String text = d.deviceName() + "  (" + d.serial() + ")"
                    + (d.isOnline() ? "  · 在线" : "  · 离线")
                    + (d.unreadErrors() > 0 ? "  · " + d.unreadErrors() + " 条未读异常" : "");
            RadioButton rb = new RadioButton(text);
            rb.setToggleGroup(group);
            rb.setUserData(d.serial());
            box.getChildren().add(rb);
        }
        RadioButton all = new RadioButton("全部设备（合并导出）");
        all.setToggleGroup(group);
        all.setUserData("ALL");
        box.getChildren().add(all);
        group.getToggles().get(0).setSelected(true);
        pane.setContent(box);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(bt -> {
            if (bt.getButtonData() != ButtonBar.ButtonData.OK_DONE
                    || group.getSelectedToggle() == null) {
                return null;
            }
            String v = (String) group.getSelectedToggle().getUserData();
            if ("ALL".equals(v)) {
                Set<String> all_ = new java.util.HashSet<>();
                for (var t : group.getToggles()) {
                    if (t.getUserData() instanceof String s && !"ALL".equals(s)) {
                        all_.add(s);
                    }
                }
                return all_;
            }
            return Set.of(v);
        });
        var owner = root.getScene() == null ? null : root.getScene().getWindow();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.showAndWait().ifPresent(this::exportDiagnostics);
    }

    /** 执行导出：FileChooser 选位置 → 打包 zip → 状态栏反馈。 */
    private void exportDiagnostics(Set<String> serials) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("导出诊断日志");
        chooser.setInitialFileName(DiagnosticExportService.suggestedFileName());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Zip 压缩包", "*.zip"));
        var owner = root.getScene() == null ? null : root.getScene().getWindow();
        var chosen = chooser.showSaveDialog(owner);
        if (chosen == null) {
            return;
        }
        Path target = chosen.toPath();
        try {
            Path saved = DiagnosticExportService.export(serials, target);
            statusLabel.setText("诊断日志已导出: " + saved);
        } catch (Exception ex) {
            statusLabel.setText("导出失败: " + ex.getMessage());
            new Alert(Alert.AlertType.ERROR, "导出失败: " + ex.getMessage()).showAndWait();
        }
    }

    private void openLogsDir() {
        Path dir = Paths.get(System.getProperty("user.home"), ".hnscrcpy", "logs");
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(dir.toFile());
            } else {
                statusLabel.setText("请手动打开: " + dir);
            }
        } catch (Exception ex) {
            statusLabel.setText("打开日志文件夹失败: " + ex.getMessage());
        }
    }
}

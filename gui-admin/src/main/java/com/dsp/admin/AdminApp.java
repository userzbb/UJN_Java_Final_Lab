package com.dsp.admin;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.sql.*;

/**
 * DSP 教学系统 - JavaFX 管理端
 * 使用原生 JDBC 操作数据库，满足课程 Java GUI + JDBC 要求
 */
public class AdminApp extends Application {

    private Connection conn;
    private TableView<KnowledgeRow> table;

    // 数据库配置 (开发模式 = MySQL/Docker, 分发模式 = H2)
    private static final boolean DEV_MODE = true;

    private static final String DB_URL = DEV_MODE
            ? "jdbc:mysql://localhost:3306/dsp_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
            : "jdbc:h2:file:./data/dsp_db;MODE=MySQL";

    private static final String DB_USER = DEV_MODE ? "root" : "sa";
    private static final String DB_PASS = DEV_MODE ? "root123" : "";

    @Override
    public void start(Stage primaryStage) {
        connectDatabase();

        BorderPane root = new BorderPane();

        // === 菜单栏 ===
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("文件");
        MenuItem refreshItem = new MenuItem("刷新数据");
        MenuItem exportItem = new MenuItem("导出CSV");
        MenuItem exitItem = new MenuItem("退出");
        fileMenu.getItems().addAll(refreshItem, exportItem, new SeparatorMenuItem(), exitItem);

        Menu editMenu = new Menu("编辑");
        MenuItem addItem = new MenuItem("新增知识点");
        MenuItem delItem = new MenuItem("删除选中");
        editMenu.getItems().addAll(addItem, delItem);

        Menu helpMenu = new Menu("帮助");
        MenuItem aboutItem = new MenuItem("关于");
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, editMenu, helpMenu);

        // === 工具栏 ===
        ToolBar toolBar = new ToolBar();
        Button addBtn = new Button("+ 新增");
        Button delBtn = new Button("- 删除");
        Button refreshBtn = new Button("刷新");
        TextField searchField = new TextField();
        searchField.setPromptText("搜索知识点...");
        toolBar.getItems().addAll(addBtn, delBtn, refreshBtn, new Separator(), new Label("搜索: "), searchField);

        // === TableView ===
        table = new TableView<>();
        TableColumn<KnowledgeRow, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        idCol.setPrefWidth(50);

        TableColumn<KnowledgeRow, String> titleCol = new TableColumn<>("标题");
        titleCol.setCellValueFactory(data -> data.getValue().titleProperty());
        titleCol.setPrefWidth(200);

        TableColumn<KnowledgeRow, String> catCol = new TableColumn<>("分类");
        catCol.setCellValueFactory(data -> data.getValue().categoryProperty());
        catCol.setPrefWidth(100);

        TableColumn<KnowledgeRow, String> formulaCol = new TableColumn<>("公式");
        formulaCol.setCellValueFactory(data -> data.getValue().formulaProperty());
        formulaCol.setPrefWidth(250);

        table.getColumns().addAll(idCol, titleCol, catCol, formulaCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // === 详情区域 ===
        TextArea detailArea = new TextArea();
        detailArea.setEditable(false);
        detailArea.setPrefRowCount(10);
        detailArea.setStyle("-fx-control-inner-background: #1a2736; -fx-text-fill: #c8d6e5;");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                detailArea.setText(
                    "标题: " + newVal.getTitle() + "\n\n" +
                    "分类: " + newVal.getCategory() + "\n\n" +
                    "内容: " + newVal.getContent() + "\n\n" +
                    "公式: " + newVal.getFormula() + "\n\n" +
                    "MATLAB代码:\n" + newVal.getMatlabCode()
                );
            }
        });

        // === 布局 ===
        root.setTop(new javafx.scene.layout.VBox(menuBar, toolBar));

        javafx.scene.layout.VBox centerBox = new javafx.scene.layout.VBox(10);
        centerBox.getChildren().addAll(table, new Label("详细信息:"), detailArea);
        centerBox.setStyle("-fx-padding: 10;");
        root.setCenter(centerBox);

        // === 状态栏 ===
        Label statusLabel = new Label("就绪");
        statusLabel.setStyle("-fx-padding: 5; -fx-text-fill: #8395a7;");
        root.setBottom(statusLabel);

        // === 事件绑定 ===
        refreshBtn.setOnAction(e -> { loadData(); statusLabel.setText("数据已刷新"); });
        exitItem.setOnAction(e -> primaryStage.close());
        refreshItem.setOnAction(e -> { loadData(); statusLabel.setText("数据已刷新"); });

        addBtn.setOnAction(e -> showAddDialog().ifPresent(k -> {
            insertKnowledge(k);
            loadData();
            statusLabel.setText("知识点已添加");
        }));

        addItem.setOnAction(e -> showAddDialog().ifPresent(k -> {
            insertKnowledge(k);
            loadData();
            statusLabel.setText("知识点已添加");
        }));

        delBtn.setOnAction(e -> {
            KnowledgeRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteKnowledge(selected.getId());
                loadData();
                statusLabel.setText("已删除 ID=" + selected.getId());
            }
        });

        delItem.setOnAction(e -> {
            KnowledgeRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteKnowledge(selected.getId());
                loadData();
                statusLabel.setText("已删除 ID=" + selected.getId());
            }
        });

        searchField.textProperty().addListener((obs, old, text) -> searchData(text));

        aboutItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("关于");
            alert.setHeaderText("DSP 教学系统 - 管理端");
            alert.setContentText("通信工程课程实验项目\nJavaFX + JDBC + MySQL/H2\n版本 1.0");
            alert.show();
        });

        exportItem.setOnAction(e -> {
            statusLabel.setText("CSV 导出功能 (待实现)");
        });

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setTitle("DSP 教学系统 - 管理端 (JavaFX + JDBC)");
        primaryStage.setScene(scene);
        primaryStage.show();

        loadData();
        statusLabel.setText("数据库连接成功 - " + (DEV_MODE ? "MySQL" : "H2"));
    }

    // ========== JDBC 数据库操作 ==========

    private void connectDatabase() {
        try {
            Class.forName(DEV_MODE ? "com.mysql.cj.jdbc.Driver" : "org.h2.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("[JDBC] 数据库连接成功");
        } catch (Exception e) {
            System.err.println("[JDBC] 连接失败: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("数据库错误");
            alert.setContentText("无法连接数据库: " + e.getMessage());
            alert.show();
        }
    }

    private void loadData() {
        table.getItems().clear();
        String sql = "SELECT id, title, category, content, formula, matlab_code FROM knowledge ORDER BY id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                table.getItems().add(new KnowledgeRow(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getString("content"),
                    rs.getString("formula"),
                    rs.getString("matlab_code")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[JDBC] 查询失败: " + e.getMessage());
        }
    }

    private void searchData(String keyword) {
        table.getItems().clear();
        String sql = "SELECT id, title, category, content, formula, matlab_code FROM knowledge WHERE title LIKE ? ORDER BY id";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    table.getItems().add(new KnowledgeRow(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getString("content"),
                        rs.getString("formula"),
                        rs.getString("matlab_code")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[JDBC] 搜索失败: " + e.getMessage());
        }
    }

    private void insertKnowledge(KnowledgeRow k) {
        String sql = "INSERT INTO knowledge (title, category, content, formula, matlab_code) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, k.getTitle());
            pstmt.setString(2, k.getCategory());
            pstmt.setString(3, k.getContent());
            pstmt.setString(4, k.getFormula());
            pstmt.setString(5, k.getMatlabCode());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[JDBC] 插入失败: " + e.getMessage());
        }
    }

    private void deleteKnowledge(Long id) {
        String sql = "DELETE FROM knowledge WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[JDBC] 删除失败: " + e.getMessage());
        }
    }

    private java.util.Optional<KnowledgeRow> showAddDialog() {
        javafx.scene.control.Dialog<KnowledgeRow> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("新增知识点");
        dialog.setHeaderText("输入知识点信息");

        ButtonType okBtn = new ButtonType("保存", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField titleF = new TextField();
        TextField catF = new TextField();
        TextArea contentF = new TextArea(); contentF.setPrefRowCount(3);
        TextField formulaF = new TextField();
        TextArea codeF = new TextArea(); codeF.setPrefRowCount(3);

        grid.add(new Label("标题:"), 0, 0); grid.add(titleF, 1, 0);
        grid.add(new Label("分类:"), 0, 1); grid.add(catF, 1, 1);
        grid.add(new Label("内容:"), 0, 2); grid.add(contentF, 1, 2);
        grid.add(new Label("公式:"), 0, 3); grid.add(formulaF, 1, 3);
        grid.add(new Label("MATLAB代码:"), 0, 4); grid.add(codeF, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == okBtn) {
                return new KnowledgeRow(null, titleF.getText(), catF.getText(),
                    contentF.getText(), formulaF.getText(), codeF.getText());
            }
            return null;
        });

        return dialog.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * JavaFX TableView 数据模型
     */
    public static class KnowledgeRow {
        private final javafx.beans.property.LongProperty id = new javafx.beans.property.SimpleLongProperty();
        private final javafx.beans.property.StringProperty title = new javafx.beans.property.SimpleStringProperty();
        private final javafx.beans.property.StringProperty category = new javafx.beans.property.SimpleStringProperty();
        private final javafx.beans.property.StringProperty content = new javafx.beans.property.SimpleStringProperty();
        private final javafx.beans.property.StringProperty formula = new javafx.beans.property.SimpleStringProperty();
        private final javafx.beans.property.StringProperty matlabCode = new javafx.beans.property.SimpleStringProperty();

        public KnowledgeRow(Long id, String title, String category, String content, String formula, String matlabCode) {
            if (id != null) this.id.set(id);
            this.title.set(title != null ? title : "");
            this.category.set(category != null ? category : "");
            this.content.set(content != null ? content : "");
            this.formula.set(formula != null ? formula : "");
            this.matlabCode.set(matlabCode != null ? matlabCode : "");
        }

        public long getId() { return id.get(); }
        public javafx.beans.property.LongProperty idProperty() { return id; }
        public String getTitle() { return title.get(); }
        public javafx.beans.property.StringProperty titleProperty() { return title; }
        public String getCategory() { return category.get(); }
        public javafx.beans.property.StringProperty categoryProperty() { return category; }
        public String getContent() { return content.get(); }
        public javafx.beans.property.StringProperty contentProperty() { return content; }
        public String getFormula() { return formula.get(); }
        public javafx.beans.property.StringProperty formulaProperty() { return formula; }
        public String getMatlabCode() { return matlabCode.get(); }
        public javafx.beans.property.StringProperty matlabCodeProperty() { return matlabCode; }
    }
}

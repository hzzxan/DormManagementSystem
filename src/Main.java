import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

public class Main extends Application {
    private final DormManager manager = new DormManager();

    private TextArea displayArea;
    private Label lblStatus;

    // 登录输错次数
    private int loginAttempts = 0;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("学生宿舍管理系统");
        showLoginScene(primaryStage);
        primaryStage.show();
    }

    //管理员登录界面
    private void showLoginScene(Stage stage) {
        Label lblTitle = new Label("学生宿舍管理系统 - 管理员登录");
        lblTitle.setFont(Font.font("Microsoft YaHei", 16));

        GridPane grid = createFormGrid();
        Label lbUser = new Label("账号：");
        TextField tfUser = new TextField();
        Label lbPass = new Label("密码：");
        PasswordField pfPass = new PasswordField();
        Button btnLogin = new Button("登录");
        btnLogin.setPrefSize(90, 30);

        grid.add(lbUser, 0, 0);
        grid.add(tfUser, 1, 0);
        grid.add(lbPass, 0, 1);
        grid.add(pfPass, 1, 1);
        grid.add(btnLogin, 1, 2);

        Label lblMsg = new Label("默认账号：admin   默认密码：123456");

        btnLogin.setOnAction(e -> {
            String username = tfUser.getText().trim();
            String password = pfPass.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                lblMsg.setTextFill(Color.RED);
                lblMsg.setText("账号和密码不能为空！");
                return;
            }
            try {
                Admin currentAdmin = manager.login(username, password);
                showMainScene(stage, currentAdmin);
            } catch (DormException ex) {
                loginAttempts++;
                int remain = 3 - loginAttempts;
                if (remain <= 0) {
                    Platform.exit(); // 连续错3次直接退出
                } else {
                    lblMsg.setTextFill(Color.RED);
                    lblMsg.setText(ex.getMessage() + " 剩余尝试次数：" + remain);
                    pfPass.setText("");
                }
            }
        });

        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(lblTitle, grid, lblMsg);

        stage.setScene(new Scene(root, 400, 240));
    }

    //主管理界面
    private void showMainScene(Stage stage, Admin currentAdmin) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // 顶部栏：展示当前宿管员信息
        Label lblWelcome = new Label("当前操作员：" + formatPersonInfo(currentAdmin));
        lblWelcome.setFont(Font.font("Microsoft YaHei", 14));
        HBox topBar = new HBox(lblWelcome);
        topBar.setPadding(new Insets(0, 0, 10, 5));
        root.setTop(topBar);

        // 左侧栏：竖排功能按钮
        VBox leftMenu = new VBox(10);
        leftMenu.setPadding(new Insets(0, 12, 0, 0));

        Button btnAllDorms = createMenuButton("1. 查看所有宿舍统计");
        Button btnDormDetail = createMenuButton("2. 查看指定寝室详情");
        Button btnCheckIn = createMenuButton("3. 办理学生入住");
        Button btnLeave = createMenuButton("4. 办理暂时离校");
        Button btnReturn = createMenuButton("5. 办理返校（销假）");
        Button btnCheckOut = createMenuButton("6. 办理退宿");
        Button btnSearch = createMenuButton("7. 按姓名查询学生");
        Button btnExit = createMenuButton("0. 退出系统");

        btnAllDorms.setOnAction(e -> {
            refreshAllDorms();
            setStatus("已刷新所有宿舍统计信息。", Color.BLUE);
        });
        btnDormDetail.setOnAction(e -> openDormDetailWindow());
        btnCheckIn.setOnAction(e -> openCheckInWindow());
        btnLeave.setOnAction(e -> openLeaveWindow());
        btnReturn.setOnAction(e -> openReturnWindow());
        btnCheckOut.setOnAction(e -> openCheckOutWindow());
        btnSearch.setOnAction(e -> openSearchWindow());
        btnExit.setOnAction(e -> Platform.exit());

        leftMenu.getChildren().addAll(
                btnAllDorms, btnDormDetail, btnCheckIn, btnLeave,
                btnReturn, btnCheckOut, btnSearch, btnExit
        );
        root.setLeft(leftMenu);

        // 中间栏
        displayArea = new TextArea();
        displayArea.setEditable(false);
        displayArea.setFont(Font.font("Microsoft YaHei", 14));
        root.setCenter(displayArea);

        // 底部栏
        lblStatus = new Label("欢迎使用学生宿舍管理系统！");
        lblStatus.setFont(Font.font("Microsoft YaHei", 13));
        lblStatus.setTextFill(Color.BLUE);
        HBox bottomBar = new HBox(lblStatus);
        bottomBar.setPadding(new Insets(10, 0, 0, 5));
        root.setBottom(bottomBar);

        refreshAllDorms();

        stage.setScene(new Scene(root, 780, 480));
    }

    private String formatPersonInfo(Person person) {
        return person.getDisplayInfo();
    }

    //刷新并显示所有宿舍的入住与在校统计
    private void refreshAllDorms() {
        List<Dorm> dorms = manager.getAllDormsSorted();
        StringBuilder sb = new StringBuilder();
        sb.append("================== 所有宿舍入住与在校统计 ==================\n");
        sb.append("寝室号\t\t总入住/上限\t目前在校\t剩余空床\n");
        sb.append("----------------------------------------------------------\n");

        int totalStudents = 0;
        int totalInSchool = 0;

        for (Dorm dorm : dorms) {
            int total = dorm.getTotalCount();
            int inSchool = dorm.getInSchoolCount();
            int empty = dorm.getEmptyBedCount();

            sb.append(dorm.getDormId()).append("\t\t")
                    .append(total).append(" / ").append(Dorm.DEFAULT_CAPACITY).append("\t\t")
                    .append(inSchool).append(" 人\t\t")
                    .append(empty).append(" 床\n");

            totalStudents += total;
            totalInSchool += inSchool;
        }

        sb.append("----------------------------------------------------------\n");
        sb.append("全校汇总：共 ").append(dorms.size()).append(" 间宿舍 | 总入住 ")
                .append(totalStudents).append(" 人 | 目前在校 ")
                .append(totalInSchool).append(" 人 | 暂时离校 ")
                .append(totalStudents - totalInSchool).append(" 人\n");

        displayArea.setText(sb.toString());
    }

    //查看指定寝室详情
    private void openDormDetailWindow() {
        Stage popup = createPopupStage("查看指定寝室详情");
        GridPane grid = createFormGrid();
        TextField tfDormId = new TextField();
        Button btnOk = new Button("查询");
        Label lblMsg = createErrorLabel("");

        grid.add(new Label("寝室号："), 0, 0);
        grid.add(tfDormId, 1, 0);
        grid.add(btnOk, 1, 1);

        btnOk.setOnAction(e -> {
            String dormId = tfDormId.getText().trim();
            if (dormId.isEmpty()) {
                lblMsg.setText("请输入寝室号！");
                return;
            }
            try {
                Dorm dorm = manager.getDormById(dormId);
                StringBuilder sb = new StringBuilder();
                sb.append("================ ").append(dorm.getDormId()).append(" 寝室详细信息 ================\n");
                sb.append("总入住人数：").append(dorm.getTotalCount()).append(" / ").append(Dorm.DEFAULT_CAPACITY).append(" 人\n");
                sb.append("目前在校人数：").append(dorm.getInSchoolCount()).append(" 人\n");
                sb.append("剩余空床位：").append(dorm.getEmptyBedCount()).append(" 个\n");
                sb.append("------------------------------------------------------\n");
                if (dorm.getStudents().isEmpty()) {
                    sb.append("  （当前暂无学生入住）\n");
                } else {
                    for (Student s : dorm.getStudents()) {
                        sb.append("  ").append(formatPersonInfo(s)).append("\n");
                    }
                }
                displayArea.setText(sb.toString());
                setStatus("已显示 " + dormId + " 寝室详细信息。", Color.BLUE);
                popup.close();
            } catch (DormException ex) {
                lblMsg.setText(ex.getMessage());
            }
        });

        showPopup(popup, grid, lblMsg, 420, 160);
    }

    //办理学生入住
    private void openCheckInWindow() {
        Stage popup = createPopupStage("办理学生入住");
        GridPane grid = createFormGrid();
        TextField tfName = new TextField();
        TextField tfClass = new TextField();
        TextField tfDormId = new TextField();
        Button btnOk = new Button("确认入住");
        Label lblMsg = createErrorLabel("");

        grid.add(new Label("学生姓名："), 0, 0);
        grid.add(tfName, 1, 0);
        grid.add(new Label("所在班级："), 0, 1);
        grid.add(tfClass, 1, 1);
        grid.add(new Label("寝室号："), 0, 2);
        grid.add(tfDormId, 1, 2);
        grid.add(btnOk, 1, 3);

        btnOk.setOnAction(e -> {
            String name = tfName.getText().trim();
            String className = tfClass.getText().trim();
            String dormId = tfDormId.getText().trim();
            if (name.isEmpty() || className.isEmpty() || dormId.isEmpty()) {
                lblMsg.setText("请将姓名、班级、寝室号填写完整！");
                return;
            }
            try {
                manager.checkIn(name, className, dormId);
                refreshAllDorms();
                setStatus("【操作成功】已为 " + name + "（" + className + "）办理 " + dormId + " 寝室入住！", Color.BLUE);
                popup.close();
            } catch (DormException ex) {
                lblMsg.setText(ex.getMessage());
            }
        });

        showPopup(popup, grid, lblMsg, 420, 230);
    }

    //办理暂时离校
    private void openLeaveWindow() {
        Stage popup = createPopupStage("办理暂时离校");
        GridPane grid = createFormGrid();
        TextField tfName = new TextField();
        TextField tfClass = new TextField();
        TextField tfDormId = new TextField();
        TextField tfTime = new TextField();
        Button btnOk = new Button("确认离校");
        Label lblMsg = new Label("离校时间格式示例：2026-12-23 14:00");

        grid.add(new Label("学生姓名："), 0, 0);
        grid.add(tfName, 1, 0);
        grid.add(new Label("所在班级："), 0, 1);
        grid.add(tfClass, 1, 1);
        grid.add(new Label("寝室号："), 0, 2);
        grid.add(tfDormId, 1, 2);
        grid.add(new Label("离校时间："), 0, 3);
        grid.add(tfTime, 1, 3);
        grid.add(btnOk, 1, 4);

        btnOk.setOnAction(e -> {
            String name = tfName.getText().trim();
            String className = tfClass.getText().trim();
            String dormId = tfDormId.getText().trim();
            String leaveTime = tfTime.getText().trim();
            if (name.isEmpty() || className.isEmpty() || dormId.isEmpty() || leaveTime.isEmpty()) {
                lblMsg.setTextFill(Color.RED);
                lblMsg.setText("请将所有信息填写完整！");
                return;
            }
            try {
                manager.markLeave(name, className, dormId, leaveTime);
                refreshAllDorms();
                setStatus("【操作成功】已登记 " + name + "（" + className + "）暂时离校！", Color.BLUE);
                popup.close();
            } catch (DormException ex) {
                lblMsg.setTextFill(Color.RED);
                lblMsg.setText(ex.getMessage());
            }
        });

        showPopup(popup, grid, lblMsg, 420, 260);
    }

    //办理返校
    private void openReturnWindow() {
        Stage popup = createPopupStage("办理返校（销假）");
        GridPane grid = createFormGrid();
        TextField tfName = new TextField();
        TextField tfClass = new TextField();
        TextField tfDormId = new TextField();
        Button btnOk = new Button("确认返校");
        Label lblMsg = createErrorLabel("");

        grid.add(new Label("学生姓名："), 0, 0);
        grid.add(tfName, 1, 0);
        grid.add(new Label("所在班级："), 0, 1);
        grid.add(tfClass, 1, 1);
        grid.add(new Label("寝室号："), 0, 2);
        grid.add(tfDormId, 1, 2);
        grid.add(btnOk, 1, 3);

        btnOk.setOnAction(e -> {
            String name = tfName.getText().trim();
            String className = tfClass.getText().trim();
            String dormId = tfDormId.getText().trim();
            if (name.isEmpty() || className.isEmpty() || dormId.isEmpty()) {
                lblMsg.setText("请将所有信息填写完整！");
                return;
            }
            try {
                manager.markReturn(name, className, dormId);
                refreshAllDorms();
                setStatus("【操作成功】" + name + "（" + className + "）已办理返校，状态恢复为在校！", Color.BLUE);
                popup.close();
            } catch (DormException ex) {
                lblMsg.setText(ex.getMessage());
            }
        });

        showPopup(popup, grid, lblMsg, 420, 230);
    }

    //办理退宿
    private void openCheckOutWindow() {
        Stage popup = createPopupStage("办理退宿");
        GridPane grid = createFormGrid();
        TextField tfName = new TextField();
        TextField tfClass = new TextField();
        TextField tfDormId = new TextField();
        Button btnOk = new Button("确认退宿");
        Label lblMsg = createErrorLabel("");

        grid.add(new Label("学生姓名："), 0, 0);
        grid.add(tfName, 1, 0);
        grid.add(new Label("所在班级："), 0, 1);
        grid.add(tfClass, 1, 1);
        grid.add(new Label("寝室号："), 0, 2);
        grid.add(tfDormId, 1, 2);
        grid.add(btnOk, 1, 3);

        btnOk.setOnAction(e -> {
            String name = tfName.getText().trim();
            String className = tfClass.getText().trim();
            String dormId = tfDormId.getText().trim();
            if (name.isEmpty() || className.isEmpty() || dormId.isEmpty()) {
                lblMsg.setText("请将所有信息填写完整！");
                return;
            }
            try {
                manager.checkOut(name, className, dormId);
                refreshAllDorms();
                setStatus("【操作成功】" + name + "（" + className + "）已从 " + dormId + " 寝室退宿！", Color.BLUE);
                popup.close();
            } catch (DormException ex) {
                lblMsg.setText(ex.getMessage());
            }
        });

        showPopup(popup, grid, lblMsg, 420, 230);
    }

    //按姓名查询学生（支持重名）
    private void openSearchWindow() {
        Stage popup = createPopupStage("按姓名查询学生");
        GridPane grid = createFormGrid();
        TextField tfName = new TextField();
        Button btnOk = new Button("查询");
        Label lblMsg = createErrorLabel("");

        grid.add(new Label("学生姓名："), 0, 0);
        grid.add(tfName, 1, 0);
        grid.add(btnOk, 1, 1);

        btnOk.setOnAction(e -> {
            String name = tfName.getText().trim();
            if (name.isEmpty()) {
                lblMsg.setText("请输入学生姓名！");
                return;
            }
            List<Student> matched = manager.searchByName(name);
            StringBuilder sb = new StringBuilder();
            sb.append("================ 按姓名查询结果：【").append(name).append("】 ================\n");
            if (matched.isEmpty()) {
                sb.append("未找到姓名为【").append(name).append("】的学生！\n");
            } else {
                sb.append("共找到 ").append(matched.size()).append(" 条匹配记录：\n");
                sb.append("----------------------------------------------------------\n");
                for (Student s : matched) {
                    sb.append("  ").append(formatPersonInfo(s)).append("\n");
                }
            }
            displayArea.setText(sb.toString());
            setStatus("已完成姓名【" + name + "】的查询，共找到 " + matched.size() + " 条记录。", Color.BLUE);
            popup.close();
        });

        showPopup(popup, grid, lblMsg, 420, 160);
    }

    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.setPrefSize(160, 34);
        return btn;
    }

    private Stage createPopupStage(String title) {
        Stage popup = new Stage();
        popup.setTitle(title);
        popup.setResizable(false);
        return popup;
    }

    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        return grid;
    }

    private Label createErrorLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.RED);
        return label;
    }

    private void showPopup(Stage popup, GridPane grid, Label lblMsg, double width, double height) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.getChildren().addAll(grid, lblMsg);
        popup.setScene(new Scene(box, width, height));
        popup.show();
    }

    private void setStatus(String message, Color color) {
        lblStatus.setText(message);
        lblStatus.setTextFill(color);
    }
}
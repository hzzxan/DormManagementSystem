import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
public class DormManager {
    // 本地文件名
    private static final String DATA_FILE = "students.txt";

    // 寝室号->宿舍
    private HashMap<String, Dorm> dormMap;

    private Admin admin;

    public DormManager() {
        this.dormMap = new HashMap<>();
        this.admin = new Admin("宿管张老师", "admin", "123456");
        // 预设3间宿舍
        initDefaultDorms();
        loadData();
    }

    private void initDefaultDorms() {
        String[] defaultIds = {"101", "102", "103"};
        for (String id : defaultIds) {
            dormMap.putIfAbsent(id, new Dorm(id));
        }
    }

    //管理员登录验证
    public Admin login(String username, String password) throws DormException {
        if (admin.checkLogin(username, password)) {
            return admin;
        }
        throw new DormException("账号或密码错误！");
    }

    //排好序的所有寝室列表
    public List<Dorm> getAllDormsSorted() {
        ArrayList<String> ids = new ArrayList<>(dormMap.keySet());
        Collections.sort(ids);

        ArrayList<Dorm> result = new ArrayList<>();
        for (String id : ids) {
            result.add(dormMap.get(id));
        }
        return result;
    }

    //根据寝室号获取宿舍对象
    public Dorm getDormById(String dormId) throws DormException {
        Dorm dorm = dormMap.get(dormId);
        if (dorm == null) {
            throw new DormException("未找到寝室号为【" + dormId + "】的宿舍！");
        }
        return dorm;
    }

    //办理入住
    public void checkIn(String name, String className, String dormId) throws DormException {
        name = sanitize(name);
        className = sanitize(className);
        dormId = sanitize(dormId);
        // 检查该学生（同姓名+同班级）是否已经在其他寝室入住过
        for (Dorm d : dormMap.values()) {
            if (d.findStudent(name, className) != null) {
                throw new DormException("学生【" + name + "（" + className + "）】已在 "
                        + d.getDormId() + " 寝室入住，请勿重复登记！");
            }
        }
        Dorm dorm = dormMap.get(dormId);
        if (dorm == null) {
            dorm = new Dorm(dormId);
            dormMap.put(dormId, dorm);
        }
        Student student = new Student(name, className, dormId, true, "");
        dorm.addStudent(student);
        saveData();
    }

    //办理暂时离校
    public void markLeave(String name, String className, String dormId, String leaveTime) throws DormException {
        leaveTime = sanitize(leaveTime);
        Student student = locateStudent(name, className, dormId);

        if (!student.isInSchool()) {
            throw new DormException("该学生当前已处于离校状态（离校时间：" + student.getLeaveTime() + "）！");
        }

        student.setInSchool(false);
        student.setLeaveTime(leaveTime);
        saveData();
    }

    //办理返校
    public void markReturn(String name, String className, String dormId) throws DormException {
        Student student = locateStudent(name, className, dormId);

        if (student.isInSchool()) {
            throw new DormException("该学生当前已在校，无需重复办理返校！");
        }
        student.setInSchool(true);
        student.setLeaveTime("");
        saveData();
    }

    //办理退宿
    public void checkOut(String name, String className, String dormId) throws DormException {
        Dorm dorm = getDormById(dormId);
        Student student = dorm.findStudent(name, className);
        if (student == null) {
            throw new DormException("在 " + dormId + " 寝室中未找到【" + name + "（" + className + "）】！");
        }

        dorm.removeStudent(student);
        saveData();
    }

    //按姓名查询学生（返回列表，处理同名同姓的多个学生）
    public List<Student> searchByName(String name) {
        ArrayList<Student> matchedList = new ArrayList<>();
        for (Dorm dorm : getAllDormsSorted()) {
            for (Student s : dorm.getStudents()) {
                if (s.getName().equals(name)) {
                    matchedList.add(s);
                }
            }
        }
        return matchedList;
    }

    //精准定位学生
    private Student locateStudent(String name, String className, String dormId) throws DormException {
        Dorm dorm = getDormById(dormId);
        Student student = dorm.findStudent(name, className);
        if (student == null) {
            throw new DormException("在 " + dormId + " 寝室中未找到【" + name + "（" + className + "）】！");
        }
        return student;
    }

    private String sanitize(String text) {
        return text.replace(",", "，").trim();
    }

    public void saveData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Dorm dorm : getAllDormsSorted()) {
                for (Student s : dorm.getStudents()) {
                    bw.write(s.toFileLine());
                    bw.newLine();
                }
            }
            bw.flush();
        } catch (IOException e) {
            System.out.println("【警告】保存数据到文件失败：" + e.getMessage());
        }
    }

    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            initSampleData();
            saveData();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length == 5) {
                    String name = parts[0];
                    String className = parts[1];
                    String dormId = parts[2];
                    boolean inSchool = Boolean.parseBoolean(parts[3]);
                    String leaveTime = parts[4];
                    dormMap.putIfAbsent(dormId, new Dorm(dormId));
                    Dorm dorm = dormMap.get(dormId);
                    if (!dorm.isFull()) {
                        dorm.getStudents().add(new Student(name, className, dormId, inSchool, leaveTime));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("【警告】读取本地数据文件失败：" + e.getMessage());
        }
    }

    private void initSampleData() {
        dormMap.get("101").getStudents().add(new Student("小1", "计科241", "101", true, ""));
        dormMap.get("101").getStudents().add(new Student("小2", "计科241", "101", false, "2026-12-22 09:30"));
        dormMap.get("101").getStudents().add(new Student("小3", "计科242", "101", true, ""));
        dormMap.get("102").getStudents().add(new Student("小4", "软工241", "102", true, ""));
    }
}
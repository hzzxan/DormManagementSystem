import java.util.ArrayList;
import java.util.List;

//宿舍
public class Dorm {
    //每个宿舍默认容量为 4 人
    public static final int DEFAULT_CAPACITY = 4;

    private String dormId;              // 寝室号
    private ArrayList<Student> students;

    public Dorm(String dormId) {
        this.dormId = dormId;
        this.students = new ArrayList<>();
    }

    public String getDormId() {
        return dormId;
    }

    public List<Student> getStudents() {
        return students;
    }

    // 该寝室总入住人数
    public int getTotalCount() {
        return students.size();
    }

    // 该寝室目前在校人数
    public int getInSchoolCount() {
        int count = 0;
        for (Student s : students) {
            if (s.isInSchool()) {
                count++;
            }
        }
        return count;
    }

    // 剩余空床数
    public int getEmptyBedCount() {
        return DEFAULT_CAPACITY - students.size();
    }

    // 判断是否已经住满 4 人
    public boolean isFull() {
        return students.size() >= DEFAULT_CAPACITY;
    }

    public void addStudent(Student student) throws DormException {
        if (isFull()) {
            throw new DormException("寝室 " + dormId + " 已住满（默认上限 " + DEFAULT_CAPACITY + " 人），无法办理入住！");
        }
        students.add(student);
    }

    //在本宿舍里查找指定学生
    public Student findStudent(String name, String className) {
        for (Student s : students) {
            if (s.getName().equals(name) && s.getClassName().equals(className)) {
                return s;
            }
        }
        return null;
    }

    public void removeStudent(Student student) {
        students.remove(student);
    }
}
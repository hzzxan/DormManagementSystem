public class Student extends Person {
    private String className; // 班级
    private String dormId;    // 寝室号
    private boolean inSchool; // 是否在校
    private String leaveTime; // 离校时间

    public Student(String name, String className, String dormId, boolean inSchool, String leaveTime) {
        super(name);
        this.className = className;
        this.dormId = dormId;
        this.inSchool = inSchool;
        this.leaveTime = (leaveTime == null) ? "" : leaveTime;
    }

    public String getClassName() {
        return className;
    }

    public String getDormId() {
        return dormId;
    }

    public boolean isInSchool() {
        return inSchool;
    }

    public void setInSchool(boolean inSchool) {
        this.inSchool = inSchool;
    }

    public String getLeaveTime() {
        return leaveTime;
    }

    public void setLeaveTime(String leaveTime) {
        this.leaveTime = (leaveTime == null) ? "" : leaveTime;
    }

    @Override
    public String getDisplayInfo() {
        if (inSchool) {
            return "姓名：" + getName()
                    + " | 班级：" + className
                    + " | 寝室号：" + dormId
                    + " | 状态：在校";
        } else {
            return "姓名：" + getName()
                    + " | 班级：" + className
                    + " | 寝室号：" + dormId
                    + " | 状态：离校（离校时间：" + leaveTime + "）";
        }
    }

    //弄成一行文本，便于存入本地文件
    public String toFileLine() {
        return getName() + "," + className + "," + dormId + "," + inSchool + "," + leaveTime;
    }
}
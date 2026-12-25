public class Admin extends Person {
    private String username; // 登录账号
    private String password; // 登录密码

    public Admin(String name, String username, String password) {
        super(name);
        this.username = username;
        this.password = password;
    }

    //判断账号和密码是否正确
    public boolean checkLogin(String inputUser, String inputPass) {
        return this.username.equals(inputUser) && this.password.equals(inputPass);
    }

    @Override
    public String getDisplayInfo() {
        return "【宿管员】姓名：" + getName() + " | 账号：" + username;
    }
}
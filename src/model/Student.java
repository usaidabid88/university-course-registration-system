package model;

public class Student {
    private int studentId;
    private String fullName;
    private String email;
    private Integer departmentId;

    /** Display-only: department name joined from the departments table. */
    private String departmentName;

    public Student() {
    }

    public Student(int studentId, String fullName, String email, Integer departmentId) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.departmentId = departmentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
}

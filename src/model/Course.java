package model;

public class Course {
    private int courseId;
    private String courseCode;
    private String courseName;
    private Integer departmentId;

    /** Display-only: department name joined from the departments table. */
    private String departmentName;

    public Course() {
    }

    public Course(int courseId, String courseCode, String courseName, Integer departmentId) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.departmentId = departmentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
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

    /** Readable label used in combo boxes and lists. */
    @Override
    public String toString() {
        if (courseCode == null && courseName == null) {
            return "";
        }
        return courseCode + " - " + courseName;
    }
}

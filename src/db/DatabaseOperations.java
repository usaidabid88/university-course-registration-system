package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Course;
import model.Department;
import model.Student;

public class DatabaseOperations {

    public boolean addDepartment(String departmentName) {
        String query = "INSERT INTO departments (department_name) VALUES (?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, departmentName);
            int rowsInserted = preparedStatement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.out.println("Error adding department: " + e.getMessage());
            return false;
        }
    }

    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<Department>();
        String query = "SELECT department_id, department_name FROM departments ORDER BY department_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Department department = new Department(
                    resultSet.getInt("department_id"),
                    resultSet.getString("department_name")
                );
                departments.add(department);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching departments: " + e.getMessage());
        }

        return departments;
    }

    public boolean deleteDepartment(int departmentId) {
        String query = "DELETE FROM departments WHERE department_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, departmentId);
            int rowsDeleted = preparedStatement.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting department: " + e.getMessage());
            return false;
        }
    }

    public boolean updateDepartment(int departmentId, String newDepartmentName) {
        String query = "UPDATE departments SET department_name = ? WHERE department_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, newDepartmentName);
            preparedStatement.setInt(2, departmentId);
            int rowsUpdated = preparedStatement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Error updating department: " + e.getMessage());
            return false;
        }
    }

    public boolean addStudent(Student student, String username, String password) {
        String studentQuery = "INSERT INTO students (full_name, email, department_id) VALUES (?, ?, ?)";
        String userQuery = "INSERT INTO users (username, password, student_id) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement studentStatement = connection.prepareStatement(studentQuery, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement userStatement = connection.prepareStatement(userQuery)) {

            // Both inserts succeed together or not at all — otherwise a failed
            // login-account insert would leave an orphaned student row.
            connection.setAutoCommit(false);
            try {
                studentStatement.setString(1, student.getFullName());
                studentStatement.setString(2, student.getEmail());
                if (student.getDepartmentId() == null) {
                    studentStatement.setNull(3, java.sql.Types.INTEGER);
                } else {
                    studentStatement.setInt(3, student.getDepartmentId());
                }

                int studentRows = studentStatement.executeUpdate();
                if (studentRows == 0) {
                    connection.rollback();
                    return false;
                }

                int generatedStudentId = -1;
                ResultSet generatedKeys = studentStatement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    generatedStudentId = generatedKeys.getInt(1);
                }
                generatedKeys.close();

                if (generatedStudentId == -1) {
                    connection.rollback();
                    return false;
                }

                userStatement.setString(1, username);
                userStatement.setString(2, password);
                userStatement.setInt(3, generatedStudentId);

                int userRows = userStatement.executeUpdate();
                if (userRows == 0) {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;
            } catch (SQLException insertError) {
                connection.rollback();
                throw insertError;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<Student>();
        String query =
            "SELECT s.student_id, s.full_name, s.email, s.department_id, d.department_name " +
            "FROM students s LEFT JOIN departments d ON s.department_id = d.department_id " +
            "ORDER BY s.student_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Integer departmentId = null;
                int dbDepartmentId = resultSet.getInt("department_id");
                if (!resultSet.wasNull()) {
                    departmentId = dbDepartmentId;
                }

                Student student = new Student(
                    resultSet.getInt("student_id"),
                    resultSet.getString("full_name"),
                    resultSet.getString("email"),
                    departmentId
                );
                student.setDepartmentName(resultSet.getString("department_name"));
                students.add(student);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching students: " + e.getMessage());
        }

        return students;
    }

    public boolean deleteStudent(int studentId) {
        String query = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, studentId);
            int rowsDeleted = preparedStatement.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        String query = "UPDATE students SET full_name = ?, email = ?, department_id = ? WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, student.getFullName());
            preparedStatement.setString(2, student.getEmail());
            if (student.getDepartmentId() == null) {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            } else {
                preparedStatement.setInt(3, student.getDepartmentId());
            }
            preparedStatement.setInt(4, student.getStudentId());

            int rowsUpdated = preparedStatement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    public boolean addCourse(Course course) {
        String query = "INSERT INTO courses (course_code, course_name, department_id) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, course.getCourseCode());
            preparedStatement.setString(2, course.getCourseName());
            if (course.getDepartmentId() == null) {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            } else {
                preparedStatement.setInt(3, course.getDepartmentId());
            }

            int rowsInserted = preparedStatement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.out.println("Error adding course: " + e.getMessage());
            return false;
        }
    }

    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<Course>();
        String query =
            "SELECT c.course_id, c.course_code, c.course_name, c.department_id, d.department_name " +
            "FROM courses c LEFT JOIN departments d ON c.department_id = d.department_id " +
            "ORDER BY c.course_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Integer departmentId = null;
                int dbDepartmentId = resultSet.getInt("department_id");
                if (!resultSet.wasNull()) {
                    departmentId = dbDepartmentId;
                }

                Course course = new Course(
                    resultSet.getInt("course_id"),
                    resultSet.getString("course_code"),
                    resultSet.getString("course_name"),
                    departmentId
                );
                course.setDepartmentName(resultSet.getString("department_name"));
                courses.add(course);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching courses: " + e.getMessage());
        }

        return courses;
    }

    public boolean deleteCourse(int courseId) {
        String query = "DELETE FROM courses WHERE course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, courseId);
            int rowsDeleted = preparedStatement.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting course: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCourse(Course course) {
        String query = "UPDATE courses SET course_code = ?, course_name = ?, department_id = ? WHERE course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, course.getCourseCode());
            preparedStatement.setString(2, course.getCourseName());
            if (course.getDepartmentId() == null) {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            } else {
                preparedStatement.setInt(3, course.getDepartmentId());
            }
            preparedStatement.setInt(4, course.getCourseId());

            int rowsUpdated = preparedStatement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Error updating course: " + e.getMessage());
            return false;
        }
    }

    public int authenticateStudent(String username, String password) {
        String query = "SELECT student_id FROM users WHERE username = ? AND password = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int studentId = resultSet.getInt("student_id");
                resultSet.close();
                return studentId;
            }
            resultSet.close();
        } catch (SQLException e) {
            System.out.println("Error during login: " + e.getMessage());
        }

        return -1;
    }

    /** Returns the admin id on success, or -1 when the credentials do not match. */
    public int authenticateAdmin(String username, String password) {
        String query = "SELECT admin_id FROM admins WHERE username = ? AND password = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int adminId = resultSet.getInt("admin_id");
                resultSet.close();
                return adminId;
            }
            resultSet.close();
        } catch (SQLException e) {
            System.out.println("Error during admin login: " + e.getMessage());
        }

        return -1;
    }

    public String enrollStudentInCourse(int studentId, int courseId) {
        if (!studentExists(studentId)) {
            return "Student does not exist.";
        }

        if (!courseExists(courseId)) {
            return "Course does not exist.";
        }

        if (isAlreadyEnrolled(studentId, courseId)) {
            return "Student is already enrolled in this course.";
        }

        String insertQuery = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {

            preparedStatement.setInt(1, studentId);
            preparedStatement.setInt(2, courseId);
            int rowsInserted = preparedStatement.executeUpdate();

            if (rowsInserted > 0) {
                return "Enrollment successful.";
            }
            return "Enrollment failed.";
        } catch (SQLException e) {
            return "Error during enrollment: " + e.getMessage();
        }
    }

    public List<Course> getEnrolledCoursesByStudent(int studentId) {
        List<Course> courses = new ArrayList<Course>();
        String query =
            "SELECT c.course_id, c.course_code, c.course_name, c.department_id, d.department_name " +
            "FROM enrollments e " +
            "JOIN courses c ON e.course_id = c.course_id " +
            "LEFT JOIN departments d ON c.department_id = d.department_id " +
            "WHERE e.student_id = ? " +
            "ORDER BY c.course_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, studentId);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Integer departmentId = null;
                int dbDepartmentId = resultSet.getInt("department_id");
                if (!resultSet.wasNull()) {
                    departmentId = dbDepartmentId;
                }

                Course course = new Course(
                    resultSet.getInt("course_id"),
                    resultSet.getString("course_code"),
                    resultSet.getString("course_name"),
                    departmentId
                );
                course.setDepartmentName(resultSet.getString("department_name"));
                courses.add(course);
            }
            resultSet.close();
        } catch (SQLException e) {
            System.out.println("Error fetching enrolled courses: " + e.getMessage());
        }

        return courses;
    }

    public List<Course> searchCourses(String keyword) {
        List<Course> courses = new ArrayList<Course>();
        String query =
            "SELECT c.course_id, c.course_code, c.course_name, c.department_id, d.department_name " +
            "FROM courses c LEFT JOIN departments d ON c.department_id = d.department_id " +
            "WHERE c.course_code LIKE ? OR c.course_name LIKE ? " +
            "ORDER BY c.course_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            String searchKeyword = "%" + keyword + "%";
            preparedStatement.setString(1, searchKeyword);
            preparedStatement.setString(2, searchKeyword);

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Integer departmentId = null;
                int dbDepartmentId = resultSet.getInt("department_id");
                if (!resultSet.wasNull()) {
                    departmentId = dbDepartmentId;
                }

                Course course = new Course(
                    resultSet.getInt("course_id"),
                    resultSet.getString("course_code"),
                    resultSet.getString("course_name"),
                    departmentId
                );
                course.setDepartmentName(resultSet.getString("department_name"));
                courses.add(course);
            }
            resultSet.close();
        } catch (SQLException e) {
            System.out.println("Error searching courses: " + e.getMessage());
        }

        return courses;
    }

    public boolean dropEnrollment(int studentId, int courseId) {
        String query = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, studentId);
            preparedStatement.setInt(2, courseId);
            int rowsDeleted = preparedStatement.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Error dropping enrollment: " + e.getMessage());
            return false;
        }
    }

    public int getStudentCount() {
        return countRows("SELECT COUNT(*) FROM students");
    }

    public int getCourseCount() {
        return countRows("SELECT COUNT(*) FROM courses");
    }

    public int getDepartmentCount() {
        return countRows("SELECT COUNT(*) FROM departments");
    }

    public int getEnrollmentCount() {
        return countRows("SELECT COUNT(*) FROM enrollments");
    }

    private int countRows(String query) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error counting rows: " + e.getMessage());
        }
        return 0;
    }

    private boolean studentExists(int studentId) {
        String query = "SELECT student_id FROM students WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, studentId);
            ResultSet resultSet = preparedStatement.executeQuery();
            boolean exists = resultSet.next();
            resultSet.close();
            return exists;
        } catch (SQLException e) {
            System.out.println("Error checking student: " + e.getMessage());
            return false;
        }
    }

    private boolean courseExists(int courseId) {
        String query = "SELECT course_id FROM courses WHERE course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, courseId);
            ResultSet resultSet = preparedStatement.executeQuery();
            boolean exists = resultSet.next();
            resultSet.close();
            return exists;
        } catch (SQLException e) {
            System.out.println("Error checking course: " + e.getMessage());
            return false;
        }
    }

    private boolean isAlreadyEnrolled(int studentId, int courseId) {
        String query = "SELECT enrollment_id FROM enrollments WHERE student_id = ? AND course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, studentId);
            preparedStatement.setInt(2, courseId);
            ResultSet resultSet = preparedStatement.executeQuery();
            boolean enrolled = resultSet.next();
            resultSet.close();
            return enrolled;
        } catch (SQLException e) {
            System.out.println("Error checking enrollment: " + e.getMessage());
            return false;
        }
    }
}

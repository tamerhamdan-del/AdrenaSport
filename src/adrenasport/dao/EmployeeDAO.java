package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.EmployeeRecord;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public EmployeeDAO() {
        DatabaseSchema.ensureCoreSchema();
        createTablesIfNeeded();
    }

    public List<EmployeeRecord> findEmployees(String searchType, String searchValue,
                                              String gender, String positionFilter,
                                              String sortField, String sortOrder,
                                              String sortPosition) {
        List<EmployeeRecord> employees = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT u.user_id, u.first_name, u.last_name, u.email, u.password,
                   COALESCE(u.phone, '') AS phone,
                   COALESCE(u.gender, '') AS gender,
                   u.birth_date,
                   COALESCE(TIMESTAMPDIFF(YEAR, u.birth_date, CURDATE()), 0) AS age,
                   COALESCE(ep.position, 'Employee') AS position,
                   COALESCE(ep.salary, 0) AS salary,
                   COALESCE(ep.hire_date, CURRENT_DATE) AS hire_date
            FROM Users u
            LEFT JOIN Employee_Profiles ep ON ep.user_id = u.user_id
            WHERE LOWER(u.role) = 'employee'
            """);

        if (hasText(searchValue)) {
            String search = searchValue.trim();
            if ("ID".equalsIgnoreCase(searchType) || "Employee ID".equalsIgnoreCase(searchType)) {
                sql.append(" AND CAST(u.user_id AS CHAR) LIKE ? ");
                params.add("%" + search + "%");
            } else if ("Email".equalsIgnoreCase(searchType)) {
                sql.append(" AND LOWER(u.email) LIKE ? ");
                params.add("%" + search.toLowerCase() + "%");
            } else if ("Phone Number".equalsIgnoreCase(searchType) || "Phone".equalsIgnoreCase(searchType)) {
                sql.append(" AND COALESCE(u.phone, '') LIKE ? ");
                params.add("%" + search + "%");
            } else {
                sql.append("""
                    AND LOWER(CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, ''))) LIKE ?
                    """);
                params.add("%" + search.toLowerCase() + "%");
            }
        }

        if (hasText(gender) && !"All Genders".equalsIgnoreCase(gender)) {
            sql.append(" AND u.gender = ? ");
            params.add(gender);
        }

        if (hasText(positionFilter) && !"All Positions".equalsIgnoreCase(positionFilter)) {
            sql.append(" AND COALESCE(ep.position, 'Employee') = ? ");
            params.add(positionFilter);
        }

        if (hasText(sortPosition) && !"All Positions".equalsIgnoreCase(sortPosition)) {
            sql.append(" AND COALESCE(ep.position, 'Employee') = ? ");
            params.add(sortPosition);
        }

        sql.append(" ORDER BY ").append(sortColumn(sortField)).append(" ");
        sql.append("Descending".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(readEmployee(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find employees error: " + e.getMessage());
        }

        return employees;
    }

    public boolean addEmployee(EmployeeRecord employee) {
        if (emailExists(employee.getEmail(), 0)) {
            return false;
        }

        String sql = hasColumn("users", "status")
                ? """
                  INSERT INTO Users
                      (first_name, last_name, email, password, phone, role, gender, birth_date, balance, status)
                  VALUES (?, ?, ?, ?, ?, 'Employee', ?, ?, 0, 'active')
                  """
                : """
                  INSERT INTO Users
                      (first_name, last_name, email, password, phone, role, gender, birth_date, balance)
                  VALUES (?, ?, ?, ?, ?, 'Employee', ?, ?, 0)
                  """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            int userId;

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, employee.getFirstName());
                ps.setString(2, employee.getLastName());
                ps.setString(3, employee.getEmail());
                ps.setString(4, employee.getPassword());
                ps.setString(5, employee.getPhone());
                ps.setString(6, employee.getGender());
                setDate(ps, 7, employee.getBirthDate());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        con.rollback();
                        return false;
                    }
                    userId = keys.getInt(1);
                }
            }

            upsertProfile(con, userId, employee.getPosition(), employee.getSalary(), employee.getHireDate());
            con.commit();
            return true;
        } catch (SQLException e) {
            System.out.println("Add employee error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateEmployee(EmployeeRecord employee) {
        if (emailExists(employee.getEmail(), employee.getEmployeeId())) {
            return false;
        }

        String sql = """
            UPDATE Users
            SET first_name = ?, last_name = ?, email = ?, password = ?,
                phone = ?, gender = ?, birth_date = ?
            WHERE user_id = ? AND LOWER(role) = 'employee'
            """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, employee.getFirstName());
                ps.setString(2, employee.getLastName());
                ps.setString(3, employee.getEmail());
                ps.setString(4, employee.getPassword());
                ps.setString(5, employee.getPhone());
                ps.setString(6, employee.getGender());
                setDate(ps, 7, employee.getBirthDate());
                ps.setInt(8, employee.getEmployeeId());
                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            upsertProfile(con, employee.getEmployeeId(), employee.getPosition(),
                    employee.getSalary(), employee.getHireDate());
            con.commit();
            return true;
        } catch (SQLException e) {
            System.out.println("Update employee error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEmployee(int employeeId) {
        String sql = "DELETE FROM Users WHERE user_id = ? AND LOWER(role) = 'employee'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Delete employee error: " + e.getMessage());
            return false;
        }
    }

    public List<String> findPositions() {
        List<String> positions = new ArrayList<>();
        String sql = """
            SELECT DISTINCT position
            FROM (
                SELECT COALESCE(ep.position, 'Employee') AS position
                FROM Users u
                LEFT JOIN Employee_Profiles ep ON ep.user_id = u.user_id
                WHERE LOWER(u.role) = 'employee'
            ) positions
            ORDER BY position
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                positions.add(rs.getString(1));
            }
        } catch (SQLException e) {
            System.out.println("Find positions error: " + e.getMessage());
        }

        return positions;
    }

    private void createTablesIfNeeded() {
        String sql = """
            CREATE TABLE IF NOT EXISTS Employee_Profiles (
                user_id INT PRIMARY KEY,
                position VARCHAR(80) NOT NULL DEFAULT 'Employee',
                salary DECIMAL(10,2) NOT NULL DEFAULT 0,
                hire_date DATE NOT NULL DEFAULT (CURRENT_DATE)
            )
            """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            st.execute(sql);
        } catch (SQLException e) {
            System.out.println("Create employee tables error: " + e.getMessage());
        }
    }

    private EmployeeRecord readEmployee(ResultSet rs) throws SQLException {
        EmployeeRecord employee = new EmployeeRecord();
        employee.setEmployeeId(rs.getInt("user_id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPassword(rs.getString("password"));
        employee.setPhone(rs.getString("phone"));
        employee.setGender(rs.getString("gender"));
        Date birth = rs.getDate("birth_date");
        employee.setBirthDate(birth == null ? "" : String.valueOf(birth));
        employee.setAge(rs.getInt("age"));
        employee.setPosition(rs.getString("position"));
        employee.setSalary(rs.getDouble("salary"));
        Date hire = rs.getDate("hire_date");
        employee.setHireDate(hire == null ? "" : String.valueOf(hire));
        return employee;
    }

    private void upsertProfile(Connection con, int userId, String position, double salary,
                               String hireDate) throws SQLException {
        String sql = """
            INSERT INTO Employee_Profiles (user_id, position, salary, hire_date)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE position = VALUES(position),
                                    salary = VALUES(salary),
                                    hire_date = VALUES(hire_date)
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, hasText(position) ? position : "Employee");
            ps.setDouble(3, salary);
            setDate(ps, 4, hasText(hireDate) ? hireDate : String.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();
        }
    }

    private boolean emailExists(String email, int ignoreUserId) {
        String sql = "SELECT 1 FROM Users WHERE LOWER(email) = LOWER(?) AND user_id <> ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setInt(2, ignoreUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Employee email check error: " + e.getMessage());
            return true;
        }
    }

    private boolean hasColumn(String tableName, String columnName) {
        String sql = """
            SELECT 1
            FROM information_schema.columns
            WHERE table_schema = DATABASE() AND LOWER(table_name) = LOWER(?) AND LOWER(column_name) = LOWER(?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private void setDate(PreparedStatement ps, int index, String value) throws SQLException {
        if (!hasText(value)) {
            ps.setDate(index, null);
            return;
        }

        ps.setDate(index, Date.valueOf(value));
    }

    private String sortColumn(String sortBy) {
        if ("Full Name".equalsIgnoreCase(sortBy) || "Name".equalsIgnoreCase(sortBy)) {
            return "LOWER(CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')))";
        }
        if ("Age".equalsIgnoreCase(sortBy)) {
            return "COALESCE(TIMESTAMPDIFF(YEAR, u.birth_date, CURDATE()), 0)";
        }
        if ("Email".equalsIgnoreCase(sortBy)) {
            return "LOWER(u.email)";
        }
        if ("Phone".equalsIgnoreCase(sortBy) || "Phone Number".equalsIgnoreCase(sortBy)) {
            return "u.phone";
        }
        if ("Gender".equalsIgnoreCase(sortBy)) {
            return "u.gender";
        }
        if ("Position".equalsIgnoreCase(sortBy)) {
            return "ep.position";
        }
        if ("Salary".equalsIgnoreCase(sortBy)) {
            return "ep.salary";
        }
        if ("Date".equalsIgnoreCase(sortBy)) {
            return "ep.hire_date";
        }
        return "u.user_id";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}


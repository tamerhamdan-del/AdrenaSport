package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.EmployeeRecord;
import adrenasport.model.JobApplication;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JobApplicationDAO {

    public JobApplicationDAO() {
        DatabaseSchema.ensureCoreSchema();
        createTableIfNeeded();
    }

    public boolean submitApplication(JobApplication application) {
        String sql = """
            INSERT INTO Job_Applications
                (full_name, email, phone, position, experience)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, application.getFullName());
            ps.setString(2, application.getEmail());
            ps.setString(3, application.getPhone());
            ps.setString(4, application.getPosition());
            ps.setString(5, application.getExperience());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Submit job application error: " + e.getMessage());
            return false;
        }
    }

    public List<JobApplication> findAll() {
        return findApplications("Applicant Name", "", "All Status", "", "",
                "Date Applied", "Descending");
    }

    public List<JobApplication> findApplications(String searchType, String search,
                                                 String status, String fromDate,
                                                 String toDate, String sortField,
                                                 String sortOrder) {
        List<JobApplication> applications = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT application_id, full_name, email, phone, position, experience,
                   status, submitted_at, reviewed_at
            FROM Job_Applications
            WHERE 1 = 1
            """);

        if (hasText(search)) {
            String value = "%" + search.trim().toLowerCase() + "%";
            if ("ID".equalsIgnoreCase(searchType)) {
                sql.append(" AND CAST(application_id AS CHAR) LIKE ? ");
                params.add("%" + search.trim() + "%");
            } else if ("Email".equalsIgnoreCase(searchType)) {
                sql.append(" AND LOWER(email) LIKE ? ");
                params.add(value);
            } else if ("Phone".equalsIgnoreCase(searchType)) {
                sql.append(" AND COALESCE(phone, '') LIKE ? ");
                params.add("%" + search.trim() + "%");
            } else if ("Position".equalsIgnoreCase(searchType)) {
                sql.append(" AND LOWER(position) LIKE ? ");
                params.add(value);
            } else {
                sql.append(" AND LOWER(full_name) LIKE ? ");
                params.add(value);
            }
        }

        if (hasText(status) && !"All Status".equalsIgnoreCase(status)) {
            sql.append(" AND LOWER(status) = LOWER(?) ");
            params.add(status);
        }

        LocalDate from = parseDate(fromDate);
        LocalDate to = parseDate(toDate);
        if (from != null) {
            sql.append(" AND submitted_at >= ? ");
            params.add(Timestamp.valueOf(from.atStartOfDay()));
        }
        if (to != null) {
            sql.append(" AND submitted_at < ? ");
            params.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        }

        sql.append(" ORDER BY ")
                .append(sortColumn(sortField))
                .append("Ascending".equalsIgnoreCase(sortOrder) ? " ASC" : " DESC")
                .append(", application_id DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(readApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Load job applications error: " + e.getMessage());
        }

        return applications;
    }

    public Map<String, Integer> getStatusCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Total", 0);
        counts.put("Pending", 0);
        counts.put("Accepted", 0);
        counts.put("Rejected", 0);

        String sql = """
            SELECT COALESCE(status, 'Pending') AS status, COUNT(*) AS total
            FROM Job_Applications
            GROUP BY COALESCE(status, 'Pending')
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int all = 0;
            while (rs.next()) {
                String status = normalizeStatus(rs.getString("status"));
                int total = rs.getInt("total");
                all += total;
                if (counts.containsKey(status)) {
                    counts.put(status, counts.get(status) + total);
                }
            }
            counts.put("Total", all);
        } catch (SQLException e) {
            System.out.println("Job application stats error: " + e.getMessage());
        }

        return counts;
    }

    public boolean updateStatus(int applicationId, String status) {
        String sql = """
            UPDATE Job_Applications
            SET status = ?, reviewed_at = CURRENT_TIMESTAMP
            WHERE application_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Update job application status error: " + e.getMessage());
            return false;
        }
    }

    public String acceptApplication(int applicationId) {
        JobApplication application = findById(applicationId);
        if (application == null) {
            return "Application was not found.";
        }
        if ("Accepted".equalsIgnoreCase(application.getStatus())) {
            return null;
        }

        String[] name = splitName(application.getFullName());
        EmployeeRecord employee = new EmployeeRecord();
        employee.setFirstName(name[0]);
        employee.setLastName(name[1]);
        employee.setEmail(application.getEmail());
        employee.setPassword("123456");
        employee.setPhone(application.getPhone());
        employee.setGender("Other");
        employee.setBirthDate("2000-01-01");
        employee.setPosition(hasText(application.getPosition()) ? application.getPosition() : "Employee");
        employee.setSalary(defaultSalary(application.getPosition()));
        employee.setHireDate(String.valueOf(LocalDate.now()));

        EmployeeDAO employeeDAO = new EmployeeDAO();
        if (!employeeDAO.addEmployee(employee)) {
            return "Could not add applicant to employees. The email may already exist.";
        }

        return updateStatus(applicationId, "Accepted")
                ? null
                : "Employee was added, but application status could not be updated.";
    }

    public JobApplication findById(int applicationId) {
        String sql = """
            SELECT application_id, full_name, email, phone, position, experience,
                   status, submitted_at, reviewed_at
            FROM Job_Applications
            WHERE application_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readApplication(rs) : null;
            }
        } catch (SQLException e) {
            System.out.println("Find job application error: " + e.getMessage());
            return null;
        }
    }

    private void createTableIfNeeded() {
        String sql = """
            CREATE TABLE IF NOT EXISTS Job_Applications (
                application_id INT PRIMARY KEY AUTO_INCREMENT,
                full_name VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL,
                phone VARCHAR(20),
                position VARCHAR(80) NOT NULL,
                experience TEXT,
                status VARCHAR(20) NOT NULL DEFAULT 'Pending',
                submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                reviewed_at TIMESTAMP
            )
            """;

        try (Connection con = DBConnection.getConnection();
             Statement statement = con.createStatement()) {

            statement.execute(sql);
        } catch (SQLException e) {
            System.out.println("Create job applications table error: " + e.getMessage());
        }
    }

    private JobApplication readApplication(ResultSet rs) throws SQLException {
        JobApplication application = new JobApplication();
        application.setApplicationId(rs.getInt("application_id"));
        application.setFullName(rs.getString("full_name"));
        application.setEmail(rs.getString("email"));
        application.setPhone(rs.getString("phone"));
        application.setPosition(rs.getString("position"));
        application.setExperience(rs.getString("experience"));
        application.setStatus(normalizeStatus(rs.getString("status")));
        application.setSubmittedAt(rs.getTimestamp("submitted_at"));
        application.setReviewedAt(rs.getTimestamp("reviewed_at"));
        return application;
    }

    private String sortColumn(String sortField) {
        if ("Applicant Name".equalsIgnoreCase(sortField)) {
            return "LOWER(full_name)";
        }
        if ("Status".equalsIgnoreCase(sortField)) {
            return "LOWER(status)";
        }
        if ("Position".equalsIgnoreCase(sortField)) {
            return "LOWER(position)";
        }
        if ("ID".equalsIgnoreCase(sortField)) {
            return "application_id";
        }
        return "submitted_at";
    }

    private LocalDate parseDate(String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return Date.valueOf(value.trim()).toLocalDate();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String normalizeStatus(String status) {
        if (!hasText(status)) {
            return "Pending";
        }
        if ("Approved".equalsIgnoreCase(status)) {
            return "Accepted";
        }
        return status.trim();
    }

    private String[] splitName(String fullName) {
        String value = hasText(fullName) ? fullName.trim().replaceAll("\\s+", " ") : "New Employee";
        int space = value.indexOf(' ');
        if (space < 0) {
            return new String[]{value, "Employee"};
        }
        return new String[]{value.substring(0, space), value.substring(space + 1)};
    }

    private double defaultSalary(String position) {
        if (!hasText(position)) {
            return 900.0;
        }
        String normalized = position.toLowerCase();
        if (normalized.contains("manager")) {
            return 1400.0;
        }
        if (normalized.contains("cashier")) {
            return 1100.0;
        }
        if (normalized.contains("sales")) {
            return 1000.0;
        }
        if (normalized.contains("inventory") || normalized.contains("warehouse")) {
            return 950.0;
        }
        return 900.0;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}


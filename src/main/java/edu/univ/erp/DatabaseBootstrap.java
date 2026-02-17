package edu.univ.erp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseBootstrap {

    private static final String MYSQL_HOST = "localhost";
    private static final int    MYSQL_PORT = 3306;

    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "root";  // your password

    // Same hash as used for user "PragmaKar" in your current DB i.e pragma
    private static final String DEFAULT_PW_HASH =
            "$2a$10$Bcqk9Ji0az.7RpCcZnU9UOPGlpOHXqg/Y2EnXX1qqmkt1CT6Deagm";

    public static void main(String[] args) {
        String url = "jdbc:mysql://" + MYSQL_HOST + ":" + MYSQL_PORT
                + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        System.out.println("Connecting to MySQL: " + url);

        try (Connection conn = DriverManager.getConnection(url, MYSQL_USER, MYSQL_PASSWORD);
             Statement st = conn.createStatement()) {

            conn.setAutoCommit(false);
            try {
                createDatabases(st);
                createAuthSchema(st);
                createErpSchema(st);
                insertSeedData(st);

                conn.commit();
                System.out.println("Bootstrap completed successfully.");

            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }

        } catch (Exception e) {
            System.err.println("Bootstrap FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createDatabases(Statement st) throws SQLException {
        st.executeUpdate("CREATE DATABASE IF NOT EXISTS auth_db");
        st.executeUpdate("CREATE DATABASE IF NOT EXISTS erp_db");
        System.out.println("Databases auth_db and erp_db ensured.");
    }

    private static void createAuthSchema(Statement st) throws SQLException {
        st.executeUpdate("USE auth_db");

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "  user_id       BIGINT NOT NULL AUTO_INCREMENT," +
                        "  username      VARCHAR(50) NOT NULL," +
                        "  password_hash VARCHAR(255) NOT NULL," +
                        "  role          VARCHAR(20) NOT NULL," +
                        "  status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'," +
                        "  PRIMARY KEY (user_id)," +
                        "  UNIQUE KEY uk_users_username (username)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        System.out.println("auth_db.users ensured.");
    }

    private static void createErpSchema(Statement st) throws SQLException {
        st.executeUpdate("USE erp_db");

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS courses (" +
                        "  code                  VARCHAR(20) NOT NULL," +
                        "  title                 VARCHAR(200) NOT NULL," +
                        "  credits               INT NOT NULL," +
                        "  registration_deadline DATE NULL," +
                        "  drop_deadline         DATE NULL," +
                        "  PRIMARY KEY (code)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "  student_id BIGINT NOT NULL AUTO_INCREMENT," +
                        "  user_id    BIGINT NOT NULL," +
                        "  roll_no    VARCHAR(50) NOT NULL," +
                        "  program    VARCHAR(100) NOT NULL," +
                        "  year       INT NOT NULL," +
                        "  PRIMARY KEY (student_id)," +
                        "  UNIQUE KEY uk_students_user (user_id)," +
                        "  CONSTRAINT fk_students_user " +
                        "    FOREIGN KEY (user_id) REFERENCES auth_db.users(user_id)" +
                        "    ON DELETE CASCADE" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS instructors (" +
                        "  instructor_id BIGINT NOT NULL AUTO_INCREMENT," +
                        "  user_id       BIGINT NOT NULL," +
                        "  department    VARCHAR(100)," +
                        "  first_name    VARCHAR(100)," +
                        "  last_name     VARCHAR(100)," +
                        "  PRIMARY KEY (instructor_id)," +
                        "  UNIQUE KEY uk_instructors_user (user_id)," +
                        "  CONSTRAINT fk_instructors_user " +
                        "    FOREIGN KEY (user_id) REFERENCES auth_db.users(user_id)" +
                        "    ON DELETE CASCADE" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS SECTIONS (" +
                        "  section_id    VARCHAR(20) NOT NULL," +
                        "  course_code   VARCHAR(20) NOT NULL," +
                        "  instructor_id BIGINT NULL," +
                        "  day_time      VARCHAR(100) NOT NULL," +
                        "  room          VARCHAR(20) NOT NULL," +
                        "  capacity      INT NOT NULL," +
                        "  semester      VARCHAR(20) NOT NULL," +
                        "  year          INT NOT NULL," +
                        "  PRIMARY KEY (section_id)," +
                        "  CONSTRAINT fk_sections_course " +
                        "    FOREIGN KEY (course_code) REFERENCES courses(code)," +
                        "  CONSTRAINT fk_sections_instructor " +
                        "    FOREIGN KEY (instructor_id) REFERENCES instructors(instructor_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS enrollments (" +
                        "  enrollment_id BIGINT NOT NULL AUTO_INCREMENT," +
                        "  student_id    BIGINT NOT NULL," +
                        "  section_id    VARCHAR(20) NOT NULL," +
                        "  status        VARCHAR(20) NOT NULL," +
                        "  PRIMARY KEY (enrollment_id)," +
                        "  CONSTRAINT fk_enrollments_student " +
                        "    FOREIGN KEY (student_id) REFERENCES students(student_id)," +
                        "  CONSTRAINT fk_enrollments_section " +
                        "    FOREIGN KEY (section_id) REFERENCES SECTIONS(section_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS grades (" +
                        "  grade_id      BIGINT NOT NULL AUTO_INCREMENT," +
                        "  enrollment_id BIGINT NOT NULL," +
                        "  component     VARCHAR(50) NOT NULL," +
                        "  score         INT NULL," +
                        "  final_grade   VARCHAR(5) NULL," +
                        "  PRIMARY KEY (grade_id)," +
                        "  CONSTRAINT fk_grades_enrollment " +
                        "    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS settings (" +
                        "  setting_key   VARCHAR(100) NOT NULL," +
                        "  setting_value VARCHAR(255)," +
                        "  PRIMARY KEY (setting_key)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        );

        System.out.println("erp_db tables ensured.");
    }

    private static void insertSeedData(Statement st) throws SQLException {
        st.executeUpdate("USE auth_db");

        st.executeUpdate(
                "INSERT IGNORE INTO users (user_id, username, password_hash, role, status) VALUES " +
                        " (1, 'admin1', '" + DEFAULT_PW_HASH + "', 'ADMIN', 'ACTIVE')"
        );

        st.executeUpdate(
                "INSERT IGNORE INTO users (user_id, username, password_hash, role, status) VALUES " +
                        " (2, 'student1', '" + DEFAULT_PW_HASH + "', 'STUDENT', 'ACTIVE')," +
                        " (3, 'instructor1', '" + DEFAULT_PW_HASH + "', 'INSTRUCTOR', 'ACTIVE')"
        );

        System.out.println("Seed auth users inserted (if missing).");

        st.executeUpdate("USE erp_db");

        st.executeUpdate(
                "INSERT IGNORE INTO courses (code, title, credits, registration_deadline, drop_deadline) VALUES " +
                        " ('COM101', 'COM', 4,  '2025-11-24', '2025-11-22')," +
                        " ('CSE101', 'IP', 4, NULL, NULL)," +
                        " ('CSE111', 'ML', 4, '2025-11-27', '2025-11-28')," +
                        " ('CSE121', 'OS', 4, '2025-11-26', '2025-11-27')," +
                        " ('ECE111', 'DC', 4, NULL, NULL)," +
                        " ('ECE250', 'SNS', 4, NULL, NULL)," +
                        " ('ELD',    'ELD', 4, NULL, NULL)," +
                        " ('MTH100', 'LA', 4, NULL, NULL)," +
                        " ('MTH300', 'M4', 4, '2025-11-28', '2025-11-26')," +
                        " ('PT123',  'PT', 10, NULL, NULL)"
        );

        st.executeUpdate(
                "INSERT IGNORE INTO students (student_id, user_id, roll_no, program, year) VALUES " +
                        " (1, 2, 'BTECH-CS-001', 'B.Tech Computer Science', 1)"
        );

        st.executeUpdate(
                "INSERT IGNORE INTO instructors (instructor_id, user_id, department, first_name, last_name) VALUES " +
                        " (10, 3, 'Computer Science', 'Instructor', 'One')"
        );

        st.executeUpdate(
                "INSERT IGNORE INTO SECTIONS " +
                        "(section_id, course_code, instructor_id, day_time, room, capacity, semester, year) VALUES " +
                        " ('COM_A', 'COM101', 12, 'Wed / 13-16', '101', 300, '1', 2025)"
        );

        st.executeUpdate(
                "INSERT IGNORE INTO settings (setting_key, setting_value) VALUES " +
                        " ('registration_deadline', '2025-12-31T23:59:59')," +
                        " ('drop_deadline',        '2026-01-15T23:59:59')," +
                        " ('maintenance',          'OFF')," +
                        " ('maintenance_on',       'false')," +
                        " ('maintenance_banner',   'The system is currently under maintenance. Please try again later.')"
        );

        System.out.println("Seed ERP data inserted (if missing).");
    }
}

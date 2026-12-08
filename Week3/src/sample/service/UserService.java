
package sample.service;

import sample.database.DBConnection;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Base64;
import java.util.Locale;

public class UserService {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    // =========================================================
    // CHECK LOGIN
    // =========================================================

    public boolean isAuthorized(String userName, String password) {

        String sql =
                "SELECT password_hash FROM Users WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, userName.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String savedPasswordHash =
                            rs.getString("password_hash");

                    return verifyPassword(password, savedPasswordHash);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // CHECK IF USERNAME EXISTS
    // =========================================================

    public boolean userNameExists(String userName) {

        String sql =
                "SELECT id FROM Users WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, userName.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = stmt.executeQuery()) {

                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // REGISTER NEW USER
    // =========================================================

    public synchronized boolean registerNewUser(
            String userName,
            String password) {

        String sql =
                "INSERT INTO Users (username, password_hash) VALUES (?, ?)";

        try {

            String normalizedUserName =
                    userName.trim().toLowerCase(Locale.ROOT);

            String hashedPassword = hashPassword(password);

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement stmt = con.prepareStatement(sql)) {

                stmt.setString(1, normalizedUserName);
                stmt.setString(2, hashedPassword);

                stmt.executeUpdate();

                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            // Username already exists
            return false;

        } catch (SQLException | GeneralSecurityException e) {

            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // CHANGE PASSWORD
    // =========================================================

    public synchronized boolean changePassword(
            String userName,
            String oldPassword,
            String newPassword) {

        String selectSql =
                "SELECT password_hash FROM Users " +
                        "WHERE username = ? FOR UPDATE";

        String updateSql =
                "UPDATE Users SET password_hash = ? WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String savedPasswordHash;

                // Get current password hash and lock user row
                try (PreparedStatement select =
                             con.prepareStatement(selectSql)) {

                    select.setString(
                            1,
                            userName.trim().toLowerCase(Locale.ROOT)
                    );

                    try (ResultSet rs = select.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        savedPasswordHash =
                                rs.getString("password_hash");
                    }
                }

                // Verify old password
                if (!verifyPassword(oldPassword, savedPasswordHash)) {
                    con.rollback();
                    return false;
                }

                // Hash new password
                String newPasswordHash = hashPassword(newPassword);

                // Update password in database
                try (PreparedStatement update =
                             con.prepareStatement(updateSql)) {

                    update.setString(1, newPasswordHash);
                    update.setString(
                            2,
                            userName.trim().toLowerCase(Locale.ROOT)
                    );

                    int rowsUpdated = update.executeUpdate();

                    if (rowsUpdated > 0) {
                        con.commit();
                        return true;
                    }
                }

                con.rollback();
                return false;

            } catch (SQLException | GeneralSecurityException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException | GeneralSecurityException e) {

            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // HASH PASSWORD USING PBKDF2
    // =========================================================

    private String hashPassword(String password)
            throws GeneralSecurityException {

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return ITERATIONS + ":" +
                    Base64.getEncoder().encodeToString(salt) + ":" +
                    Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    // =========================================================
    // VERIFY PASSWORD
    // =========================================================

    private boolean verifyPassword(
            String password,
            String storedHash) {

        try {

            String[] parts = storedHash.split(":", 3);

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            if (iterations <= 0) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    expectedHash.length * 8
            );

            try {

                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                byte[] actualHash =
                        factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(
                        expectedHash,
                        actualHash
                );

            } finally {
                spec.clearPassword();
            }

        } catch (GeneralSecurityException | IllegalArgumentException e) {

            return false;
        }
    }
}

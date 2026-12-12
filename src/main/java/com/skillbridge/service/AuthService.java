package com.skillbridge.service;

import com.skillbridge.db.Database;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.sql.*;

public class AuthService {
    public record User(int id, String name, String email, String department, String bio, String role) {}

    private String hash(char[] password, byte[] salt) throws Exception {
        var spec = new PBEKeySpec(password, salt, 120000, 256);
        byte[] out = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        spec.clearPassword();
        return Base64.getEncoder().encodeToString(out);
    }

    public User login(String email, char[] password) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "SELECT * FROM users WHERE email=?")) {
            p.setString(1, email.trim().toLowerCase());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                byte[] salt = Base64.getDecoder().decode(r.getString("salt"));
                if (!MessageDigest.isEqual(hash(password, salt).getBytes(), r.getString("password_hash").getBytes())) {
                    return null;
                }
                return new User(
                    r.getInt("id"),
                    r.getString("name"),
                    r.getString("email"),
                    r.getString("department"),
                    r.getString("bio"),
                    r.getString("role")
                );
            }
        }
    }

    public void register(String name, String email, String department, char[] password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String encoded = Base64.getEncoder().encodeToString(salt);
        String h = hash(password, salt);
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO users(name,email,password_hash,salt,department) VALUES(?,?,?,?,?)")) {
            p.setString(1, name.trim());
            p.setString(2, email.trim().toLowerCase());
            p.setString(3, h);
            p.setString(4, encoded);
            p.setString(5, department.trim().isEmpty() ? "CSE" : department.trim());
            p.executeUpdate();
        }
    }

    public void changePassword(int userId, char[] currentPassword, char[] newPassword) throws Exception {
        if (newPassword == null || newPassword.length < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters.");
        }
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "SELECT salt, password_hash FROM users WHERE id=?")) {
            p.setInt(1, userId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new IllegalStateException("User account not found.");
                byte[] oldSalt = Base64.getDecoder().decode(r.getString("salt"));
                if (!MessageDigest.isEqual(hash(currentPassword, oldSalt).getBytes(), r.getString("password_hash").getBytes())) {
                    throw new IllegalArgumentException("Current password is incorrect.");
                }
            }
            byte[] newSalt = new byte[16];
            new SecureRandom().nextBytes(newSalt);
            String encodedSalt = Base64.getEncoder().encodeToString(newSalt);
            String newHash = hash(newPassword, newSalt);
            try (PreparedStatement upd = c.prepareStatement(
                    "UPDATE users SET password_hash=?, salt=? WHERE id=?")) {
                upd.setString(1, newHash);
                upd.setString(2, encodedSalt);
                upd.setInt(3, userId);
                upd.executeUpdate();
            }
        }
    }
}

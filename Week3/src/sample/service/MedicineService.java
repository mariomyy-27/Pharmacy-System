
package sample.service;

import sample.database.DBConnection;
import sample.model.Medicine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class MedicineService {

    // =========================================================
    // LOAD MEDICINES
    // =========================================================

    public List<Medicine> loadMedicines() {

        List<Medicine> medicines = new ArrayList<>();

        String sql = "SELECT * FROM Medicines";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");

                Medicine medicine =
                        new Medicine(id, name, price, quantity);

                medicines.add(medicine);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return medicines;
    }

    // =========================================================
    // ADD MEDICINE WITH SYNCHRONIZATION
    // =========================================================

    public synchronized boolean addMedicineWithSynchronization(
            Medicine medicine) {

        String checkSql =
                "SELECT id FROM Medicines WHERE LOWER(name) = LOWER(?)";

        String insertSql =
                "INSERT INTO Medicines (name, price, quantity) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Check if medicine already exists
            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setString(1, medicine.getName());

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Keep original sleep for synchronization demonstration
            try {
                Thread.sleep(3000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return false;
            }

            // Insert medicine into database
            try (PreparedStatement insert =
                         con.prepareStatement(insertSql)) {

                insert.setString(1, medicine.getName());
                insert.setDouble(2, medicine.getPrice());
                insert.setInt(3, medicine.getQuantity());

                insert.executeUpdate();

                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            // Prevent duplicate medicine names
            return false;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // UPDATE MEDICINE
    // =========================================================

    public void updateMedicine(
            Medicine oldMedicine,
            Medicine updatedMedicine) {

        updateMedicineWithSynchronization(
                oldMedicine,
                updatedMedicine
        );
    }

    // =========================================================
    // UPDATE MEDICINE WITH SYNCHRONIZATION
    // =========================================================

    public synchronized boolean updateMedicineWithSynchronization(
            Medicine oldMedicine,
            Medicine updatedMedicine) {

        String checkSql =
                "SELECT id FROM Medicines " +
                        "WHERE LOWER(name) = LOWER(?) AND id <> ?";

        String updateSql =
                "UPDATE Medicines " +
                        "SET name = ?, price = ?, quantity = ? " +
                        "WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            // Check if another medicine has the same name
            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setString(1, updatedMedicine.getName());
                check.setInt(2, oldMedicine.getId());

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Keep original sleep for synchronization demonstration
            try {
                Thread.sleep(3000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return false;
            }

            // Update medicine in database
            try (PreparedStatement update =
                         con.prepareStatement(updateSql)) {

                update.setString(1, updatedMedicine.getName());
                update.setDouble(2, updatedMedicine.getPrice());
                update.setInt(3, updatedMedicine.getQuantity());
                update.setInt(4, oldMedicine.getId());

                int rowsUpdated = update.executeUpdate();

                return rowsUpdated > 0;
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            // Prevent duplicate medicine names
            return false;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }
}

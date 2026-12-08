
package sample.service;

import sample.database.DBConnection;
import sample.model.Medicine;
import sample.model.Sale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesService {

    // =========================================================
    // LOAD SALES
    // =========================================================

    public synchronized List<Sale> loadSales() {

        List<Sale> sales = new ArrayList<>();

        String sql =
                "SELECT Medicines.name, Sales.price, Sales.amount_sold " +
                        "FROM Sales " +
                        "JOIN Medicines ON Sales.medicine_id = Medicines.id " +
                        "ORDER BY Sales.sale_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String medicineName = rs.getString("name");
                double price = rs.getDouble("price");
                int amountSold = rs.getInt("amount_sold");

                Sale sale = new Sale(
                        medicineName,
                        price,
                        amountSold
                );

                sales.add(sale);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return sales;
    }

    // =========================================================
    // SELL MEDICINE WITH SYNCHRONIZATION
    // =========================================================

    public synchronized int sellMedicine(
            Medicine medicine,
            int quantity) {

        String checkSql =
                "SELECT quantity FROM Medicines " +
                        "WHERE id = ? FOR UPDATE";

        String updateSql =
                "UPDATE Medicines SET quantity = quantity - ? " +
                        "WHERE id = ?";

        String insertSql =
                "INSERT INTO Sales (medicine_id, price, amount_sold) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Start transaction
            con.setAutoCommit(false);

            try {

                // Lock medicine row and check available quantity
                int availableQuantity;

                try (PreparedStatement check =
                             con.prepareStatement(checkSql)) {

                    check.setInt(1, medicine.getId());

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return 0;
                        }

                        availableQuantity = rs.getInt("quantity");
                    }
                }

                // Check available stock
                if (quantity <= 0 || availableQuantity < quantity) {

                    con.rollback();
                    return -1;
                }

                // Update medicine quantity
                try (PreparedStatement update =
                             con.prepareStatement(updateSql)) {

                    update.setInt(1, quantity);
                    update.setInt(2, medicine.getId());

                    update.executeUpdate();
                }

                // Insert sale record
                try (PreparedStatement insert =
                             con.prepareStatement(insertSql)) {

                    insert.setInt(1, medicine.getId());
                    insert.setDouble(2, medicine.getPrice());
                    insert.setInt(3, quantity);

                    insert.executeUpdate();
                }

                // Commit transaction
                con.commit();

                return 1;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return -2;
        }
    }
}

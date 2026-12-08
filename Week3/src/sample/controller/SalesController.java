
package sample.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

import sample.model.Medicine;
import sample.model.Sale;
import sample.service.MedicineService;
import sample.service.SalesService;
import sample.view.SalesView;

public class SalesController {

    private final ObservableList<Medicine> medicines;
    private final ObservableList<Sale> sales;

    private final MedicineService medicineService;
    private final SalesService salesService;

    private final SalesView view;

    private static final Object salesLock = new Object();

    public SalesController(ObservableList<Medicine> medicines) {

        this.medicines = medicines;

        medicineService = new MedicineService();
        salesService = new SalesService();

        sales = FXCollections.observableArrayList(
                salesService.loadSales()
        );

        view = new SalesView(sales);

        refreshMedicineBox();
        updateTotal();

        view.getSellButton().setOnAction(event -> sellMedicine());

        view.show();
    }

    // =========================================================
    // REFRESH MEDICINE BOX
    // =========================================================

    private void refreshMedicineBox() {

        view.getMedicineBox().getItems().clear();

        for (Medicine medicine : medicines) {

            view.getMedicineBox().getItems().add(
                    medicine.getName()
            );
        }
    }

    // =========================================================
    // REFRESH DATA FROM DATABASE
    // =========================================================

    private void refreshDataFromDatabase() {

        // Reload medicines from database
        medicines.setAll(medicineService.loadMedicines());

        // Reload sales from database
        sales.setAll(salesService.loadSales());

        refreshMedicineBox();

        view.getSalesTable().refresh();

        updateTotal();
    }

    // =========================================================
    // SELL MEDICINE
    // =========================================================

    private void sellMedicine() {

        String name = view.getMedicineBox().getValue();

        if (name == null) {
            showAlert("Please select a medicine.");
            return;
        }

        try {

            int amount = Integer.parseInt(
                    view.getQuantityField().getText().trim()
            );

            if (amount <= 0) {
                showAlert("Amount must be greater than zero.");
                return;
            }

            new Thread(() -> {

                try {

                    // Keep the original delay for synchronization testing
                    Thread.sleep(2000);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    return;
                }

                synchronized (salesLock) {

                    Medicine selected = null;

                    for (Medicine medicine : medicines) {

                        if (medicine.getName().equalsIgnoreCase(name)) {
                            selected = medicine;
                            break;
                        }
                    }

                    if (selected == null) {

                        Platform.runLater(() ->
                                showAlert("Medicine not found.")
                        );

                        return;
                    }

                    // Perform the whole sale in one database transaction
                    int result = salesService.sellMedicine(
                            selected,
                            amount
                    );

                    Platform.runLater(() -> {

                        if (result == 1) {

                            // Reload the latest database values
                            refreshDataFromDatabase();

                            view.getQuantityField().clear();

                            showAlert(
                                    "Sale completed successfully."
                            );

                        } else if (result == 0) {

                            showAlert("Medicine not found.");

                        } else if (result == -1) {

                            showAlert(
                                    "Not enough stock available."
                            );

                        } else {

                            showAlert(
                                    "An error occurred while processing the sale."
                            );
                        }
                    });
                }

            }).start();

        } catch (NumberFormatException e) {

            showAlert("Enter a valid quantity.");
        }
    }

    // =========================================================
    // UPDATE TOTAL
    // =========================================================

    private void updateTotal() {

        double total = 0;

        for (Sale sale : sales) {

            total += sale.getTotalPrice();
        }

        view.updateTotal(total);
    }

    // =========================================================
    // ALERT
    // =========================================================

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}

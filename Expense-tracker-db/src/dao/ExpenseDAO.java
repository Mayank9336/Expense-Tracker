package dao;

import config.DatabaseConnection;
import model.Expense;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    // CREATE - Add new expense
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (amount, category, description, expense_date, notes) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, expense.getAmount());
            stmt.setString(2, expense.getCategory());
            stmt.setString(3, expense.getDescription());
            stmt.setDate(4, Date.valueOf(expense.getExpenseDate()));
            stmt.setString(5, expense.getNotes());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Expense added successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding expense!");
            e.printStackTrace();
        }
        return false;
    }

    // READ - Get all expenses
    public List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Expense expense = extractExpenseFromResultSet(rs);
                expenses.add(expense);
            }

            System.out.println("✅ Retrieved " + expenses.size() + " expenses");

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving expenses!");
            e.printStackTrace();
        }
        return expenses;
    }

    // READ - Get expense by ID
    public Expense getExpenseById(int id) {
        String sql = "SELECT * FROM expenses WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractExpenseFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving expense!");
            e.printStackTrace();
        }
        return null;
    }

    // READ - Get expenses by category
    public List<Expense> getExpensesByCategory(String category) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE category = ? ORDER BY expense_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                expenses.add(extractExpenseFromResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving expenses by category!");
            e.printStackTrace();
        }
        return expenses;
    }

    // UPDATE - Update expense
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET amount = ?, category = ?, description = ?, " +
                "expense_date = ?, notes = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, expense.getAmount());
            stmt.setString(2, expense.getCategory());
            stmt.setString(3, expense.getDescription());
            stmt.setDate(4, Date.valueOf(expense.getExpenseDate()));
            stmt.setString(5, expense.getNotes());
            stmt.setInt(6, expense.getId());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Expense updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating expense!");
            e.printStackTrace();
        }
        return false;
    }

    // DELETE - Delete expense
    public boolean deleteExpense(int id) {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Expense deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting expense!");
            e.printStackTrace();
        }
        return false;
    }

    // STATISTICS - Get total expenses for current month
    public BigDecimal getTotalMonthlyExpenses() {
        String sql = "SELECT SUM(amount) as total FROM expenses " +
                "WHERE MONTH(expense_date) = MONTH(CURRENT_DATE()) " +
                "AND YEAR(expense_date) = YEAR(CURRENT_DATE())";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getBigDecimal("total");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error calculating monthly expenses!");
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    // STATISTICS - Get transaction count
    public int getTransactionCount() {
        String sql = "SELECT COUNT(*) as count FROM expenses";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error counting transactions!");
            e.printStackTrace();
        }
        return 0;
    }

    // Helper method to extract Expense from ResultSet
    private Expense extractExpenseFromResultSet(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("id"),
                rs.getBigDecimal("amount"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getDate("expense_date").toLocalDate(),
                rs.getString("notes"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
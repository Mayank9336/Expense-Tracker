package service;

import dao.ExpenseDAO;
import model.Expense;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseService {
    private ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAO();
    }

    // Add new expense
    public boolean addExpense(Expense expense) {
        // Add validation logic here
        if (expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            System.err.println("❌ Amount must be greater than zero!");
            return false;
        }

        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            System.err.println("❌ Description cannot be empty!");
            return false;
        }

        return expenseDAO.addExpense(expense);
    }

    // Get all expenses
    public List<Expense> getAllExpenses() {
        return expenseDAO.getAllExpenses();
    }

    // Get expense by ID
    public Expense getExpenseById(int id) {
        return expenseDAO.getExpenseById(id);
    }

    // Get expenses by category
    public List<Expense> getExpensesByCategory(String category) {
        return expenseDAO.getExpensesByCategory(category);
    }

    // Update expense
    public boolean updateExpense(Expense expense) {
        return expenseDAO.updateExpense(expense);
    }

    // Delete expense
    public boolean deleteExpense(int id) {
        return expenseDAO.deleteExpense(id);
    }

    // Get statistics
    public void displayStatistics() {
        BigDecimal monthlyTotal = expenseDAO.getTotalMonthlyExpenses();
        int transactionCount = expenseDAO.getTransactionCount();

        System.out.println("\n📊 EXPENSE STATISTICS");
        System.out.println("═══════════════════════════════════");
        System.out.println("💰 Monthly Expenses: $" + monthlyTotal);
        System.out.println("📝 Total Transactions: " + transactionCount);
        System.out.println("═══════════════════════════════════\n");
    }

    // Display all expenses
    public void displayAllExpenses() {
        List<Expense> expenses = getAllExpenses();

        if (expenses.isEmpty()) {
            System.out.println("\n📭 No expenses found.");
            return;
        }

        System.out.println("\n📋 ALL EXPENSES");
        System.out.println("═══════════════════════════════════════════════════════════════════════════");
        System.out.printf("%-5s %-10s %-15s %-30s %-12s%n",
                "ID", "AMOUNT", "CATEGORY", "DESCRIPTION", "DATE");
        System.out.println("═══════════════════════════════════════════════════════════════════════════");

        for (Expense expense : expenses) {
            System.out.printf("%-5d $%-9.2f %-15s %-30s %-12s%n",
                    expense.getId(),
                    expense.getAmount(),
                    expense.getCategory(),
                    expense.getDescription().length() > 28 ?
                            expense.getDescription().substring(0, 28) + "..." :
                            expense.getDescription(),
                    expense.getExpenseDate()
            );
        }
        System.out.println("═══════════════════════════════════════════════════════════════════════════\n");
    }
}
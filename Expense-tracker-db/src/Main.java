import config.DatabaseConnection;
import model.Expense;
import service.ExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static ExpenseService expenseService = new ExpenseService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("\n💰 SMART EXPENSE TRACKER 💰");
        System.out.println("═══════════════════════════════════\n");

        // Test database connection
        DatabaseConnection.testConnection();

        // Main menu loop
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    addNewExpense();
                    break;
                case 2:
                    viewAllExpenses();
                    break;
                case 3:
                    viewExpenseById();
                    break;
                case 4:
                    viewExpensesByCategory();
                    break;
                case 5:
                    updateExpense();
                    break;
                case 6:
                    deleteExpense();
                    break;
                case 7:
                    viewStatistics();
                    break;
                case 8:
                    running = false;
                    System.out.println("\n👋 Thank you for using Smart Expense Tracker!");
                    break;
                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        }

        // Close database connection
        DatabaseConnection.closeConnection();
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n═══════════════════════════════════");
        System.out.println("           MAIN MENU");
        System.out.println("═══════════════════════════════════");
        System.out.println("1. ➕ Add New Expense");
        System.out.println("2. 📋 View All Expenses");
        System.out.println("3. 🔍 View Expense by ID");
        System.out.println("4. 🏷️  View Expenses by Category");
        System.out.println("5. ✏️  Update Expense");
        System.out.println("6. 🗑️  Delete Expense");
        System.out.println("7. 📊 View Statistics");
        System.out.println("8. 🚪 Exit");
        System.out.println("═══════════════════════════════════");
    }

    private static void addNewExpense() {
        System.out.println("\n➕ ADD NEW EXPENSE");
        System.out.println("─────────────────────────────────");

        BigDecimal amount = getBigDecimalInput("Enter amount: $");

        System.out.println("\nCategories: food, transport, shopping, bills, entertainment, other");
        String category = getStringInput("Enter category: ");

        String description = getStringInput("Enter description: ");

        System.out.print("Enter date (YYYY-MM-DD) or press Enter for today: ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);

        String notes = getStringInput("Enter notes (optional): ");

        Expense expense = new Expense(amount, category, description, date, notes);

        if (expenseService.addExpense(expense)) {
            System.out.println("✅ Expense added successfully!");
        } else {
            System.out.println("❌ Failed to add expense!");
        }
    }

    private static void viewAllExpenses() {
        expenseService.displayAllExpenses();
    }

    private static void viewExpenseById() {
        int id = getIntInput("\n🔍 Enter expense ID: ");
        Expense expense = expenseService.getExpenseById(id);

        if (expense != null) {
            System.out.println("\n📄 EXPENSE DETAILS");
            System.out.println("─────────────────────────────────");
            System.out.println("ID: " + expense.getId());
            System.out.println("Amount: $" + expense.getAmount());
            System.out.println("Category: " + expense.getCategory());
            System.out.println("Description: " + expense.getDescription());
            System.out.println("Date: " + expense.getExpenseDate());
            System.out.println("Notes: " + expense.getNotes());
            System.out.println("Created: " + expense.getCreatedAt());
        } else {
            System.out.println("❌ Expense not found!");
        }
    }

    private static void viewExpensesByCategory() {
        String category = getStringInput("\n🏷️  Enter category: ");
        var expenses = expenseService.getExpensesByCategory(category);

        if (expenses.isEmpty()) {
            System.out.println("❌ No expenses found in category: " + category);
        } else {
            System.out.println("\n📋 Expenses in category: " + category.toUpperCase());
            expenses.forEach(System.out::println);
        }
    }

    private static void updateExpense() {
        int id = getIntInput("\n✏️  Enter expense ID to update: ");
        Expense expense = expenseService.getExpenseById(id);

        if (expense == null) {
            System.out.println("❌ Expense not found!");
            return;
        }

        System.out.println("Current values (press Enter to keep):");

        System.out.print("Amount ($" + expense.getAmount() + "): $");
        String amountStr = scanner.nextLine().trim();
        if (!amountStr.isEmpty()) {
            expense.setAmount(new BigDecimal(amountStr));
        }

        System.out.print("Category (" + expense.getCategory() + "): ");
        String category = scanner.nextLine().trim();
        if (!category.isEmpty()) {
            expense.setCategory(category);
        }

        System.out.print("Description (" + expense.getDescription() + "): ");
        String description = scanner.nextLine().trim();
        if (!description.isEmpty()) {
            expense.setDescription(description);
        }

        if (expenseService.updateExpense(expense)) {
            System.out.println("✅ Expense updated successfully!");
        } else {
            System.out.println("❌ Failed to update expense!");
        }
    }

    private static void deleteExpense() {
        int id = getIntInput("\n🗑️  Enter expense ID to delete: ");

        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            if (expenseService.deleteExpense(id)) {
                System.out.println("✅ Expense deleted successfully!");
            } else {
                System.out.println("❌ Failed to delete expense!");
            }
        } else {
            System.out.println("❌ Deletion cancelled.");
        }
    }

    private static void viewStatistics() {
        expenseService.displayStatistics();
    }

    // Helper methods for input
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Invalid input! " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }

    private static BigDecimal getBigDecimalInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextBigDecimal()) {
            scanner.next();
            System.out.print("Invalid input! " + prompt);
        }
        BigDecimal value = scanner.nextBigDecimal();
        scanner.nextLine(); // consume newline
        return value;
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


////////////////////////////////////////////////////

abstract class Account {
    protected String AccountNumber;
    //protected String AccountHolderName;
    protected double Balance;
    protected ArrayList<String> TransactionHistory;
    protected LocalDateTime CreationDate;

    public Account(String accountNumber, double initialDeposit) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative");
        }
        this.AccountNumber = accountNumber;
        this.Balance = initialDeposit;
        this.TransactionHistory = new ArrayList<>();
        this.CreationDate = LocalDateTime.now();
        LogTransaction("Account created with initial deposit: " + initialDeposit);

    }

    public String getAccountNumber() { return AccountNumber; }
    public double getBalance() { return Balance; }
    public LocalDateTime getDateCreated() { return CreationDate; }
 
   
    public abstract void checkBalance();

    public void makeDeposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        Balance += amount;
        LogTransaction("Deposited: " + amount + "|| New Balance: " + Balance );
        System.out.println("Deposited " + amount + ". New balance: " + Balance);
    }

    public abstract void makeWithdrawal(double amount);
    protected abstract boolean canWithdraw(double amount);

    protected void LogTransaction(String details) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestamp = LocalDateTime.now().format(formatter);
        details = timestamp + " || " + details;
        TransactionHistory.add(details);
    }
        

        public boolean transferAmount(Account receiver, double amount) {
        if (receiver == null) {
            System.out.println("Transfer failed: Invalid receiver account!");
            return false;
        }
        if (amount <= 0) {
            System.out.println("Transfer failed: Invalid amount!");
            return false;
        }
        if (this.AccountNumber.equals(receiver.AccountNumber)) {
            System.out.println("Transfer failed: Cannot transfer to same account!");
            return false;
        }
        
      
        if (!canWithdraw(amount)) {
            System.out.println("Transfer failed: Insufficient funds or overdraft limit exceeded!");
            return false;
        }

        this.Balance -= amount;
        receiver.Balance += amount;
        LogTransaction("Transferred: " + amount + " to " + receiver.AccountNumber);
        receiver.LogTransaction("Received: " + amount + " from " + this.AccountNumber);
        System.out.println("Transfer successful!");
        return true;
    }
        
    
    public void printStatement() {
        System.out.println("\n========== ACCOUNT STATEMENT ==========");
        System.out.println("Account Number: " + this.AccountNumber);
        System.out.println("Account Type: " + this.getClass().getSimpleName());
        System.out.println("Date Created: " + this.CreationDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Current Balance: " + this.Balance);
        System.out.println("\n--- Transaction History ---");

        if (this.TransactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (String transaction : this.TransactionHistory) {
                System.out.println(transaction);
            }
        }
        System.out.println("=====================================\n");
    }
    
        // Default zakat calculation 
    public double calculateZakat() {
        return 0.0;
    }

    // Default deductions display 
    public abstract void displayAllDeductions();

    



    

    
}
//======================Savings Account Class=========================
class SavingsAccount extends Account {
    private static double interestRate = 5.0; 
    private double totalZakatDeducted = 0.0;
    private String customerName; 

    public SavingsAccount(String accountNumber, double initialBalance, String customerName) {
        super(accountNumber, initialBalance);
        this.customerName = customerName;
    }

    @Override
    public void checkBalance() {
        System.out.println("Customer Name: " + customerName + " | Account No: " + AccountNumber + " | Balance: " + Balance);
    }
    
    @Override
    protected boolean canWithdraw(double amount) {
        return amount <= Balance;
    }

    @Override
    public void makeWithdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return;
        }
        if (!canWithdraw(amount)) {
            System.out.println("Insufficient funds for withdrawal.");
            return;
        }
        Balance -= amount;
        LogTransaction("Withdrew: " + amount + "|| New Balance: " + Balance );
        System.out.println("Withdrew " + amount + ". New balance: " + Balance);
    }
    @Override
    public double calculateZakat() {
        if (Balance >= 20000) {
            double zakat = Balance * 0.025;
            totalZakatDeducted += zakat;
            Balance -= zakat;
            LogTransaction("Zakat Deducted: " + zakat + "|| New Balance: " + Balance );
            System.out.println("Zakat of " + zakat + " deducted. New balance: " + Balance);
            return zakat;
        } else {
            System.out.println("Balance less than 20,000. No Zakat deducted.");
            return 0.0;
        }
    }

    public double calculateInterest() {
        double interest = (Balance * interestRate) / 100;
        Balance += interest;
        LogTransaction("Interest Added: " + interest + " (" + interestRate + "%) | Balance: " + Balance);
        System.out.println("Interest added: " + interest + " at rate " + interestRate + "%");
        return interest;
    }

    // Static method to set interest rate 
    public static void setInterestRate(double rate) {
        if (rate < 0) {
            System.out.println("Interest rate cannot be negative!");
            return;
        }
        interestRate = rate;
        System.out.println("Interest rate updated to " + rate + "% for all Savings Accounts.");
    }

    public static double getInterestRate() {
        return interestRate;
    }

    @Override
    public void displayAllDeductions() {
        System.out.println("\n--- Savings Account Deductions ---");
        System.out.println("Account: " + AccountNumber);
        System.out.println("Total Zakat Deducted: " + totalZakatDeducted);
        
        // Calculate current zakat if applicable
        if (Balance >= 20000) {
            double currentZakat = (Balance * 2.5) / 100;
            System.out.println("Current Zakat Applicable: " + currentZakat);
        } else {
            System.out.println("Current Zakat: Not applicable (balance < 20,000)");
        }
    }

    
}

// ====================== Checking Account ======================
class CheckingAccount extends Account {
    private static final int Free_Transactions = 2;
    private static final double Transaction_Fee = 10.0;
    private static final double Over_Limit = -5000.0;
    
    private int transactionCount = 0;
    private double totalFees = 0.0;
    private String customerName;

    public CheckingAccount(String accountNumber, double initialBalance, String customerName) {
        super(accountNumber, initialBalance);
        this.customerName = customerName;
    }

    @Override
    public void checkBalance() {
        System.out.println("Customer Name: " + customerName + " | Account No: " + AccountNumber + " | Balance: " + Balance);
        if (Balance < 0) {
            System.out.println("*** OVERDRAWN ACCOUNT *** Overdraft: " + Math.abs(Balance));
        }
    }

        @Override
    protected boolean canWithdraw(double amount) {
        return (Balance - amount) >= Over_Limit;
    }

    // Overdraft allowed up to -5000
    @Override
    public void makeWithdrawal(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount!");
            return;
        }
        if ((Balance - amount) < Over_Limit) {
            System.out.println("Withdrawal failed! Overdraft limit exceeded. Maximum overdraft: " + Math.abs(Over_Limit));
            return;
        }

        Balance -= amount;
        transactionCount++;
        applyTransactionFee();
        LogTransaction("Withdrawn: " + amount + " | Balance: " + Balance);
        System.out.println("Withdrawal successful! New balance: " + Balance);
    }

    // Override deposit to apply transaction fees
    @Override
    public void makeDeposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount! Amount must be positive.");
            return;
        }
        Balance += amount;
        transactionCount++;
        applyTransactionFee();
        LogTransaction("Deposited: " + amount + " | Balance: " + Balance);
        System.out.println("Deposit successful! New balance: " + Balance);
    }

    // Apply transaction fee after free transactions are exhausted
    private void applyTransactionFee() {
        if (transactionCount > Free_Transactions) {
            Balance -= Transaction_Fee;
            totalFees += Transaction_Fee;
            LogTransaction("Transaction fee applied: " + Transaction_Fee + " | Balance: " + Balance);
            System.out.println("Transaction fee applied: " + Transaction_Fee);
        } else {
            int remaining = Free_Transactions - transactionCount + 1;
            System.out.println("Free transactions remaining: " + remaining);
        }
    }

    @Override
    public void displayAllDeductions() {
        System.out.println("\n--- Checking Account Deductions ---");
        System.out.println("Account: " + AccountNumber);
        System.out.println("Total Transaction Fees: " + totalFees);
        System.out.println("Transaction Count: " + transactionCount);
        System.out.println("Free Transactions Used: " + Math.min(transactionCount, Free_Transactions));
        System.out.println("Paid Transactions: " + Math.max(0, transactionCount - Free_Transactions));
    }

    // Reset monthly transaction count 
    public void resetMonthlyTransactions() {
        transactionCount = 0;
        System.out.println("Monthly transaction count reset.");
    }

}


// ====================== Customer Class ======================
class Customer {
    private String name;
    private String address;
    private String phone;
    private String accountNumber; 
    private SavingsAccount savingsAccount;
    private CheckingAccount checkingAccount;

    public Customer(String name, String address, String phone,String accountNumber) {
        // Input validation
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty");
        }
        
        this.name = name.trim();
        this.address = address != null ? address.trim() : "";
        this.phone = phone != null ? phone.trim() : "";
        this.accountNumber = accountNumber.trim();
    }


    
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getAccountNumber() { return accountNumber; }
    public SavingsAccount getSavingsAccount() { return savingsAccount; }
    public CheckingAccount getCheckingAccount() { return checkingAccount; }

    // Only one savings account allowed per customer
    public boolean openSavingsAccount(double initialBalance) {
        if (savingsAccount != null) {
            System.out.println("Customer already has a savings account!");
            return false;
        }
        if (initialBalance < 0) {
            System.out.println("Initial balance cannot be negative!");
            return false;
        }
        
        savingsAccount = new SavingsAccount(accountNumber + "-S", initialBalance, name);
        System.out.println("Savings Account created successfully!");
        System.out.println("Account Number: " + savingsAccount.getAccountNumber());
        return true;
    }

    // Only one checking account allowed per customer
    public boolean openCheckingAccount(double initialBalance) {
        if (checkingAccount != null) {
            System.out.println("Customer already has a checking account!");
            return false;
        }
        if (initialBalance < 0) {
            System.out.println("Initial balance cannot be negative!");
            return false;
        }
        
        checkingAccount = new CheckingAccount(accountNumber + "-C", initialBalance, name);
        System.out.println("Checking Account created successfully!");
        System.out.println("Account Number: " + checkingAccount.getAccountNumber());
        return true;
    }

    // Close savings account
    public boolean closeSavingsAccount() {
        if (savingsAccount == null) {
            System.out.println("No savings account to close!");
            return false;
        }
        if (savingsAccount.getBalance() != 0) {
            System.out.println("Cannot close account with non-zero balance: " + savingsAccount.getBalance());
            return false;
        }
        savingsAccount = null;
        System.out.println("Savings account closed successfully!");
        return true;
    }

    // Close checking account
    public boolean closeCheckingAccount() {
        if (checkingAccount == null) {
            System.out.println("No checking account to close!");
            return false;
        }
        if (checkingAccount.getBalance() != 0) {
            System.out.println("Cannot close account with non-zero balance: " + checkingAccount.getBalance());
            return false;
        }
        checkingAccount = null;
        System.out.println("Checking account closed successfully!");
        return true;
    }

    public void displayCustomerInfo() {
        System.out.println("\n========== CUSTOMER INFORMATION ==========");
        System.out.println("Customer Name: " + name);
        System.out.println("Address: " + address);
        System.out.println("Phone: " + phone);
        System.out.println("Unique Account Number: " + accountNumber);
        
        System.out.println("\n--- Account Details ---");
        if (savingsAccount != null) {
            System.out.println(" Savings Account: " + savingsAccount.getAccountNumber() + 
                             " (Balance: " + savingsAccount.getBalance() + ")");
        } else {
            System.out.println(" No Savings Account");
        }
        
        if (checkingAccount != null) {
            System.out.println(" Checking Account: " + checkingAccount.getAccountNumber() + 
                             " (Balance: " + checkingAccount.getBalance() + ")");
        } else {
            System.out.println(" No Checking Account");
        }
        System.out.println("=========================================\n");
    }
}

// ====================== Main Bank System ======================
public class Bank {
    private static int AccountNumberDigits = 4;
    private static Scanner scanner = new Scanner(System.in);
    private static ArrayList<Customer> customers = new ArrayList<>();


        public static void main(String[] args) {
        System.out.println("Welcome to the Bank Management System!");
        
        //For Rubric Data Testing
        initializeTestData();
        
        while (true) {
            displayMainMenu();
            int choice = getValidIntInput("Enter your choice: ");

            switch (choice) {
                case 1 -> createNewCustomer();
                case 2 -> loginToAccount();
                case 3 -> closeAccount();
                case 4 -> setInterestRate();
                case 5 -> displayAllCustomers();
                case 6 -> displayAllDeductions();
                case 7 -> { 
                    System.out.println("Thank you for using Bank Management System!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-7.");
            }
        }
    }
        private static void displayMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("         HASHIM BANK MANAGEMENT SYSTEM");
        System.out.println("=".repeat(50));
        System.out.println("1. Open New Customer Account");
        System.out.println("2. Login to Existing Account");
        System.out.println("3. Close Account");
        System.out.println("4. Set Interest Rate (Admin)");
        System.out.println("5. Display All Customers");
        System.out.println("6. Display All Account Deductions");
        System.out.println("7. Exit");
        System.out.println("=".repeat(50));

    } 

    
        private static void createNewCustomer() {
        System.out.println("\n--- Create New Customer ---");
        
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }
        
        System.out.print("Enter Address: ");
        String address = scanner.nextLine().trim();
        
        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();

        if (phone.isEmpty()) {
            System.out.println("Phone number cannot be empty!");
            return;
        }
        String accountNumber = generateRandomNumberString(AccountNumberDigits);
        
        
        if (findCustomer(accountNumber) != null) {
            System.out.println("Customer with this account number already exists!");
            return;
        }
        
        try {
            Customer customer = new Customer(name, address, phone, accountNumber);
            customers.add(customer);
            System.out.println("Customer created successfully!");
            customer.displayCustomerInfo();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static String generateRandomNumberString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be a positive integer.");
        }

        StringBuilder sb = new StringBuilder(length);
        Random random = new Random();

        for (int i = 0; i < length; i++) {
            int digit = random.nextInt(10);
            sb.append(digit);
        }

        return sb.toString();
    }

    private static void loginToAccount() {
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        
        Customer customer = findCustomer(accountNumber);
        if (customer == null) {
            System.out.println("No customer found with account number: " + accountNumber);
            return;
        }
        
        customerMenu(customer);
    }

        private static void customerMenu(Customer customer) {
        while (true) {
            System.out.println("\n" + "=".repeat(40));
            System.out.println("Customer: " + customer.getName() + " (" + customer.getAccountNumber() + ")");
            System.out.println("=".repeat(40));
            System.out.println("1. Open Savings Account");
            System.out.println("2. Open Checking Account");
            System.out.println("3. Make Deposit");
            System.out.println("4. Make Withdrawal");
            System.out.println("5. Transfer Amount");
            System.out.println("6. Check Balance");
            System.out.println("7. Print Statement");
            System.out.println("8. Calculate Zakat (Savings)");
            System.out.println("9. Calculate Interest (Savings)");
            System.out.println("10. Show All Deductions");
            System.out.println("11. Back to Main Menu");
            System.out.println("=".repeat(40));
            
            int choice = getValidIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1 -> openSavingsAccount(customer);
                case 2 -> openCheckingAccount(customer);
                case 3 -> makeDeposit(customer);
                case 4 -> makeWithdrawal(customer);
                case 5 -> transferAmount(customer);
                case 6 -> checkBalance(customer);
                case 7 -> printStatement(customer);
                case 8 -> calculateZakat(customer);
                case 9 -> calculateInterest(customer);
                case 10 -> showDeductions(customer);
                case 11 -> {
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-11.");
            }
        }
    }

        private static void openSavingsAccount(Customer customer) {
        double initialBalance = getValidDoubleInput("Enter initial deposit amount: ");
        customer.openSavingsAccount(initialBalance);
    }

    private static void openCheckingAccount(Customer customer) {
        double initialBalance = getValidDoubleInput("Enter initial deposit amount: ");
        customer.openCheckingAccount(initialBalance);
    }

    private static void makeDeposit(Customer customer) {
        Account account = selectAccount(customer, "deposit to");
        if (account != null) {
            double amount = getValidDoubleInput("Enter deposit amount: ");
            account.makeDeposit(amount);
        }
    }

    private static void makeWithdrawal(Customer customer) {
        Account account = selectAccount(customer, "withdraw from");
        if (account != null) {
            double amount = getValidDoubleInput("Enter withdrawal amount: ");
            account.makeWithdrawal(amount);
        }
    }

    private static void transferAmount(Customer customer) {
        Account fromAccount = selectAccount(customer, "transfer from");
        if (fromAccount == null) return;
        
        System.out.print("Enter receiver's account number: ");
        String receiverAccountNumber = scanner.nextLine().trim();
        Customer receiver = findCustomer(receiverAccountNumber);
        
        if (receiver == null) {
            System.out.println("Receiver not found!");
            return;
        }
        
        Account toAccount = selectAccount(receiver, "transfer to");
        if (toAccount == null) return;
        
        double amount = getValidDoubleInput("Enter transfer amount: ");
        fromAccount.transferAmount(toAccount, amount);
    }

    private static void checkBalance(Customer customer) {
        if (customer.getSavingsAccount() != null) {
            customer.getSavingsAccount().checkBalance();
        }
        if (customer.getCheckingAccount() != null) {
            customer.getCheckingAccount().checkBalance();
        }
        if (customer.getSavingsAccount() == null && customer.getCheckingAccount() == null) {
            System.out.println("No accounts found for this customer.");
        }
    }

    private static void printStatement(Customer customer) {
        Account account = selectAccount(customer, "print statement for");
        if (account != null) {
            account.printStatement();
        }
    }

    private static void calculateZakat(Customer customer) {
        if (customer.getSavingsAccount() == null) {
            System.out.println("No savings account found! Zakat is only applicable to savings accounts.");
            return;
        }
        
        double zakat = customer.getSavingsAccount().calculateZakat();
        if (zakat > 0) {
            System.out.println("Zakat calculated and deducted: " + zakat);
        } else {
            System.out.println("No zakat applicable. Balance must be >= 20,000 PKR.");
        }
    }

    private static void calculateInterest(Customer customer) {
        if (customer.getSavingsAccount() == null) {
            System.out.println("No savings account found!");
            return;
        }
        
        double interest = customer.getSavingsAccount().calculateInterest();
        System.out.println("Interest calculated and added: " + interest);
    }

    private static void showDeductions(Customer customer) {
        System.out.println("\n--- All Deductions for Customer: " + customer.getName() + " ---");
        if (customer.getSavingsAccount() != null) {
            customer.getSavingsAccount().displayAllDeductions();
        }
        if (customer.getCheckingAccount() != null) {
            customer.getCheckingAccount().displayAllDeductions();
        }
        if (customer.getSavingsAccount() == null && customer.getCheckingAccount() == null) {
            System.out.println("No accounts found for this customer.");
        }
    }

    private static void closeAccount() {
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim();
        Customer customer = findCustomer(accountNumber);
        
        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }
        
        System.out.println("Which account to close?");
        System.out.println("1. Savings Account");
        System.out.println("2. Checking Account");
        int choice = getValidIntInput("Enter choice: ");
        
        switch (choice) {
            case 1 -> customer.closeSavingsAccount();
            case 2 -> customer.closeCheckingAccount();
            default -> System.out.println("Invalid choice!");
        }
    }

    private static void setInterestRate() {
        System.out.println("Current interest rate: " + SavingsAccount.getInterestRate() + "%");
        double rate = getValidDoubleInput("Enter new interest rate (%): ");
        SavingsAccount.setInterestRate(rate);
    }

    private static void displayAllCustomers() {
        if (customers.isEmpty()) {
            System.out.println("No customers registered in the system.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                ALL CUSTOMERS");
        System.out.println("=".repeat(60));
        
        for (Customer customer : customers) {
            customer.displayCustomerInfo();
        }
    }

    private static void displayAllDeductions() {
        if (customers.isEmpty()) {
            System.out.println("No customers in the system.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("             ALL ACCOUNT DEDUCTIONS");
        System.out.println("=".repeat(60));
        
        for (Customer customer : customers) {
            System.out.println("\nCustomer: " + customer.getName() + " (" + customer.getAccountNumber() + ")");
            if (customer.getSavingsAccount() != null) {
                customer.getSavingsAccount().displayAllDeductions();
            }
            if (customer.getCheckingAccount() != null) {
                customer.getCheckingAccount().displayAllDeductions();
            }
        }
    }

   
    private static Account selectAccount(Customer customer, String action) {
        List<Account> accounts = new ArrayList<>();
        List<String> accountNames = new ArrayList<>();
        
        if (customer.getSavingsAccount() != null) {
            accounts.add(customer.getSavingsAccount());
            accountNames.add("Savings Account");
        }
        if (customer.getCheckingAccount() != null) {
            accounts.add(customer.getCheckingAccount());
            accountNames.add("Checking Account");
        }
        
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for this customer.");
            return null;
        }
        
        if (accounts.size() == 1) {
            System.out.println("Using " + accountNames.get(0));
            return accounts.get(0);
        }
        
        System.out.println("Select account to " + action + ":");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accountNames.get(i));
        }
        
        int choice = getValidIntInput("Enter choice: ");
        if (choice >= 1 && choice <= accounts.size()) {
            return accounts.get(choice - 1);
        } else {
            System.out.println("Invalid choice!");
            return null;
        }
    }

   
    private static Customer findCustomer(String accountNumber) {
        for (Customer customer : customers) {
            if (customer.getAccountNumber().equals(accountNumber)) {
                return customer;
            }
        }
        return null;
    }


    private static int getValidIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); 
            } finally {
                scanner.nextLine(); // Consume newline
            }
        }
    }

        private static double getValidDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = scanner.nextDouble();
                if (value < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            } finally {
                scanner.nextLine(); // Consume newline
            }
        }
    }

   //Test
    private static void initializeTestData() {
        try {
            Customer testCustomer = new Customer("John Doe", "123 Main St", "0300-1234567", "CUST001");
            testCustomer.openSavingsAccount(25000);
            testCustomer.openCheckingAccount(5000);
            customers.add(testCustomer);
            
            System.out.println("Test customer created: Account Number = CUST001");
        } catch (Exception e) {
            System.out.println("Error creating test data: " + e.getMessage());
        }
    }

    

}




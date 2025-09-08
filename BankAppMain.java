package program;
import java.util.*;

//===============================
//Account.java (Abstract Class)
//===============================
abstract class Account {
 protected String accountNo;
 protected String holderName;
 protected double balance;
 protected Date openedDate;
 protected List<String> transactions = new ArrayList<>();

 public Account(String accountNo, String holderName, double balance) {
     this.accountNo = accountNo;
     this.holderName = holderName;
     this.balance = balance;
     this.openedDate = new Date();
     transactions.add("Account opened with balance: " + balance);
 }

 // Getters
 public String getAccountNo() {
     return accountNo;
 }

 public String getHolderName() {
     return holderName;
 }

 public double getBalance() {
     return balance;
 }

 public Date getOpenedDate() {
     return openedDate;
 }

 // Deposit method
 public void deposit(double amount) {
     if (amount > 0) {
         balance += amount;
         transactions.add("Deposited: " + amount);
     } else {
         System.out.println("Invalid deposit amount.");
     }
 }

 // Abstract withdraw method (Overridden in subclasses)
 public abstract void withdraw(double amount);

 // Transfer (Method Overloading)
 public void transfer(Account toAccount, double amount) {
     transfer(toAccount, amount, "No remark");
 }

 public void transfer(Account toAccount, double amount, String remark) {
     if (this.balance >= amount) {
         this.balance -= amount;
         toAccount.balance += amount;
         this.transactions.add("Transferred " + amount + " to " + toAccount.accountNo + " | Remark: " + remark);
         toAccount.transactions.add("Received " + amount + " from " + this.accountNo + " | Remark: " + remark);
     } else {
         System.out.println("Insufficient funds to transfer.");
     }
 }

 // Mini Statement
 public void miniStatement() {
     System.out.println("\n--- Mini Statement for " + accountNo + " (" + holderName + ") ---");
     for (String tx : transactions) {
         System.out.println(tx);
     }
     System.out.println("Current Balance: ₹" + balance);
 }

 // Abstract method for service charges
 public abstract void chargeServiceFee();
}

//===============================
//SavingsAccount.java
//===============================
class SavingsAccount extends Account {
 private double minBalance;

 public SavingsAccount(String accountNo, String holderName, double balance, double interestRate, double minBalance) {
     super(accountNo, holderName, balance);
     this.minBalance = minBalance;
 }

 @Override
 public void withdraw(double amount) {
     if (balance - amount >= minBalance) {
         balance -= amount;
         transactions.add("Withdrawn: ₹" + amount);
     } else {
         System.out.println("Withdrawal denied: Minimum balance of ₹" + minBalance + " required.");
     }
 }

 @Override
 public void chargeServiceFee() {
     // No service fee for savings accounts
 }
}

//===============================
//CurrentAccount.java
//===============================
class CurrentAccount extends Account {
 private double overdraftLimit;
 private double serviceCharge;

 public CurrentAccount(String accountNo, String holderName, double balance, double overdraftLimit, double serviceCharge) {
     super(accountNo, holderName, balance);
     this.overdraftLimit = overdraftLimit;
     this.serviceCharge = serviceCharge;
 }

 @Override
 public void withdraw(double amount) {
     if (balance - amount >= -overdraftLimit) {
         balance -= amount;
         transactions.add("Withdrawn: ₹" + amount);
     } else {
         System.out.println("Withdrawal denied: Exceeds overdraft limit of ₹" + overdraftLimit);
     }
 }

 @Override
 public void chargeServiceFee() {
     balance -= serviceCharge;
     transactions.add("Service Charge Applied: ₹" + serviceCharge);
 }
}

//===============================
//BankService.java
//===============================
class BankService {
 private Map<String, Account> accounts = new HashMap<>();

 public void addAccount(Account account) {
     accounts.put(account.getAccountNo(), account);
 }

 public Account getAccount(String accountNo) {
     return accounts.get(accountNo);
 }

 public void showAllAccounts() {
     System.out.println("\n=== All Bank Accounts ===");
     for (Account acc : accounts.values()) {
         System.out.println("AccountNo: " + acc.getAccountNo() + " | Holder: " + acc.getHolderName() + " | Balance: ₹" + acc.getBalance());
     }
 }

 public void dailyTransactionReport() {
     System.out.println("\n=== Daily Transaction Report ===");
     for (Account acc : accounts.values()) {
         acc.miniStatement();
     }
 }

 public void applyServiceCharges() {
     for (Account acc : accounts.values()) {
         acc.chargeServiceFee();
     }
 }
}

//===============================
//BankAppMain.java (Main Class)
//===============================
public class BankAppMain {
 public static void main(String[] args) {
     BankService bankService = new BankService();

     // Create accounts
     SavingsAccount sa1 = new SavingsAccount("SA1001", "Alice", 10000, 3.5, 2000);
     CurrentAccount ca1 = new CurrentAccount("CA2001", "Bob", 5000, 1000, 50);

     // Add to bank
     bankService.addAccount(sa1);
     bankService.addAccount(ca1);

     // Show all accounts
     bankService.showAllAccounts();

     // Perform transactions
     sa1.deposit(2000);
     ca1.withdraw(5500); // valid within overdraft
     sa1.withdraw(3000); // valid
     sa1.withdraw(10000); // invalid, below min balance

     // Transfer with overloading
     sa1.transfer(ca1, 1000);
     ca1.transfer(sa1, 500, "Lunch payment");

     // Apply service charges
     bankService.applyServiceCharges();

     // Mini Statements
     sa1.miniStatement();
     ca1.miniStatement();

     // Daily report
     bankService.dailyTransactionReport();
 }
}



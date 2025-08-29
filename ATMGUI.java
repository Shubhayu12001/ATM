import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class BankAccount {
    private String accountNumber;
    private double balance;

    public BankAccount(String accNo, double initialBalance) {
        this.accountNumber = accNo;
        this.balance = initialBalance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }
}

public class ATMGUI extends JFrame implements ActionListener {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login components
    private JTextField accField;
    private JButton loginBtn;
    private JLabel loginStatus;

    // ATM components
    private JLabel accLabel, balanceLabel;
    private JTextField amountField;
    private JButton depositBtn, withdrawBtn, exitBtn;
    private JTextArea displayArea;

    // Accounts storage
    private Map<String, BankAccount> accounts;
    private BankAccount currentAccount;

    public ATMGUI() {
        setTitle("ATM Machine");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        accounts = new HashMap<>();
        accounts.put("1001", new BankAccount("1001", 5000));
        accounts.put("1002", new BankAccount("1002", 10000));
        accounts.put("1003", new BankAccount("1003", 7500));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Login Screen
        JPanel loginPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        accField = new JTextField();
        loginBtn = new JButton("Login");
        loginStatus = new JLabel("Enter Account Number", SwingConstants.CENTER);
        loginPanel.add(new JLabel("Account Number:", SwingConstants.CENTER));
        loginPanel.add(accField);
        loginPanel.add(loginBtn);
        loginPanel.add(loginStatus);
        mainPanel.add(loginPanel, "Login");

        // ATM Screen
        JPanel atmPanel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        accLabel = new JLabel("Account: ", SwingConstants.CENTER);
        balanceLabel = new JLabel("Balance: ", SwingConstants.CENTER);
        topPanel.add(accLabel);
        topPanel.add(balanceLabel);

        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        amountField = new JTextField();
        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        exitBtn = new JButton("Exit");

        centerPanel.add(new JLabel("Amount:"));
        centerPanel.add(amountField);
        centerPanel.add(depositBtn);
        centerPanel.add(withdrawBtn);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 1));
        displayArea = new JTextArea(6, 30);
        displayArea.setEditable(false);
        bottomPanel.add(exitBtn);

        atmPanel.add(topPanel, BorderLayout.NORTH);
        atmPanel.add(centerPanel, BorderLayout.CENTER);
        atmPanel.add(new JScrollPane(displayArea), BorderLayout.SOUTH);
        atmPanel.add(bottomPanel, BorderLayout.EAST);

        mainPanel.add(atmPanel, "ATM");

        add(mainPanel);

        // Listeners
        loginBtn.addActionListener(e -> login());
        depositBtn.addActionListener(this);
        withdrawBtn.addActionListener(this);
        exitBtn.addActionListener(e -> {
            currentAccount = null;
            accField.setText("");
            loginStatus.setText("Enter Account Number");
            cardLayout.show(mainPanel, "Login");
        });

        cardLayout.show(mainPanel, "Login");
    }

    private void login() {
        String accNo = accField.getText().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc != null) {
            currentAccount = acc;
            accLabel.setText("Account: " + currentAccount.getAccountNumber());
            balanceLabel.setText("Balance: " + currentAccount.getBalance());
            displayArea.setText("Welcome! Account " + accNo + "\n");
            cardLayout.show(mainPanel, "ATM");
        } else {
            loginStatus.setText("❌ Invalid Account Number!");
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (currentAccount == null) return;

        try {
            double amt = amountField.getText().isEmpty() ? 0 : Double.parseDouble(amountField.getText());

            if (e.getSource() == depositBtn) {
                currentAccount.deposit(amt);
                displayArea.append("Deposited: " + amt + "\n");
            } else if (e.getSource() == withdrawBtn) {
                if (currentAccount.withdraw(amt)) {
                    displayArea.append("Withdrawn: " + amt + "\n");
                } else {
                    displayArea.append("❌ Insufficient balance!\n");
                }
            }

            balanceLabel.setText("Balance: " + currentAccount.getBalance());
            amountField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ATMGUI().setVisible(true));
    }
}

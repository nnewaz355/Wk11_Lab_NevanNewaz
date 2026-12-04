package com.nn.week11;

import java.math.BigDecimal;
import java.util.List;

import com.nn.week11.model.Account;
import com.nn.week11.model.BankTransaction;
import com.nn.week11.service.AtmService;

import javafx.application.Application;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
	private final AtmService service = new AtmService();
	private Stage stage;
	private Account account;
	private Label status;
	
	public void start(Stage stage) {
		this.stage = stage;
		stage.setTitle("Campus Bank ATM Simulator");
		showLogin();
		stage.show();
	}
	
	private void showLogin() {
		Label title = new Label("CAMPUS BANK");
		title.setStyle("-fx-font-size:25px; -fx-font-weight:bold; -fx-text-fill:#17365D;");
		TextField number = new TextField();
		number.setPromptText("Account number");
		PasswordField pin = new PasswordField();
		pin.setPromptText("PIN");
		Button login = new Button("Login");
		login.setDefaultButton(true);
		Label message = new Label();
		login.setOnAction(e -> {
			if (number.getText().isBlank() || pin.getText().isBlank()) {
				message.setText("Enter account number and PIN");
				return;
			}
			login.setDisable(true);
			message.setText("Checking account...");
			Task<Account> task = new Task<>() {
				@Override
				protected Account call() throws Exception {
					return service.login(number.getText().trim(), pin.getText());
				}
			};
			task.setOnSucceeded(x -> {
				login.setDisable(false);
				if(task.getValue() == null) {
					message.setText("Invalid account number or PIN.");
				} else {
					account = task.getValue();
					showDashboard();
				}
			});
			task.setOnFailed(x -> {
				login.setDisable(false);
				message.setText("Login error: "+ error(task.getException()));
			});
			runTask(task);
		});
		VBox box = new VBox(12, title, new Label("ATM Banking Simulator"), number, pin, login, message);
		box.setAlignment(Pos.CENTER);
		box.setPadding(new Insets(30));
		box.setMaxHeight(350);
		StackPane root = new StackPane(box);
		root.setStyle("-fx-background-color: #F2F6FA");
		stage.setScene(new Scene(root, 520, 420));
	}
	
	private void showDashboard() {
		Label title = new Label("CAMPUS BANK");
		title.setStyle("-fx-font-size:25px; -fx-font-weight:bold; -fx-text-fill:#17365D;");
		Label customer = new Label("Welcome, "+account.getCustomerName());
		Label number = new Label("Account: "+("*".repeat(account.getAccountNumber().length()-4))
				+ account.getAccountNumber().substring(Math.max(0, account.getAccountNumber().length() - 4)));
		Label balance = new Label();
		balance.setStyle("-fx-font-size:20px;-fx-font-weight:bold");
		updateBalance(balance);
		
		TextField amount = new TextField();
		amount.setPromptText("Amount (e.g. 25.00)");
		Button deposit = new Button("Deposit");
		Button withdraw = new Button("Withdraw");
		Button refresh = new Button("Refresh Balance");
		Button historyButton = new Button("Refresh History");
		Button logout = new Button("Logout");
		status = new Label("Ready.");
		ProgressIndicator progress = new ProgressIndicator();
		progress.setMaxSize(22, 22);
		progress.setVisible(false);
		TableView<BankTransaction> table = createHistoryTable();
		
		deposit.setOnAction(e -> {
			moneyOperation(amount, true, deposit, withdraw, refresh, historyButton, progress, balance, table);
		});
		withdraw.setOnAction(e -> {
			moneyOperation(amount, false, deposit, withdraw, refresh, historyButton, progress, balance, table);
		});
		refresh.setOnAction(e -> {
			refreshBalance(balance, refresh, progress);
		});
		historyButton.setOnAction(e -> {
			loadHistory(table, historyButton, progress);
		});
		logout.setOnAction(e -> {
			account = null;
			showLogin();
		});
		
		HBox actions = new HBox(9, deposit, withdraw, refresh);
		actions.setAlignment(Pos.CENTER_LEFT);
		HBox statusRow = new HBox(8, progress, status);
		statusRow.setAlignment(Pos.CENTER_LEFT);
		VBox content = new VBox(15, title, new HBox(18, customer, number), 
				balance, new Separator(),
				new Label("ATM Operations"), amount, actions, new Separator(), new Label("Recent Transactions"), table,
				historyButton, statusRow, logout);
		content.setPadding(new Insets(22));
		stage.setScene(new Scene(content, 850, 650));
		loadHistory(table, historyButton, progress);
	}
	
	private TableView<BankTransaction> createHistoryTable() {
		TableView<BankTransaction> table = new TableView<>();
		TableColumn<BankTransaction, Number> id = new TableColumn<>("ID");
		id.setCellValueFactory(v -> new SimpleLongProperty(v.getValue().getTransactionId()));
		TableColumn<BankTransaction, String> type = new TableColumn<>("Type");
		type.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getTransactionType()));
		TableColumn<BankTransaction, String> amount = new TableColumn<>("Amount");
		amount.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getAmount().toPlainString()));
		TableColumn<BankTransaction, String> after = new TableColumn<>("Balance After");
		after.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getBalanceAfter().toPlainString()));
		TableColumn<BankTransaction, String> time = new TableColumn<>("Date / Time");
		time.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getTransactionTime().toString()));
		table.getColumns().addAll(id,type, amount, after, time);
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		table.setPrefHeight(230);
		return table;
	}
	
	private void moneyOperation(TextField field, boolean isDeposit, Button dep, Button wd, Button ref, Button hist, ProgressIndicator progress, Label balance, TableView<BankTransaction> table) {
		BigDecimal value;
		try {
			value=new BigDecimal(field.getText().trim());
			if (value.compareTo(BigDecimal.ZERO)<=0 || value.scale()>2) {
				status.setText("Enter a positive amount with up to 2 decimal places.");
			    return;
			}
		} catch (Exception ex) {
			status.setText("Enter a valid amount, e.g. 25.00.");
			return;
		}
		setBusy(true, dep, wd, ref, hist, progress);
		status.setText(isDeposit?"Deposit completed.":"Withdrawal completed.");
		
		Task<Account> task = new Task<>() {
			@Override
			protected Account call() throws Exception{
				return isDeposit?service.deposit(account.getAccountId(), value):service.withdraw(account.getAccountId(), value);
			}
			
		};
		task.setOnSucceeded(e->{
			account=task.getValue();
			updateBalance(balance);
			field.clear();
			status.setText(isDeposit?"Deposit completed.":"Withdrawal completed.");
			setBusy(false, dep, wd, ref, hist, progress);
			loadHistory(table, hist, progress);
		});
		task.setOnFailed(e->{
			status.setText("Operation failed: "+error(task.getException()));
			setBusy(false, dep, wd, ref, hist, progress);
		});
		runTask(task);
	}
	
	private void refreshBalance(Label balance, Button button, ProgressIndicator progress) {
		button.setDisable(true);
		Task<Account> task = new Task<>() {
			@Override protected Account call() throws Exception {return service.getAccount(account.getAccountId());}
		};
		task.setOnSucceeded(e->{
			account=task.getValue();
			updateBalance(balance);
			status.setText("Balance refreshed.");
			button.setDisable(false);
		});
		task.setOnFailed(e->{
			status.setText("Refresh failed: "+error(task.getException()));
			button.setDisable(false);
		});
		runTask(task);
	}
	
	private void loadHistory(TableView<BankTransaction> table, Button button, ProgressIndicator progress) {
		if (button!=null) {
			button.setDisable(true);
		}
		if (progress!=null) {
			progress.setVisible(true);
		}
		Task<List<BankTransaction>> task = new Task<>() {
			@Override
			protected List<BankTransaction> call() throws Exception{
				return service.getRecentTransactions(account.getAccountId());
			}
		};
		task.setOnSucceeded(e->{
			table.setItems(FXCollections.observableArrayList(task.getValue()));
			if (button != null) {
				button.setDisable(false);
			}
			if (progress!=null) {
				progress.setVisible(false);
			}
		});
		task.setOnFailed(e->{
			status.setText("History error: "+error(task.getException()));
			if (button != null) {
				button.setDisable(false);
			}
			if (progress!=null) {
				progress.setVisible(false);
			}
		});
		runTask(task);
	}
	
	private void setBusy(boolean busy, Button dep, Button wd, Button ref, Button hist, ProgressIndicator progress) {
		dep.setDisable(busy);
		wd.setDisable(busy);
		ref.setDisable(busy);
		hist.setDisable(busy);
		progress.setVisible(busy);
	}
	
	private void updateBalance(Label label) {
		label.setText("Available Balance: $"+account.getBalance().toPlainString());
	}
	
	private void runTask(Task<?> task) {
		Thread t = new Thread(task, "ATM-Background-Worker");
		t.setDaemon(true);
		t.start();
	}
	
	private String error(Throwable t) {
		return t==null||t.getMessage()==null?"Unexpected error":t.getMessage();
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}

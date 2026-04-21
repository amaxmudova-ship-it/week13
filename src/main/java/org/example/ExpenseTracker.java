package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.lang.String;

import java.io.*;

public class ExpenseTracker extends Application {
    private Label statusLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        statusLabel=new Label();
        Label cathegorylabel =new Label("Cathegory");
        TextField cathegoryField=new TextField();
        Label Amountlabel =new Label("Amount");
        TextField amountField =new TextField();
        Label notelabel=new Label("Note");
        TextField notefield =new TextField();
        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(180);
        GridPane pane=new GridPane();
        pane.setVgap(12);
        pane.setHgap(10);
        pane.setPadding(new Insets(20));
        pane.add(cathegorylabel, 0, 0);
        pane.add(cathegoryField, 1, 0);

        pane.add(Amountlabel, 0, 1);
        pane.add(amountField, 1, 1);

        pane.add(notelabel, 0, 2);
        pane.add(notefield, 1, 2);

        Button add=new Button("Add Expense");
        add.setOnAction(e->{
            String cathegory =cathegoryField.getText().trim();
            String amountText= amountField.getText().trim();
            String note = notefield.getText().trim();
            if(cathegory.isEmpty()|| amountText.isEmpty()){
                showError("Cathegory and Amount are required");
            }
            double amount;
            try{
                amount=Double.parseDouble(amountText);
            } catch(NumberFormatException ex){
                showError("Invalid amount");
                return;

            }
            try (BufferedWriter writer=new BufferedWriter(new FileWriter("expense.txt",true))){
                writer.write(cathegory +"|"+ amount +"|"+ note);
                writer.newLine();
                showSuccess("Saved!");
            } catch(IOException ex){
                showError("Error saving file");
            }
        });
        Button show=new Button("Show Summary");
        show.setOnAction(e-> {
            StringBuilder result = new StringBuilder();
            double total = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader("expense.txt"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 2) {
                        String cathegory = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts.length > 2 ? parts[2] : "";
                        total += amount;
                        result.append(String.format("%s----$%2f (%s)\n", cathegory, amount, note));

                    }
                }
                result.append(String.format("\nTotal: $%.2f", total));
                summaryArea.setText(result.toString());
            } catch (FileNotFoundException ex) {
                summaryArea.setText("No expenses yet");
            } catch(IOException ex){
                showError("Error reading file.");
            }
        });

        Button clear=new Button("Clear Fields");
        clear.setOnAction(e->{
            cathegoryField.clear();
            amountField.clear();
            notefield.clear();
            statusLabel.setText("");

                        });

        VBox root=new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(pane,add,show,clear,statusLabel,summaryArea);
        Scene scene=new Scene(root,460,420);
        primaryStage.setTitle("Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();

    }
    private void showError(String message){
        statusLabel.setTextFill(Color.RED);
        statusLabel.setText(message);
    }
    private void showSuccess(String message){
        statusLabel.setTextFill(Color.GREEN);
        statusLabel.setText(message);


    }

}

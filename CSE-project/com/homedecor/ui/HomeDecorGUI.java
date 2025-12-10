package com.homedecor.ui;

import com.homedecor.model.*;
import com.homedecor.service.ProjectService;
import com.homedecor.io.ProjectFileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

public class  HomeDecorGUI {

    private JFrame frame;
    private JComboBox<String> projectTypeCombo;
    private JTextField field1, field2, field3, projectIdField, clientNameField;
    private JLabel field1Label, field2Label, field3Label;
    private JButton calculateButton, saveButton, uploadImageButton;
    private JLabel totalCostLabel, imageLabel;
    private JPanel discountPanel;
    private JTextField discountField, loyaltyField;
    private JLabel totalAfterDiscountLabel;

    private File selectedImage;

    public HomeDecorGUI() {
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Home Decor Project");
        frame.setBounds(100, 100, 600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Project Type
        gbc.gridx = 0; gbc.gridy = 0;
        frame.add(new JLabel("Project Type:"), gbc);

        projectTypeCombo = new JComboBox<>(new String[]{"Room", "Office", "Event"});
        gbc.gridx = 1; gbc.gridy = 0;
        frame.add(projectTypeCombo, gbc);

        // Project ID
        gbc.gridx = 0; gbc.gridy = 1;
        frame.add(new JLabel("Project ID:"), gbc);
        projectIdField = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1;
        frame.add(projectIdField, gbc);

        // Client Name
        gbc.gridx = 0; gbc.gridy = 2;
        frame.add(new JLabel("Client Name:"), gbc);
        clientNameField = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        frame.add(clientNameField, gbc);

        // Dynamic Fields
        field1Label = new JLabel("Field1:");
        field2Label = new JLabel("Field2:");
        field3Label = new JLabel("Field3:");
        field1 = new JTextField();
        field2 = new JTextField();
        field3 = new JTextField();

        gbc.gridx = 0; gbc.gridy = 3; frame.add(field1Label, gbc);
        gbc.gridx = 1; gbc.gridy = 3; frame.add(field1, gbc);

        gbc.gridx = 0; gbc.gridy = 4; frame.add(field2Label, gbc);
        gbc.gridx = 1; gbc.gridy = 4; frame.add(field2, gbc);

        gbc.gridx = 0; gbc.gridy = 5; frame.add(field3Label, gbc);
        gbc.gridx = 1; gbc.gridy = 5; frame.add(field3, gbc);

        // Image Upload
        uploadImageButton = new JButton("Upload Image");
        gbc.gridx = 0; gbc.gridy = 6; frame.add(uploadImageButton, gbc);
        imageLabel = new JLabel("No file selected");
        gbc.gridx = 1; gbc.gridy = 6; frame.add(imageLabel, gbc);

        uploadImageButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedImage = chooser.getSelectedFile();
                imageLabel.setText(selectedImage.getName());
            }
        });

        // Discount Panel
        discountPanel = new JPanel();
        discountPanel.setBorder(BorderFactory.createTitledBorder("Discount"));
        discountPanel.setLayout(new FlowLayout());
        discountField = new JTextField(5);
        loyaltyField = new JTextField(5);
        totalAfterDiscountLabel = new JLabel("Total after discount: 0.0");

        discountPanel.add(new JLabel("Discount %:"));
        discountPanel.add(discountField);
        discountPanel.add(new JLabel("Loyalty Bonus:"));
        discountPanel.add(loyaltyField);
        discountPanel.add(totalAfterDiscountLabel);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        frame.add(discountPanel, gbc);
        gbc.gridwidth = 1;

        // Buttons
        calculateButton = new JButton("Calculate");
        saveButton = new JButton("Save");

        gbc.gridx = 0; gbc.gridy = 8; frame.add(calculateButton, gbc);
        gbc.gridx = 1; gbc.gridy = 8; frame.add(saveButton, gbc);

        totalCostLabel = new JLabel("Total Cost: 0.0");
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        frame.add(totalCostLabel, gbc);
        gbc.gridwidth = 1;

        // Project Type Listener
        projectTypeCombo.addActionListener(e -> updateFieldLabels());

        // Calculate Button Listener
        calculateButton.addActionListener(e -> calculateCost());

        // Save Button Listener
        saveButton.addActionListener(e -> saveProject());

        updateFieldLabels();
        frame.setVisible(true);
    }

    private void updateFieldLabels() {
        String type = (String) projectTypeCombo.getSelectedItem();
        if ("Room".equals(type)) {
            field1Label.setText("Space (sq ft):");
            field2Label.setText("Cost per sq ft:");
            field3Label.setText("Material Cost:");
        } else if ("Office".equals(type)) {
            field1Label.setText("Floor Area:");
            field2Label.setText("Cost per sq ft:");
            field3Label.setText("Complexity Factor:");
        } else if ("Event".equals(type)) {
            field1Label.setText("Base Fee:");
            field2Label.setText("Number of Guests:");
            field3Label.setText("Cost per Guest:");
        }
    }

    private void calculateCost() {
        try {
            String projectId = projectIdField.getText();
            String clientName = clientNameField.getText();
            if (projectId.isEmpty() || clientName.isEmpty()) {
                showMessage("Project ID and Client Name cannot be empty!");
                return;
            }

            String type = (String) projectTypeCombo.getSelectedItem();
            DecorationProject project;

            if ("Room".equals(type)) {
                double space = Double.parseDouble(field1.getText());
                double costPerSqFt = Double.parseDouble(field2.getText());
                double material = Double.parseDouble(field3.getText());
                project = new RoomDecor(projectId, clientName, space, costPerSqFt, material);

            } else if ("Office".equals(type)) {
                double area = Double.parseDouble(field1.getText());
                double costPerSqFt = Double.parseDouble(field2.getText());
                double complexity = Double.parseDouble(field3.getText());
                project = new OfficeDecor(projectId, clientName, area, costPerSqFt, complexity);

            } else { // Event
                double baseFee = Double.parseDouble(field1.getText());
                int guests = Integer.parseInt(field2.getText());
                double costPerGuest = Double.parseDouble(field3.getText());
                project = new EventDecor(projectId, clientName, baseFee, guests, costPerGuest);
            }

            double totalCost = project.calculateCost();
            totalCostLabel.setText("Total Cost: " + totalCost);

            double discount = discountField.getText().isEmpty() ? 0 : Double.parseDouble(discountField.getText());
            double loyalty = loyaltyField.getText().isEmpty() ? 0 : Double.parseDouble(loyaltyField.getText());

            ProjectService service = new ProjectService();
            double totalAfterDiscount = service.applyDiscount(totalCost, discount, loyalty);
            totalAfterDiscountLabel.setText("Total after discount: " + totalAfterDiscount);

        } catch (NumberFormatException e) {
            showMessage("Please enter valid numbers in all fields!");
        }
    }

    private void saveProject() {
        try {
            calculateCost(); // ensure totalCostLabel is updated

            String projectId = projectIdField.getText();
            String clientName = clientNameField.getText();
            if (projectId.isEmpty() || clientName.isEmpty()) {
                showMessage("Project ID and Client Name cannot be empty!");
                return;
            }

            String type = (String) projectTypeCombo.getSelectedItem();
            DecorationProject project;

            if ("Room".equals(type)) {
                double space = Double.parseDouble(field1.getText());
                double costPerSqFt = Double.parseDouble(field2.getText());
                double material = Double.parseDouble(field3.getText());
                project = new RoomDecor(projectId, clientName, space, costPerSqFt, material);

            } else if ("Office".equals(type)) {
                double area = Double.parseDouble(field1.getText());
                double costPerSqFt = Double.parseDouble(field2.getText());
                double complexity = Double.parseDouble(field3.getText());
                project = new OfficeDecor(projectId, clientName, area, costPerSqFt, complexity);

            } else { // Event
                double baseFee = Double.parseDouble(field1.getText());
                int guests = Integer.parseInt(field2.getText());
                double costPerGuest = Double.parseDouble(field3.getText());
                project = new EventDecor(projectId, clientName, baseFee, guests, costPerGuest);
            }

            ProjectFileHandler.saveProject(project);
            showMessage("Project saved successfully!");

        } catch (IOException e) {
            showMessage("Error saving project: " + e.getMessage());
        } catch (NumberFormatException e) {
            showMessage("Please enter valid numbers in all fields!");
        }
    }

    private void showMessage(String message) {
        JLabel label = new JLabel(message);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        JOptionPane.showMessageDialog(frame, label);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HomeDecorGUI::new);
    }
}

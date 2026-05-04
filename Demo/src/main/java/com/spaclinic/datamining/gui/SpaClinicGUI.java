package com.spaclinic.datamining.gui;

import com.spaclinic.datamining.classification.TimeSlotRecommendation;
import com.spaclinic.datamining.clustering.ClusterProfile;
import com.spaclinic.datamining.controller.MainController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * GUI Application for Spa Clinic Data Mining System
 */
public class SpaClinicGUI extends JFrame {

    private MainController controller;
    private JTextArea resultArea;
    private JButton initButton;
    private JPanel customerPanel;
    private JPanel bookingPanel;
    private JPanel serviceRecommendationPanel;

    // Customer Profile Components
    private JTextField visitCountField;
    private JTextField totalSpentField;
    private JTextField avgRatingField;
    private JTextField avgDaysField;
    private JButton identifyButton;

    // Booking Components
    private JTextField ageField;
    private JComboBox<String> genderCombo;
    private JComboBox<String> serviceCombo;
    private JTextField priceField;
    private JCheckBox returningCheck;
    private JButton recommendButton;

    // Service Recommendation Components
    private JComboBox<String> serviceRecommendationCombo;
    private JButton serviceRecommendButton;

    public SpaClinicGUI() {
        controller = new MainController();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Hệ thống Khai phá Dữ liệu - Spa Clinic");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Content area with split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);

        // Left panel - Input Forms
        JPanel leftPanel = createInputPanel();
        splitPane.setLeftComponent(new JScrollPane(leftPanel));

        // Right panel - Results
        JPanel rightPanel = createResultPanel();
        splitPane.setRightComponent(rightPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);

        // Disable input panels until initialized
        enableInputPanels(false);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());
        panel.setBackground(new Color(0, 102, 204));

        JLabel titleLabel = new JLabel("HỆ THỐNG KHAI PHÁ DỮ LIỆU - SPA CLINIC", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(15, 10, 15, 10));

        initButton = new JButton("Khởi tạo Hệ thống");
        initButton.setFont(new Font("Arial", Font.BOLD, 14));
        initButton.addActionListener(new InitializeAction());

        panel.add(titleLabel, BorderLayout.CENTER);
        panel.add(initButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Customer Identification Panel
        customerPanel = createCustomerPanel();
        panel.add(customerPanel);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Service Recommendation Panel
        serviceRecommendationPanel = createServiceRecommendationPanel();
        panel.add(serviceRecommendationPanel);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Booking Recommendation Panel
        bookingPanel = createBookingPanel();
        panel.add(bookingPanel);

        return panel;
    }

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Nhận Diện Khách Hàng (Phân Cụm)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Visit Count
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Số lần đến:"), gbc);
        gbc.gridx = 1;
        visitCountField = new JTextField(15);
        visitCountField.setText("25");
        panel.add(visitCountField, gbc);

        // Total Spent
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Tổng chi tiêu (VND):"), gbc);
        gbc.gridx = 1;
        totalSpentField = new JTextField(15);
        totalSpentField.setText("4500000");
        panel.add(totalSpentField, gbc);

        // Avg Rating
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Đánh giá TB (1-5):"), gbc);
        gbc.gridx = 1;
        avgRatingField = new JTextField(15);
        avgRatingField.setText("4.7");
        panel.add(avgRatingField, gbc);

        // Avg Days Between Visits
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("TB ngày giữa các lần:"), gbc);
        gbc.gridx = 1;
        avgDaysField = new JTextField(15);
        avgDaysField.setText("12");
        panel.add(avgDaysField, gbc);

        // Identify Button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        identifyButton = new JButton("Nhận Diện Loại Khách Hàng");
        identifyButton.addActionListener(new IdentifyCustomerAction());
        panel.add(identifyButton, gbc);

        return panel;
    }

    private JPanel createServiceRecommendationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Gợi Ý Dịch Vụ Kèm Theo (Luật Kết Hợp)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Service selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Chọn dịch vụ:"), gbc);
        gbc.gridx = 1;
        serviceRecommendationCombo = new JComboBox<>(controller.getAvailableServices());
        panel.add(serviceRecommendationCombo, gbc);

        // Recommend Button
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        serviceRecommendButton = new JButton("Gợi Ý Dịch Vụ Kèm Theo");
        serviceRecommendButton.addActionListener(new ServiceRecommendationAction());
        panel.add(serviceRecommendButton, gbc);

        return panel;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Gợi Ý Đặt Lịch (Cây Quyết Định & Luật Kết Hợp)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Age
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Tuổi:"), gbc);
        gbc.gridx = 1;
        ageField = new JTextField(15);
        ageField.setText("35");
        panel.add(ageField, gbc);

        // Gender
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Giới tính:"), gbc);
        gbc.gridx = 1;
        genderCombo = new JComboBox<>(new String[] { "Nam", "Nữ" });
        genderCombo.setSelectedItem("Nữ");
        panel.add(genderCombo, gbc);

        // Service
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Dịch vụ:"), gbc);
        gbc.gridx = 1;
        serviceCombo = new JComboBox<>(controller.getAvailableServices());
        panel.add(serviceCombo, gbc);

        // Price
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Giá (VND):"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField(15);
        priceField.setText("650000");
        panel.add(priceField, gbc);

        // Returning Customer
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        returningCheck = new JCheckBox("Khách cũ");
        returningCheck.setSelected(true);
        panel.add(returningCheck, gbc);

        // Recommend Button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        recommendButton = new JButton("Gợi Ý Khung Giờ Tối Ưu");
        recommendButton.addActionListener(new RecommendTimeSlotAction());
        panel.add(recommendButton, gbc);

        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Kết Quả"));

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setText("Nhấn 'Khởi tạo Hệ thống' để bắt đầu...\n");

        JScrollPane scrollPane = new JScrollPane(resultArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void enableInputPanels(boolean enabled) {
        Component[] customerComponents = customerPanel.getComponents();
        for (Component comp : customerComponents) {
            comp.setEnabled(enabled);
        }
        Component[] serviceRecommendationComponents = serviceRecommendationPanel.getComponents();
        for (Component comp : serviceRecommendationComponents) {
            comp.setEnabled(enabled);
        }
        Component[] bookingComponents = bookingPanel.getComponents();
        for (Component comp : bookingComponents) {
            comp.setEnabled(enabled);
        }
        identifyButton.setEnabled(enabled);
        serviceRecommendButton.setEnabled(enabled);
        recommendButton.setEnabled(enabled);
    }

    // Action Listeners
    private class InitializeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            initButton.setEnabled(false);
            resultArea.setText("Đang khởi tạo hệ thống...\nVui lòng đợi trong giây lát.\n\n");

            // Run initialization in background thread
            SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
                @Override
                protected Void doInBackground() throws Exception {
                    controller.initialize();
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // Check for exceptions
                        resultArea.append("✓ Hệ thống đã khởi tạo thành công!\n\n");
                        resultArea.append("Bạn có thể:\n");
                        resultArea.append("1. Nhận diện loại khách hàng bằng phân cụm\n");
                        resultArea.append("2. Gợi ý dịch vụ kèm theo bằng luật kết hợp\n");
                        resultArea.append("3. Gợi ý khung giờ bằng cây quyết định\n\n");
                        enableInputPanels(true);
                        initButton.setText("Khởi tạo lại");
                        initButton.setEnabled(true);
                    } catch (Exception ex) {
                        resultArea.append("Lỗi: " + ex.getMessage() + "\n");
                        initButton.setEnabled(true);
                    }
                }
            };
            worker.execute();
        }
    }

    private class IdentifyCustomerAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                double visitCount = Double.parseDouble(visitCountField.getText());
                double totalSpent = Double.parseDouble(totalSpentField.getText());
                double avgRating = Double.parseDouble(avgRatingField.getText());
                double avgDays = Double.parseDouble(avgDaysField.getText());

                ClusterProfile profile = controller.identifyCustomer(visitCount, totalSpent, avgRating, avgDays);

                resultArea.setText("=== KẾT QUẢ NHẬN DIỆN KHÁCH HÀNG ===\n\n");
                resultArea.append("Hồ sơ khách hàng:\n");
                resultArea.append("  Số lần đến: " + (int) visitCount + "\n");
                resultArea.append("  Tổng chi tiêu: " + String.format("%,.0f VND", totalSpent) + "\n");
                resultArea.append("  Đánh giá TB: " + avgRating + "\n");
                resultArea.append("  TB ngày giữa các lần: " + (int) avgDays + "\n\n");
                resultArea.append("→ NHẬN DIỆN LÀ: " + profile.getClusterName() + "\n\n");
                resultArea.append("Thống kê cụm:\n");
                resultArea.append("  Số khách trong cụm: " + profile.getCustomerCount() + "\n");
                resultArea
                        .append("  TB tổng chi tiêu: " + String.format("%,.0f VND", profile.getAvgTotalSpent()) + "\n");
                resultArea.append("  TB số lần đến: " + String.format("%.1f", profile.getAvgVisitCount()) + "\n");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SpaClinicGUI.this,
                        "Vui lòng nhập số hợp lệ", "Lỗi Nhập Liệu", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                resultArea.setText("Lỗi: " + ex.getMessage() + "\n");
            }
        }
    }

    private class RecommendTimeSlotAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int age = Integer.parseInt(ageField.getText());
                String genderVN = (String) genderCombo.getSelectedItem();
                // Map Vietnamese to English for model
                String gender = genderVN.equals("Nam") ? "Male" : "Female";
                String service = (String) serviceCombo.getSelectedItem();
                double price = Double.parseDouble(priceField.getText());
                int isReturning = returningCheck.isSelected() ? 1 : 0;

                List<TimeSlotRecommendation> recommendations = controller.getTimeSlotRecommendations(age, gender,
                        service, price, isReturning);

                resultArea.setText("=== GỢI Ý KHUNG GIờ TỐI ƯU ===\n\n");
                resultArea.append("Thông tin khách hàng:\n");
                resultArea.append("  Tuổi: " + age + "\n");
                resultArea.append("  Giới tính: " + genderVN + "\n");
                resultArea.append("  Dịch vụ: " + service + "\n");
                resultArea.append("  Giá: " + String.format("%,.0f VND", price) + "\n");
                resultArea.append("  Khách cũ: " + (isReturning == 1 ? "Có" : "Không") + "\n\n");

                if (recommendations.isEmpty()) {
                    resultArea.append("⚠ Không có khung giờ nào dự đoán độ hài lòng CAO.\n");
                    resultArea.append("Hãy thử điều chỉnh dịch vụ hoặc các thông số khác.\n");
                } else {
                    resultArea.append("✓ KHUNG GIờ ĐƯỢC GỢI Ý (Độ hài lòng Cao):\n\n");
                    for (TimeSlotRecommendation rec : recommendations) {
                        resultArea.append(String.format("  ✓ %s (Độ tin cậy: %.2f%%)\n",
                                rec.getTimeBucket(), rec.getConfidence() * 100));
                    }
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SpaClinicGUI.this,
                        "Vui lòng nhập số hợp lệ", "Lỗi Nhập Liệu", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                resultArea.setText("Lỗi: " + ex.getMessage() + "\n");
            }
        }
    }

    private class ServiceRecommendationAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String selectedService = (String) serviceRecommendationCombo.getSelectedItem();

                String recommendations = controller.getServiceRecommendations(selectedService);
                resultArea.setText(recommendations);

            } catch (Exception ex) {
                resultArea.setText("Lỗi: " + ex.getMessage() + "\n");
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SpaClinicGUI gui = new SpaClinicGUI();
            gui.setVisible(true);
        });
    }
}

package view;

import controllers.UserController;
import controllers.JobController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import models.ExportExcel;
import models.ExportExcelDAO;
import models.Job;
import models.JobDAO;
import models.JobStatistic;
import models.SalaryDAO;
import models.Session;
import models.User;
import models.UserDAO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
//import controllers.Controller;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author Dang dinh duc
 */
public class Admin extends javax.swing.JFrame {
    private String[] tableEditorColumnName = {"#", "Họ và Tên", "Email", "Địa chỉ", "Số điện thoại"};
    private String[] tableJobColumnName = {"#", "Tên công việc", "Chi tiết", "Trạng thái"};
    private String[] txtStatus = {"", "assigne", "confirm", "complete"};
    private int jobSelectedId = 0;
    
    /**
     * Creates new form main
     */
    public Admin() {
        initComponents();
        loadTableEditors();
        this.setLocationRelativeTo(null);
    }
    
    public void createBarChart() {
        System.out.println("EditorId = " + labelEmployeeNumber.getText());

        int editorId;
        try {
            editorId = Integer.parseInt(labelEmployeeNumber.getText());
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        UserController editorController = new UserController();
        List<JobStatistic> statistic = editorController.jobStatistic(editorId);

        if (statistic == null || statistic.isEmpty()) {
            System.out.println("JobStatistic rỗng");
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (JobStatistic st : statistic) {
            System.out.println("Month: " + st.getMonth() + " | Count: " + st.getCount());
            dataset.addValue(st.getCount(), "Sản phẩm", st.getMonth());
        }

        JFreeChart chart = ChartFactory.createBarChart(
            "Thống kê công việc",
            "Công việc",
            "Số lượng",
            dataset
        );
        ChartPanel chartPanel = new ChartPanel(chart);
        barChart.setPreferredSize(new Dimension(240, 240));

        if (barChart == null) {
            System.err.println("Panel barChart chưa được khởi tạo!");
            return;
        }

        // Set layout của panel cha thành BorderLayout để chart fill toàn bộ
        barChart.setLayout(new BorderLayout());
        barChart.removeAll();

        // Thêm chart vào panel, BorderLayout.CENTER sẽ tự fill
        barChart.add(chartPanel, BorderLayout.CENTER);

        // Cập nhật panel
        barChart.validate(); // tương tự revalidate + layout lại
        barChart.repaint();  // vẽ lại panel

        System.out.println("Chart added to panel");
    }

    public void exportToExcel() {
        // Khởi tạo dữ liệu mẫu
        // Sử dụng DAO để lấy dữ liệu và chuyển trạng thái công việc sang text
        ArrayList<String[]> data = new ArrayList<>();
        data.add(new String[]{"ID", "Tên", "Chi tiết công việc", "Trạng thái"});

        List<ExportExcel> exportData = new ArrayList<>();
        ExportExcelDAO exportExcelDAO = new ExportExcelDAO();
        exportData = exportExcelDAO.exportExcel(labelEmployeeNumber.getText()); //idEditor

        for (ExportExcel dataExport : exportData) {
            data.add(new String[]{
                dataExport.getId(),
                dataExport.getJobName(),
                dataExport.getJobDetail(),
                dataExport.getStatus()
            });
        }

        // Chọn thư mục để lưu file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu file Excel"); // tiêu đề hộp thoại

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.endsWith(".xlsx")) {
                filePath += ".xlsx"; // thêm đuôi file .xlsx
            }

            try {
                Workbook workbook = new XSSFWorkbook();

                // Tạo sheet trong workbook
                Sheet sheet = workbook.createSheet("Công việc");

                // Ghi dữ liệu vào sheet
                for (int i = 0; i < data.size(); i++) {
                    Row row = sheet.createRow(i);
                    String[] rowData = data.get(i);
                    for (int j = 0; j < rowData.length; j++) {
                        Cell cell = row.createCell(j);
                        cell.setCellValue(rowData[j]);
                    }
                }

                // Lưu file ra đường dẫn đã chọn
                try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                    workbook.write(fileOut);
                }

                JOptionPane.showMessageDialog(
                    null,
                    "Xuất file thành công: " + filePath
                );

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "Đã xảy ra lỗi khi xuất file: " + ex.getMessage()
                );
            }
        }
    }

    
    public void loadTableJobs() {
        DefaultTableModel tableModelJob = new DefaultTableModel(
                tableJobColumnName, 0
        );
        JobDAO jobDAO = new JobDAO();
        List<Job> jobs = jobDAO.listJob(Integer.parseInt(labelEmployeeNumber.getText()));
        try {
            for (Job job : jobs) {
                tableModelJob.addRow(new Object[] {
                    job.getId(),
                    job.getJob_name(),
                    job.getJob_detail(),
                    this.txtStatus[job.getStatus()]
                });
            }
            tableJobs.setModel(tableModelJob);
            tableJobs.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
                @Override
                public void valueChanged(ListSelectionEvent e) {
                    int selectedRow = tableJobs.getSelectedRow();
                    if (selectedRow != -1) {
                        // render data to textfield
                        txtJobName.setText(tableJobs.getValueAt(selectedRow, 1).toString());
                        txtJobDescription.setText(tableJobs.getValueAt(selectedRow, 2).toString());
                        txtJobStatus.setSelectedItem(tableJobs.getValueAt(selectedRow, 3).toString());
                        // De biet job nao duoc chon
                        jobSelectedId = Integer.parseInt(tableJobs.getValueAt(selectedRow, 0).toString());
                    }
                }   
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void loadTableEditors() {
        DefaultTableModel tableModelEditor  = new DefaultTableModel(
                tableEditorColumnName, 0
        );
        UserDAO editorDAO = new UserDAO();
        List<User> editors = editorDAO.listUser();
        try {
            for (User editor : editors) {
                tableModelEditor.addRow(new Object[] {
                   editor.getId(),
                   editor.getName(),
                   editor.getEmail(),
                   editor.getAddress(),
                   editor.getPhone()
                });
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        tblEditors.setModel(tableModelEditor);
        tblEditors.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int selectedRow = tblEditors.getSelectedRow();
                if (selectedRow != -1) {
                    // Render data to textfield
                    //txtEmployeeNumber.setText(tblEditors.getValueAt(selectedRow, 0).toString());
                    txtFullName.setText(tblEditors.getValueAt(selectedRow, 1).toString());
                    txtEmail.setText(tblEditors.getValueAt(selectedRow, 2).toString());
                    txtAddress.setText(tblEditors.getValueAt(selectedRow, 3).toString());
                    txtPhone.setText(tblEditors.getValueAt(selectedRow, 4).toString());
                    // Render data to label
                    labelEmployeeNumber.setText(tblEditors.getValueAt(selectedRow, 0).toString());
                    labelFullName.setText(tblEditors.getValueAt(selectedRow, 1).toString());
                    labelEmail.setText(tblEditors.getValueAt(selectedRow, 2).toString());
                    labelAddress.setText(tblEditors.getValueAt(selectedRow, 3).toString());
                    labelPhone.setText(tblEditors.getValueAt(selectedRow, 4).toString());
                    loadTableJobs();
                    createBarChart();
                }
            }
        });
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane5 = new javax.swing.JScrollPane();
        jLayeredPane1 = new javax.swing.JLayeredPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnEditEditor = new javax.swing.JButton();
        btnAddEditor = new javax.swing.JButton();
        txtEmail = new javax.swing.JTextField();
        txtFullName = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        btnDelete = new javax.swing.JButton();
        barChart = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        btnSalaryStatistic = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblEditors = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        labelEmployeeNumber = new javax.swing.JLabel();
        labelFullName = new javax.swing.JLabel();
        labelEmail = new javax.swing.JLabel();
        labelAddress = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txtJobName = new javax.swing.JTextField();
        txtJobDescription = new javax.swing.JTextField();
        txtJobStatus = new javax.swing.JComboBox<>();
        btnJobUpdate = new javax.swing.JButton();
        btnJobAdd = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        btnJobExport = new javax.swing.JButton();
        btnDeleteJob = new javax.swing.JButton();
        txtLogout = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableJobs = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        labelPhone = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(232, 230, 230));
        setPreferredSize(new java.awt.Dimension(1385, 856));

        jScrollPane5.setBackground(new java.awt.Color(0, 0, 0));
        jScrollPane5.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        jLayeredPane1.setPreferredSize(new java.awt.Dimension(1385, 1000));
        jLayeredPane1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Thêm nhân viên ");

        jLabel3.setText("Email");

        jLabel4.setText("Họ và tên");

        jLabel5.setText("Địa chỉ");

        btnEditEditor.setBackground(new java.awt.Color(51, 51, 51));
        btnEditEditor.setForeground(new java.awt.Color(255, 255, 255));
        btnEditEditor.setText("Cập nhật");
        btnEditEditor.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnEditEditor.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnEditEditor.setOpaque(true);
        btnEditEditor.setPreferredSize(new java.awt.Dimension(50, 18));
        btnEditEditor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditEditorActionPerformed(evt);
            }
        });

        btnAddEditor.setBackground(new java.awt.Color(51, 51, 51));
        btnAddEditor.setForeground(new java.awt.Color(255, 255, 255));
        btnAddEditor.setText("Thêm mới");
        btnAddEditor.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnAddEditor.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAddEditor.setOpaque(true);
        btnAddEditor.setPreferredSize(new java.awt.Dimension(56, 18));
        btnAddEditor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAddEditorMouseClicked(evt);
            }
        });
        btnAddEditor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddEditorActionPerformed(evt);
            }
        });

        txtEmail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        txtFullName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        txtFullName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFullNameActionPerformed(evt);
            }
        });

        txtAddress.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        btnDelete.setBackground(new java.awt.Color(51, 51, 51));
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Nghỉ việc");
        btnDelete.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnDelete.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnDelete.setOpaque(true);
        btnDelete.setPreferredSize(new java.awt.Dimension(52, 18));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        barChart.setPreferredSize(new java.awt.Dimension(240, 240));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Thống kê khối lượng công việc");

        javax.swing.GroupLayout barChartLayout = new javax.swing.GroupLayout(barChart);
        barChart.setLayout(barChartLayout);
        barChartLayout.setHorizontalGroup(
            barChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(barChartLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        barChartLayout.setVerticalGroup(
            barChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(barChartLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addContainerGap(160, Short.MAX_VALUE))
        );

        jButton2.setBackground(new java.awt.Color(51, 51, 51));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Đặt lại mật khẩu");
        jButton2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jButton2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jButton2.setOpaque(true);
        jButton2.setPreferredSize(new java.awt.Dimension(88, 18));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        btnSalaryStatistic.setBackground(new java.awt.Color(51, 51, 51));
        btnSalaryStatistic.setForeground(new java.awt.Color(255, 255, 255));
        btnSalaryStatistic.setText("Thống kê lương");
        btnSalaryStatistic.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnSalaryStatistic.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnSalaryStatistic.setOpaque(true);
        btnSalaryStatistic.setPreferredSize(new java.awt.Dimension(85, 18));
        btnSalaryStatistic.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalaryStatisticActionPerformed(evt);
            }
        });

        jScrollPane3.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane3.setForeground(new java.awt.Color(204, 204, 204));

        tblEditors.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Họ và tên", "Email", "Địa chỉ", "Số điện thoại"
            }
        ));
        jScrollPane1.setViewportView(tblEditors);

        jScrollPane3.setViewportView(jScrollPane1);

        jButton3.setBackground(new java.awt.Color(51, 51, 51));
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Thống kê khách hàng");
        jButton3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jButton3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jButton3.setOpaque(true);
        jButton3.setPreferredSize(new java.awt.Dimension(116, 18));
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel2.setText("Số điện thoại");

        txtPhone.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(254, 254, 254)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(327, 327, 327)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtAddress)
                            .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(0, 35, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(165, 165, 165)
                                .addComponent(btnSalaryStatistic, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(43, 43, 43)
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnAddEditor, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnEditEditor, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 607, Short.MAX_VALUE)
                            .addComponent(barChart, javax.swing.GroupLayout.DEFAULT_SIZE, 607, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSalaryStatistic, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel5)
                                .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel2)
                                .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddEditor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditEditor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(barChart, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(194, Short.MAX_VALUE))
        );

        jLayeredPane1.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, 630, 820));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Thông tin cơ bản");
        jLabel6.setName(""); // NOI18N

        jLabel7.setText("Mã nhân viên");

        jLabel8.setText("Họ và tên");

        jLabel9.setText("Email");

        jLabel10.setText("Địa chỉ");

        labelEmployeeNumber.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);

        labelFullName.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);

        labelEmail.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);

        labelAddress.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setText("Chi tiết công việc");
        jLabel15.setMaximumSize(null);
        jLabel15.setMinimumSize(null);
        jLabel15.setName(""); // NOI18N
        jLabel15.setPreferredSize(null);

        jLabel16.setText("Tên công việc");

        jLabel17.setText("Chi tiết");

        jLabel18.setText("Trạng thái");

        txtJobName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        txtJobName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtJobNameActionPerformed(evt);
            }
        });

        txtJobDescription.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        txtJobDescription.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtJobDescriptionActionPerformed(evt);
            }
        });

        txtJobStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "assigne", "confirm", "complete" }));
        txtJobStatus.setBorder(null);
        txtJobStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtJobStatusActionPerformed(evt);
            }
        });

        btnJobUpdate.setBackground(new java.awt.Color(51, 51, 51));
        btnJobUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnJobUpdate.setText("Cập nhật");
        btnJobUpdate.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnJobUpdate.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnJobUpdate.setOpaque(true);
        btnJobUpdate.setPreferredSize(new java.awt.Dimension(50, 18));
        btnJobUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJobUpdateActionPerformed(evt);
            }
        });

        btnJobAdd.setBackground(new java.awt.Color(51, 51, 51));
        btnJobAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnJobAdd.setText("Thêm mới");
        btnJobAdd.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnJobAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnJobAdd.setOpaque(true);
        btnJobAdd.setPreferredSize(new java.awt.Dimension(56, 18));
        btnJobAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJobAddActionPerformed(evt);
            }
        });

        jButton1.setText("jButton1");

        btnJobExport.setBackground(new java.awt.Color(51, 51, 51));
        btnJobExport.setForeground(new java.awt.Color(255, 255, 255));
        btnJobExport.setText("Xuất dữ liệu");
        btnJobExport.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnJobExport.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnJobExport.setOpaque(true);
        btnJobExport.setPreferredSize(new java.awt.Dimension(65, 18));
        btnJobExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnJobExportActionPerformed(evt);
            }
        });

        btnDeleteJob.setBackground(new java.awt.Color(51, 51, 51));
        btnDeleteJob.setForeground(new java.awt.Color(255, 255, 255));
        btnDeleteJob.setText("Xoá");
        btnDeleteJob.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        btnDeleteJob.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnDeleteJob.setOpaque(true);
        btnDeleteJob.setPreferredSize(new java.awt.Dimension(22, 18));
        btnDeleteJob.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteJobActionPerformed(evt);
            }
        });

        txtLogout.setBackground(new java.awt.Color(51, 51, 51));
        txtLogout.setForeground(new java.awt.Color(255, 255, 255));
        txtLogout.setText("Đăng xuất");
        txtLogout.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        txtLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        txtLogout.setOpaque(true);
        txtLogout.setPreferredSize(new java.awt.Dimension(56, 18));
        txtLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtLogoutActionPerformed(evt);
            }
        });

        tableJobs.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Tên công việc", "Chi tiết", "Trạng thái"
            }
        ));
        jScrollPane2.setViewportView(tableJobs);

        jScrollPane4.setViewportView(jScrollPane2);

        jLabel12.setText("Số điện thoại");

        labelPhone.setText("    ");
        labelPhone.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addComponent(jLabel6))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(147, 147, 147)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addComponent(jButton1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnJobUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnJobAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnDeleteJob, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnJobExport, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 641, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addGap(55, 55, 55)
                                .addComponent(labelPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(labelAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(labelEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel7)
                                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(33, 33, 33)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(labelEmployeeNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(labelFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtJobDescription)
                                        .addComponent(txtJobStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(txtJobName, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addGap(27, 27, 27)
                                .addComponent(jLabel8))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(labelEmployeeNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(labelFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addComponent(labelEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(labelAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addComponent(btnJobAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnJobUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel16))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnDeleteJob, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel17))
                        .addGap(18, 18, 18)
                        .addComponent(btnJobExport, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(txtJobName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtJobDescription, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtJobStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel18))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 192, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
        );

        jLayeredPane1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 70, 660, -1));

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/background/background_admin(2).png"))); // NOI18N
        jLabel13.setText("jLabel13");
        jLabel13.setPreferredSize(new java.awt.Dimension(1385, 856));
        jLayeredPane1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(-10, 0, 1375, 1000));

        jScrollPane5.setViewportView(jLayeredPane1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 1375, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 856, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddEditorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddEditorActionPerformed
        // TODO add your handling code here:
        if (txtFullName.getText().trim().isEmpty()
            || txtEmail.getText().trim().isEmpty()
            || txtAddress.getText().trim().isEmpty()
            || txtPhone.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Không được để trống thông tin");
            return;
        }
        UserController editorController = new UserController();
        String addEditor = editorController.addUser(
            this.txtFullName.getText(),    
            this.txtEmail.getText(),
            this.txtAddress.getText(),
            this.txtPhone.getText()
        );
        this.loadTableEditors();
    }//GEN-LAST:event_btnAddEditorActionPerformed

    private void txtJobDescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJobDescriptionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJobDescriptionActionPerformed

    private void txtJobNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJobNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJobNameActionPerformed

    private void btnJobExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJobExportActionPerformed
        // TODO add your handling code here:
        this.exportToExcel();
    }//GEN-LAST:event_btnJobExportActionPerformed

    private void btnJobUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJobUpdateActionPerformed
        // send status to database
        if (jobSelectedId == 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn công việc bạn muốn cập nhật");
            return;
        }
        if (txtJobName.getText().trim().isEmpty()
            || txtJobDescription.getText().trim().isEmpty()
            || txtJobStatus.getSelectedItem().toString().trim().isEmpty()
        ) {
            JOptionPane.showMessageDialog(this, "Không được để trống thông tin");
            return;
        }
        JobController jobController = new JobController();
        jobController.updateJob(
            jobSelectedId, 
            txtJobName.getText(),
            txtJobDescription.getText(),
            txtJobStatus.getSelectedItem().toString()
        );
        this.loadTableJobs();
        this.createBarChart();
    }//GEN-LAST:event_btnJobUpdateActionPerformed

    private void btnEditEditorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditEditorActionPerformed
        // Gui du lieu len controllers de cap nhat vao DB
        if (txtFullName.getText().trim().isEmpty()
            || txtEmail.getText().trim().isEmpty()
            || txtAddress.getText().trim().isEmpty()
            || txtPhone.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Không được để trống thông tin");
            return;
        }
        UserController userController = new UserController();
        String edit = userController.editUser(
            Integer.parseInt(labelEmployeeNumber.getText()),
            this.txtFullName.getText(),    
            this.txtEmail.getText(),
            this.txtAddress.getText(),
            this.txtPhone.getText()
        );
        this.loadTableEditors();
    }//GEN-LAST:event_btnEditEditorActionPerformed

    private void btnAddEditorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAddEditorMouseClicked

    }//GEN-LAST:event_btnAddEditorMouseClicked

    private void btnJobAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJobAddActionPerformed
        if (labelEmployeeNumber.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn nhân viên trước");
            return;
        }
        if (txtJobName.getText().trim().isEmpty()
            || txtJobDescription.getText().trim().isEmpty()
            || txtJobStatus.getSelectedItem().toString().trim().isEmpty()
        ) {
            JOptionPane.showMessageDialog(this, "Không được để trống thông tin");
            return;
        }
        JobController jobController = new JobController();
        String add = jobController.addJob(
            labelEmployeeNumber.getText(),
            txtJobName.getText(),
            txtJobDescription.getText(), 
            txtJobStatus.getSelectedItem().toString()    
        );
        loadTableJobs();
    }//GEN-LAST:event_btnJobAddActionPerformed

    private void txtFullNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFullNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFullNameActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        UserController editorController = new UserController();
        int selectedRow = tblEditors.getSelectedRow();
        if (selectedRow != -1) {
            int id = Integer.parseInt(tblEditors.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn nhân viên này nghỉ việc không?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
                );
            if (confirm == JOptionPane.YES_OPTION) {
                editorController.delete(id);
            }
            loadTableJobs();
        }
        txtFullName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        labelEmployeeNumber.setText("");
        labelFullName.setText("");
        labelPhone.setText("");
        labelEmail.setText("");
        labelAddress.setText("");
        this.loadTableEditors();
        this.loadTableJobs();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnDeleteJobActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteJobActionPerformed
        // TODO add your handling code here:
        JobController jobController = new JobController();
        int selectedRow = tableJobs.getSelectedRow();
        if (selectedRow != -1) {
            int jobId = Integer.parseInt(tableJobs.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa job này?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                jobController.deleteJob(jobId);
            }
            loadTableJobs();
        }
    }//GEN-LAST:event_btnDeleteJobActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        int EditorId = -1;
        EditorId = Integer.parseInt(labelEmployeeNumber.getText());
        if (EditorId == -1) {
            JOptionPane.showMessageDialog(this, "Chọn nhân viên trước");
            return;
        }
        String newPass = JOptionPane.showInputDialog(
            this,
            "Nhập mật khẩu mới cho nhân viên"
        );
        if (newPass == null || newPass.isEmpty()) return;
        new UserDAO().updatePassword(EditorId, newPass);
        JOptionPane.showMessageDialog(this, "Reset mật khẩu thành công");
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnSalaryStatisticActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalaryStatisticActionPerformed
        // TODO add your handling code here:
        new SalaryView().setVisible(true);
    }//GEN-LAST:event_btnSalaryStatisticActionPerformed

    private void txtLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtLogoutActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn đăng xuất?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        new LoginView().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_txtLogoutActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        new CustomerView().setVisible(true);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void txtJobStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJobStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJobStatusActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Admin().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel barChart;
    private javax.swing.JButton btnAddEditor;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteJob;
    private javax.swing.JButton btnEditEditor;
    private javax.swing.JButton btnJobAdd;
    private javax.swing.JButton btnJobExport;
    private javax.swing.JButton btnJobUpdate;
    private javax.swing.JButton btnSalaryStatistic;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLayeredPane jLayeredPane1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel labelAddress;
    private javax.swing.JLabel labelEmail;
    private javax.swing.JLabel labelEmployeeNumber;
    private javax.swing.JLabel labelFullName;
    private javax.swing.JLabel labelPhone;
    private javax.swing.JTable tableJobs;
    private javax.swing.JTable tblEditors;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtJobDescription;
    private javax.swing.JTextField txtJobName;
    private javax.swing.JComboBox<String> txtJobStatus;
    private javax.swing.JButton txtLogout;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables
}

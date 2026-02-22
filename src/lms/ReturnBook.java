package lms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ReturnBook extends JFrame implements ActionListener {
    private JTable table;
    private DefaultTableModel model;
    private JButton deleteBtn, backBtn;

    public ReturnBook() {
        setTitle("Return Book");
        setSize(800, 600);
        setLocation(350, 50);
        setLayout(new BorderLayout());

        // Heading
        JLabel lbl = new JLabel("Return Book", JLabel.CENTER);
        lbl.setFont(new Font("Serif", Font.BOLD, 24));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lbl, BorderLayout.NORTH);

        // Table setup
        String[] cols = {"Book Name", "Roll Number", "Student Name", "Issue Date", "Return Date"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons panel
        JPanel btnPanel = new JPanel();
        deleteBtn = new JButton("Return Book");
        backBtn   = new JButton("Back");
        deleteBtn.addActionListener(this);
        backBtn.addActionListener(this);
        btnPanel.add(deleteBtn);
        btnPanel.add(backBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Load data
        fetchIssuedBooks();

        setVisible(true);
    }

    private void fetchIssuedBooks() {
        try {
            Conn con = new Conn();
            String sql = "SELECT book_name, roll_number, student_name, issue_date, return_date FROM issued_books";
            ResultSet rs = con.s.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("book_name"),
                    rs.getString("roll_number"),
                    rs.getString("student_name"),
                    rs.getDate("issue_date"),
                    rs.getDate("return_date")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading issued books.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deleteBtn) {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a row to return.");
                return;
            }

            // Gather values from selected row
            String bookName    = model.getValueAt(row, 0).toString();
            String rollNumber  = model.getValueAt(row, 1).toString();
            String studentName = model.getValueAt(row, 2).toString();
            java.sql.Date issueDate  = (java.sql.Date) model.getValueAt(row, 3);
            java.sql.Date returnDate = (java.sql.Date) model.getValueAt(row, 4);

            // Confirm deletion
            int confirm = JOptionPane.showConfirmDialog(this,
                "Mark this book as returned?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            // Delete from DB
            try {
                Conn con = new Conn();
                String sql = "DELETE FROM issued_books "
                           + "WHERE book_name = ? AND roll_number = ? "
                           + "AND student_name = ? AND issue_date = ? AND return_date ";
                // Handle null return_date
                if (returnDate == null) {
                    sql += "IS NULL";
                } else {
                    sql += "= ?";
                }

                PreparedStatement pst = con.c.prepareStatement(sql);
                pst.setString(1, bookName);
                pst.setString(2, rollNumber);
                pst.setString(3, studentName);
                pst.setDate(4, issueDate);

                if (returnDate != null) {
                    pst.setDate(5, returnDate);
                }

                int affected = pst.executeUpdate();
                if (affected > 0) {
                    model.removeRow(row);
                    JOptionPane.showMessageDialog(this, "Book returned successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Return failed. Record not found.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }

        } else if (e.getSource() == backBtn) {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new ReturnBook();
    }
}

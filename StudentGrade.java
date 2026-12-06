import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.io.*;

public class StudentGrade extends JFrame {

    private JTextField roll, name, m1, m2, m3, m4, m5, search;
    private JTable table;
    private DefaultTableModel model;
    private final ArrayList<String> studentRolls = new ArrayList<>();

    public StudentGrade() {
        setTitle("Student Grade Tracking System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        roll = new JTextField();
        name = new JTextField();
        m1 = new JTextField();
        m2 = new JTextField();
        m3 = new JTextField();
        m4 = new JTextField();
        m5 = new JTextField();

        form.add(new JLabel("Roll Number:"));
        form.add(roll);
        form.add(new JLabel("Student Name:"));
        form.add(name);
        form.add(new JLabel("Subject 1:"));
        form.add(m1);
        form.add(new JLabel("Subject 2:"));
        form.add(m2);
        form.add(new JLabel("Subject 3:"));
        form.add(m3);
        form.add(new JLabel("Subject 4:"));
        form.add(m4);
        form.add(new JLabel("Subject 5:"));
        form.add(m5);

        JButton add = new JButton("Add Student");
        JButton view = new JButton("View All");
        JButton delete = new JButton("Delete Student");
        JButton clear = new JButton("Clear");

        form.add(add);
        form.add(view);
        form.add(delete);
        form.add(clear);

        model = new DefaultTableModel(
            new String[]{"Roll No", "Name", "Total", "Average",
                         "Highest", "Lowest", "Grade"}, 0
        );
        table = new JTable(model);

        search = new JTextField(12);
        JButton find = new JButton("Search");
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search Roll No:"));
        searchPanel.add(search);
        searchPanel.add(find);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(searchPanel, BorderLayout.SOUTH);

        add.addActionListener(e -> addStudent());
        view.addActionListener(e -> viewStudents());
        delete.addActionListener(e -> deleteStudent());
        clear.addActionListener(e -> clearFields());
        find.addActionListener(e -> searchStudent());

        loadStudents();
    }

    private void saveStudents() {
        try (PrintWriter out = new PrintWriter(new FileWriter("student.txt"))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    if (j > 0) {
                        out.print("|");
                    }
                    out.print(model.getValueAt(i, j));
                }
                out.println();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to save student records!");
        }
    }

    private void loadStudents() {
        File file = new File("student.txt");
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                if (data.length == 7 && !studentRolls.contains(data[0])) {
                    model.addRow(data);
                    studentRolls.add(data[0]);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to load student records!");
        }
    }

    private void addStudent() {
        try {
            String r = roll.getText().trim();
            String n = name.getText().trim();

            if (r.isEmpty() || n.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Roll Number and Name");
                return;
            }

            if (studentRolls.contains(r)) {
                JOptionPane.showMessageDialog(this, "Roll Number already exists!");
                return;
            }

            int[] marks = {
                Integer.parseInt(m1.getText().trim()),
                Integer.parseInt(m2.getText().trim()),
                Integer.parseInt(m3.getText().trim()),
                Integer.parseInt(m4.getText().trim()),
                Integer.parseInt(m5.getText().trim())
            };

            int total = 0;
            int high = marks[0];
            int low = marks[0];

            for (int mark : marks) {
                if (mark < 0 || mark > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be 0 to 100");
                    return;
                }
                total += mark;
                high = Math.max(high, mark);
                low = Math.min(low, mark);
            }

            double average = total / 5.0;
            String grade;

            if (low < 50) {
                grade = "Fail";
            } else if (average >= 90) {
                grade = "A+";
            } else if (average >= 80) {
                grade = "A";
            } else if (average >= 70) {
                grade = "B";
            } else if (average >= 60) {
                grade = "C";
            } else {
                grade = "D";
            }

            model.addRow(new Object[]{r, n, total, average, high, low, grade});
            studentRolls.add(r);
            saveStudents();

            JOptionPane.showMessageDialog(this, "Student Added Successfully!");
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter valid marks in all five subjects!");
        }
    }

    private void viewStudents() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No student records found!");
        } else {
            table.clearSelection();
            JOptionPane.showMessageDialog(this, "Total Students: " + model.getRowCount());
        }
    }

    private void searchStudent() {
        String key = search.getText().trim();

        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Roll Number to search!");
            return;
        }

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(key)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Student Not Found!");
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();

        if (row >= 0) {
            int modelRow = table.convertRowIndexToModel(row);
            String r = model.getValueAt(modelRow, 0).toString();
            model.removeRow(modelRow);
            studentRolls.remove(r);
            saveStudents();
            JOptionPane.showMessageDialog(this, "Student Deleted Successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Select a student from the table!");
        }
    }

    private void clearFields() {
        roll.setText("");
        name.setText("");
        m1.setText("");
        m2.setText("");
        m3.setText("");
        m4.setText("");
        m5.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGrade().setVisible(true));
    }
}


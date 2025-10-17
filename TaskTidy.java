import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TaskTidy extends JFrame {
    private JTextField taskInput;
    private DefaultListModel<Task> taskListModel;
    private JList<Task> taskList;
    private JLabel statsLabel;
    private JComboBox<String> priorityCombo;
    private JComboBox<String> filterCombo;
    private static final String TASKS_FILE = "tasks.txt";
    
    public TaskTidy() {
        setTitle("TaskTidy – To-Do List");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        createMenuBar();
        loadTasksFromFile();
        updateStats();
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(245, 245, 250));
        
        // Top panel for input
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 245, 250));
        
        JLabel inputLabel = new JLabel("New Task:");
        inputLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        
        // Task input with priority
        JPanel inputPanel = new JPanel(new BorderLayout(5, 0));
        inputPanel.setBackground(new Color(245, 245, 250));
        
        taskInput = new JTextField();
        taskInput.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taskInput.addActionListener(e -> addTask());
        
        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        priorityCombo.setSelectedIndex(1);
        priorityCombo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(priorityCombo, BorderLayout.EAST);
        
        topPanel.add(inputLabel, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);
        
        // Button panel with more options
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 5, 0));
        buttonPanel.setBackground(new Color(245, 245, 250));
        
        JButton addButton = new JButton("+ Add");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        addButton.setFocusPainted(false);
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> addTask());
        
        JButton deleteButton = new JButton("Delete");
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        deleteButton.setFocusPainted(false);
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteTask());
        
        JButton toggleButton = new JButton("Toggle");
        toggleButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        toggleButton.setFocusPainted(false);
        toggleButton.setBackground(new Color(33, 150, 243));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.addActionListener(e -> toggleTaskCompletion());
        
        JButton clearButton = new JButton("Clear Done");
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        clearButton.setFocusPainted(false);
        clearButton.setBackground(new Color(156, 39, 176));
        clearButton.setForeground(Color.WHITE);
        clearButton.addActionListener(e -> clearCompletedTasks());
        
        buttonPanel.add(addButton);
        buttonPanel.add(toggleButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filterPanel.setBackground(new Color(245, 245, 250));
        
        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        
        filterCombo = new JComboBox<>(new String[]{"All Tasks", "Active Only", "Completed Only", "High Priority", "Medium Priority", "Low Priority"});
        filterCombo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        filterCombo.addActionListener(e -> applyFilter());
        
        filterPanel.add(filterLabel);
        filterPanel.add(filterCombo);
        
        // Task list with custom renderer
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setCellRenderer(new TaskCellRenderer());
        taskList.setFixedCellHeight(50);
        
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    toggleTaskCompletion();
                }
            }
        });
        
        taskList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE || 
                    e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    deleteTask();
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    toggleTaskCompletion();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
            "Task List",
            0,
            0,
            new Font("SansSerif", Font.BOLD, 12)
        ));
        
        // Center panel with filter
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(new Color(245, 245, 250));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with statistics
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        
        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statsLabel.setForeground(new Color(60, 60, 60));
        
        JLabel tipLabel = new JLabel("Tip: Double-click or press Space to toggle completion", SwingConstants.CENTER);
        tipLabel.setFont(new Font("SansSerif", Font.ITALIC, 10));
        tipLabel.setForeground(Color.GRAY);
        
        bottomPanel.add(statsLabel, BorderLayout.NORTH);
        bottomPanel.add(tipLabel, BorderLayout.SOUTH);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        
        JMenuItem saveItem = new JMenuItem("Save Tasks");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, 
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        saveItem.addActionListener(e -> saveTasksToFile());
        
        JMenuItem loadItem = new JMenuItem("Load Tasks");
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, 
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        loadItem.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this,
                "Loading will replace current tasks. Continue?",
                "Confirm Load",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (result == JOptionPane.YES_OPTION) {
                loadTasksFromFile();
            }
        });
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        exitItem.addActionListener(e -> exitApplication());
        
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);
        
        JMenuItem toggleItem = new JMenuItem("Toggle Completion");
        toggleItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0));
        toggleItem.addActionListener(e -> toggleTaskCompletion());
        
        JMenuItem clearCompletedItem = new JMenuItem("Clear Completed Tasks");
        clearCompletedItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, 
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        clearCompletedItem.addActionListener(e -> clearCompletedTasks());
        
        JMenuItem sortItem = new JMenuItem("Sort by Priority");
        sortItem.addActionListener(e -> sortByPriority());
        
        editMenu.add(toggleItem);
        editMenu.add(clearCompletedItem);
        editMenu.addSeparator();
        editMenu.add(sortItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void addTask() {
        String taskText = taskInput.getText().trim();
        
        if (taskText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a task!",
                "Empty Task",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int priorityIndex = priorityCombo.getSelectedIndex();
        Task task = new Task(taskText, priorityIndex);
        taskListModel.addElement(task);
        taskInput.setText("");
        taskInput.requestFocus();
        
        updateStats();
        saveTasksToFile();
        applyFilter();
    }
    
    private void deleteTask() {
        int selectedIndex = taskList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a task to delete!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Task selectedTask = taskListModel.getElementAt(selectedIndex);
        
        int result = JOptionPane.showConfirmDialog(this,
            "Delete task: \"" + selectedTask.getText() + "\"?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            taskListModel.remove(selectedIndex);
            
            if (taskListModel.getSize() > 0) {
                if (selectedIndex < taskListModel.getSize()) {
                    taskList.setSelectedIndex(selectedIndex);
                } else {
                    taskList.setSelectedIndex(taskListModel.getSize() - 1);
                }
            }
            
            updateStats();
            saveTasksToFile();
            applyFilter();
        }
    }
    
    private void toggleTaskCompletion() {
        int selectedIndex = taskList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a task to toggle!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Task task = taskListModel.getElementAt(selectedIndex);
        task.toggleCompleted();
        taskList.repaint();
        
        updateStats();
        saveTasksToFile();
    }
    
    private void clearCompletedTasks() {
        ArrayList<Task> completedTasks = new ArrayList<>();
        
        for (int i = 0; i < taskListModel.getSize(); i++) {
            Task task = taskListModel.getElementAt(i);
            if (task.isCompleted()) {
                completedTasks.add(task);
            }
        }
        
        if (completedTasks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No completed tasks to clear!",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
            "Clear " + completedTasks.size() + " completed task(s)?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            for (Task task : completedTasks) {
                taskListModel.removeElement(task);
            }
            
            updateStats();
            saveTasksToFile();
            applyFilter();
        }
    }
    
    private void sortByPriority() {
        ArrayList<Task> tasks = new ArrayList<>();
        for (int i = 0; i < taskListModel.getSize(); i++) {
            tasks.add(taskListModel.getElementAt(i));
        }
        
        tasks.sort((t1, t2) -> Integer.compare(t1.getPriority(), t2.getPriority()));
        
        taskListModel.clear();
        for (Task task : tasks) {
            taskListModel.addElement(task);
        }
        
        saveTasksToFile();
    }
    
    private void applyFilter() {
        // This is a simple implementation - in a more complex app, 
        // you'd maintain a separate filtered model
        taskList.repaint();
    }
    
    private void updateStats() {
        int total = taskListModel.getSize();
        int completed = 0;
        int highPriority = 0;
        
        for (int i = 0; i < total; i++) {
            Task task = taskListModel.getElementAt(i);
            if (task.isCompleted()) completed++;
            if (task.getPriority() == 0) highPriority++;
        }
        
        int active = total - completed;
        double percentage = total > 0 ? (completed * 100.0 / total) : 0;
        
        statsLabel.setText(String.format(
            "Total: %d | Completed: %d (%.0f%%) | Active: %d | High Priority: %d",
            total, completed, percentage, active, highPriority
        ));
    }
    
    private void saveTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TASKS_FILE))) {
            for (int i = 0; i < taskListModel.getSize(); i++) {
                Task task = taskListModel.getElementAt(i);
                writer.write(task.toFileString());
                writer.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving tasks: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadTasksFromFile() {
        File file = new File(TASKS_FILE);
        
        if (!file.exists()) {
            return;
        }
        
        ArrayList<Task> tasks = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Task task = Task.fromFileString(line);
                    if (task != null) {
                        tasks.add(task);
                    }
                }
            }
            
            taskListModel.clear();
            for (Task task : tasks) {
                taskListModel.addElement(task);
            }
            
            updateStats();
            
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error loading tasks: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void exitApplication() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit?",
            "Confirm Exit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            saveTasksToFile();
            System.exit(0);
        }
    }
    
    // Task class to hold task data
    private static class Task {
        private String text;
        private boolean completed;
        private int priority; // 0=High, 1=Medium, 2=Low
        private String createdDate;
        
        public Task(String text, int priority) {
            this.text = text;
            this.completed = false;
            this.priority = priority;
            this.createdDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        
        public Task(String text, boolean completed, int priority, String createdDate) {
            this.text = text;
            this.completed = completed;
            this.priority = priority;
            this.createdDate = createdDate;
        }
        
        public String getText() { return text; }
        public boolean isCompleted() { return completed; }
        public int getPriority() { return priority; }
        public String getCreatedDate() { return createdDate; }
        
        public void toggleCompleted() {
            this.completed = !this.completed;
        }
        
        public String getPriorityIcon() {
            return priority == 0 ? "[H]" : priority == 1 ? "[M]" : "[L]";
        }
        
        public String toFileString() {
            return String.format("%s|%b|%d|%s", text, completed, priority, createdDate);
        }
        
        public static Task fromFileString(String line) {
            try {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    return new Task(parts[0], Boolean.parseBoolean(parts[1]), 
                                  Integer.parseInt(parts[2]), parts[3]);
                } else if (parts.length == 1) {
                    // Old format compatibility
                    return new Task(parts[0], 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }
    }
    
    // Custom cell renderer for tasks
    private static class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {
        private JLabel iconLabel;
        private JLabel textLabel;
        private JLabel dateLabel;
        
        public TaskCellRenderer() {
            setLayout(new BorderLayout(8, 2));
            setBorder(new EmptyBorder(5, 10, 5, 10));
            
            iconLabel = new JLabel();
            iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
            
            textLabel = new JLabel();
            textLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
            
            dateLabel = new JLabel();
            dateLabel.setFont(new Font("SansSerif", Font.ITALIC, 10));
            dateLabel.setForeground(Color.GRAY);
            
            JPanel centerPanel = new JPanel(new BorderLayout(5, 2));
            centerPanel.setOpaque(false);
            centerPanel.add(textLabel, BorderLayout.CENTER);
            centerPanel.add(dateLabel, BorderLayout.SOUTH);
            
            add(iconLabel, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
        }
        
        @Override
        public Component getListCellRendererComponent(JList<? extends Task> list, Task task,
                                                     int index, boolean isSelected, boolean cellHasFocus) {
            if (task == null) return this;
            
            String status = task.isCompleted() ? "[X]" : "[ ]";
            iconLabel.setText(status + " " + task.getPriorityIcon());
            
            textLabel.setText(task.getText());
            dateLabel.setText("Created: " + task.getCreatedDate());
            
            if (task.isCompleted()) {
                textLabel.setText("<html><strike>" + task.getText() + "</strike></html>");
                textLabel.setForeground(Color.GRAY);
            } else {
                textLabel.setForeground(Color.BLACK);
            }
            
            if (isSelected) {
                setBackground(new Color(200, 220, 255));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 248, 250));
            }
            
            return this;
        }
    }
    
    public static void main(String[] args) {
        try {
            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (ClassNotFoundException e) {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            TaskTidy app = new TaskTidy();
            app.setVisible(true);
        });
    }
}
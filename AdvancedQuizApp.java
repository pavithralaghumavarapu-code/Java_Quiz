import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/* ============================================================
                       THEME + LEVEL CONFIG
============================================================ */

class Theme {
    // true = dark, false = light
    static boolean dark = true;

    static void toggle() {
        dark = !dark;
    }
}

enum Level {
    EASY, MEDIUM, HARD
}

/* ============================================================
                          MAIN CLASS
============================================================ */

public class AdvancedQuizApp {

    public static void main(String[] args) {
        try {
            // cross-platform L&F (avoids Windows auto-theming issues)
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Force consistent button look base
        UIManager.put("Button.background", new ColorUIResource(Color.DARK_GRAY));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));

        SwingUtilities.invokeLater(LoginPage::new);
    }
}

/* ============================================================
                          LOGIN PAGE
============================================================ */

class LoginPage extends JFrame implements ActionListener {

    private JTextField nameField;
    private JTextField regField;
    private JButton startButton, themeToggle;
    private JPanel card;
    private JLabel titleLabel, nameLabel, regLabel, levelLabel, subLabel;
    private JRadioButton easyBtn, mediumBtn, hardBtn;
    private JComboBox<String> subLevelCombo;

    LoginPage() {
        setTitle("Quiz Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(600, 420));
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new GridBagLayout());
        card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 30, 30, 30));
        card.setMaximumSize(new Dimension(480, 360));

        // Header row: title + theme toggle
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        titleLabel = new JLabel("Welcome to Java Quiz");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        themeToggle = new JButton();
        themeToggle.setFocusPainted(false);
        themeToggle.setBorderPainted(false);
        themeToggle.setContentAreaFilled(false);
        themeToggle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        themeToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themeToggle.addActionListener(e -> {
            Theme.toggle();
            applyTheme();
        });

        headerRow.add(titleLabel, BorderLayout.WEST);
        headerRow.add(themeToggle, BorderLayout.EAST);

        // Name
        nameLabel = new JLabel("Enter your Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        nameLabel.setBorder(new EmptyBorder(20, 0, 5, 0));

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(320, 35));
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        // Registration No
        regLabel = new JLabel("Enter your Registration No:");
        regLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        regLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        regField = new JTextField();
        regField.setMaximumSize(new Dimension(320, 35));
        regField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        // Level selection
        levelLabel = new JLabel("Select difficulty level:");
        levelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        levelLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        easyBtn = new JRadioButton("Easy");
        mediumBtn = new JRadioButton("Medium");
        hardBtn = new JRadioButton("Hard");

        ButtonGroup levelGroup = new ButtonGroup();
        levelGroup.add(easyBtn);
        levelGroup.add(mediumBtn);
        levelGroup.add(hardBtn);

        easyBtn.setSelected(true);

        JPanel levelPanel = new JPanel();
        levelPanel.setLayout(new BoxLayout(levelPanel, BoxLayout.X_AXIS));
        levelPanel.setOpaque(false);
        levelPanel.add(easyBtn);
        levelPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        levelPanel.add(mediumBtn);
        levelPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        levelPanel.add(hardBtn);

        // Sub-level selection
        subLabel = new JLabel("Select sub-level:");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        subLevelCombo = new JComboBox<>();
        subLevelCombo.setMaximumSize(new Dimension(320, 35));
        subLevelCombo.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        ItemListener levelListener = e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                updateSubLevelOptions();
            }
        };
        easyBtn.addItemListener(levelListener);
        mediumBtn.addItemListener(levelListener);
        hardBtn.addItemListener(levelListener);

        updateSubLevelOptions(); // initial

        // Start button
        startButton = new JButton("Start Quiz");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        startButton.setFocusPainted(false);
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        startButton.addActionListener(this);

        // Add to card
        card.add(headerRow);
        card.add(nameLabel);
        card.add(nameField);
        card.add(regLabel);
        card.add(regField);
        card.add(levelLabel);
        card.add(levelPanel);
        card.add(subLabel);
        card.add(subLevelCombo);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(startButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(card, gbc);

        applyTheme();
        setVisible(true);
    }

    private void updateSubLevelOptions() {
        subLevelCombo.removeAllItems();
        if (easyBtn.isSelected()) {
            subLevelCombo.addItem("Easy – Set 1");
            subLevelCombo.addItem("Easy – Set 2");
        } else if (mediumBtn.isSelected()) {
            subLevelCombo.addItem("Medium – Set 1");
            subLevelCombo.addItem("Medium – Set 2");
        } else {
            subLevelCombo.addItem("Hard – Set 1");
            subLevelCombo.addItem("Hard – Set 2");
        }
        subLevelCombo.setSelectedIndex(0);
    }

    private void applyTheme() {
        boolean dark = Theme.dark;
        Color bg = dark ? new Color(18, 18, 18) : new Color(240, 240, 240);
        Color cardBg = dark ? new Color(30, 30, 30) : Color.WHITE;
        Color text = dark ? Color.WHITE : Color.BLACK;
        Color secondary = dark ? new Color(210, 210, 210) : new Color(60, 60, 60);

        getContentPane().setBackground(bg);
        card.setBackground(cardBg);

        titleLabel.setForeground(text);
        nameLabel.setForeground(secondary);
        regLabel.setForeground(secondary);
        levelLabel.setForeground(secondary);
        subLabel.setForeground(secondary);

        nameField.setBackground(dark ? new Color(40, 40, 40) : Color.WHITE);
        nameField.setForeground(text);
        nameField.setCaretColor(text);
        nameField.setBorder(BorderFactory.createLineBorder(
                dark ? new Color(80, 80, 80) : new Color(160, 160, 160)));

        regField.setBackground(dark ? new Color(40, 40, 40) : Color.WHITE);
        regField.setForeground(text);
        regField.setCaretColor(text);
        regField.setBorder(BorderFactory.createLineBorder(
                dark ? new Color(80, 80, 80) : new Color(160, 160, 160)));

        JRadioButton[] rbs = {easyBtn, mediumBtn, hardBtn};
        for (JRadioButton rb : rbs) {
            rb.setOpaque(false);
            rb.setForeground(secondary);
            rb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        }

        subLevelCombo.setBackground(dark ? new Color(40, 40, 40) : Color.WHITE);
        subLevelCombo.setForeground(text);

        startButton.setBackground(dark ? new Color(76, 175, 80) : new Color(46, 139, 87));
        startButton.setForeground(Color.WHITE);

        themeToggle.setText(dark ? "🌙" : "☀");
        themeToggle.setForeground(secondary);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String name = nameField.getText().trim();
        String reg = regField.getText().trim();
        if (name.isEmpty() || reg.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both Name and Registration No.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Level level;
        if (mediumBtn.isSelected()) level = Level.MEDIUM;
        else if (hardBtn.isSelected()) level = Level.HARD;
        else level = Level.EASY;

        String subLevelName = (String) subLevelCombo.getSelectedItem();
        if (subLevelName == null || subLevelName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a sub-level.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Toolkit.getDefaultToolkit().beep();
        new QuizPage(name, reg, level, subLevelName);
        dispose();
    }
}

/* ============================================================
                        QUESTION MODEL
============================================================ */

class Question {
    String text;
    String[] options;
    int correctIndex;

    Question(String text, String[] options, int correctIndex) {
        this.text = text;
        this.options = options;
        this.correctIndex = correctIndex;
    }
}

/* ============================================================
                    ANIMATED CIRCULAR TIMER
============================================================ */

class TimerCirclePanel extends JPanel {
    private double progress = 1.0;
    private final int thickness = 10;

    TimerCirclePanel() {
        setPreferredSize(new Dimension(110, 110));
        setOpaque(false);
    }

    void setProgress(double progress) {
        this.progress = Math.max(0, Math.min(1, progress));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int size = Math.min(getWidth(), getHeight()) - 10;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setStroke(new BasicStroke(thickness));
        g2.setColor(new Color(80, 80, 80));
        g2.drawOval(x, y, size, size);

        g2.setColor(new Color(3, 169, 244));
        int angle = (int) (360 * progress);
        g2.drawArc(x, y, size, size, 90, -angle);

        g2.dispose();
    }
}

/* ============================================================
                      BACKGROUND PANEL (LEVEL)
============================================================ */

class LevelBackgroundPanel extends JPanel {
    private Image bgImage;

    LevelBackgroundPanel(Level level) {
        setOpaque(false);
        String fileName;
        if (level == Level.EASY) fileName = "bg_easy.jpg";
        else if (level == Level.MEDIUM) fileName = "bg_medium.jpg";
        else fileName = "bg_hard.jpg";

        bgImage = Toolkit.getDefaultToolkit().getImage(fileName);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (bgImage != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            g2.drawImage(bgImage, 0, 0, w, h, this);

            if (Theme.dark) {
                g2.setColor(new Color(0, 0, 0, 120));
            } else {
                g2.setColor(new Color(255, 255, 255, 60));
            }
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        } else {
            Graphics2D g2 = (Graphics2D) g.create();
            Color c1, c2;
            if (Theme.dark) {
                c1 = new Color(30, 30, 30);
                c2 = new Color(10, 10, 10);
            } else {
                c1 = new Color(230, 230, 255);
                c2 = new Color(200, 200, 230);
            }
            GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}

/* ============================================================
                      QUESTION BANK (LEVEL)
============================================================ */

class QuestionBank {

    static java.util.List<Question> getQuestions(Level level)
 {
        java.util.List<Question> list = new java.util.ArrayList<>();

        if (level == Level.EASY) {
            // ~30 Easy questions (can add more to reach 50)
            list.add(new Question("Java is considered a ____ language.",
                    new String[]{"Low-level", "High-level", "Machine-level", "Assembly"}, 1));
            list.add(new Question("Which company originally developed Java?",
                    new String[]{"Microsoft", "Sun Microsystems", "Apple", "Google"}, 1));
            list.add(new Question("Which extension is used for Java source files?",
                    new String[]{".class", ".exe", ".java", ".jar"}, 2));
            list.add(new Question("Which keyword is used to define a class in Java?",
                    new String[]{"def", "class", "struct", "module"}, 1));
            list.add(new Question("Which method is the entry point of a Java program?",
                    new String[]{"start()", "run()", "main()", "init()"}, 2));
            list.add(new Question("Which symbol is used to end a statement in Java?",
                    new String[]{":", ";", ".", ","}, 1));
            list.add(new Question("Which of these is a valid Java identifier?",
                    new String[]{"1var", "my-var", "myVar", "my var"}, 2));
            list.add(new Question("Which keyword is used to create an object?",
                    new String[]{"create", "make", "new", "object"}, 2));
            list.add(new Question("Which of these is NOT a primitive type?",
                    new String[]{"int", "double", "String", "boolean"}, 2));
            list.add(new Question("Which keyword is used for inheritance?",
                    new String[]{"implements", "extends", "inherits", "instanceof"}, 1));
            list.add(new Question("Which package is imported by default in every Java program?",
                    new String[]{"java.io", "java.net", "java.lang", "java.util"}, 2));
            list.add(new Question("Which method is used to print on the console?",
                    new String[]{"System.print()", "print()", "System.out.println()", "console.log()"}, 2));
            list.add(new Question("Which operator is used for string concatenation?",
                    new String[]{"+", "&", ".", "++"}, 0));
            list.add(new Question("Which access modifier makes a member visible to all?",
                    new String[]{"private", "protected", "default", "public"}, 3));
            list.add(new Question("Which keyword is used to stop a loop?",
                    new String[]{"end", "stop", "break", "exit"}, 2));
            list.add(new Question("Arrays in Java are ____ sized.",
                    new String[]{"Dynamically", "Fixed", "Randomly", "Unlimited"}, 1));
            list.add(new Question("Which index does an array start with in Java?",
                    new String[]{"1", "0", "-1", "Depends"}, 1));
            list.add(new Question("Which keyword is used to define a constant in Java?",
                    new String[]{"const", "static", "final", "immutable"}, 2));
            list.add(new Question("Which loop checks the condition after executing the body?",
                    new String[]{"for", "while", "do-while", "foreach"}, 2));
            list.add(new Question("Which keyword is used to create a subclass object?",
                    new String[]{"this", "super", "extends", "new"}, 3));
            list.add(new Question("Which class is used to read input from the keyboard?",
                    new String[]{"Scanner", "Input", "Reader", "Console"}, 0));
            list.add(new Question("Which keyword is used to handle exceptions?",
                    new String[]{"try-catch", "if-else", "switch", "for"}, 0));
            list.add(new Question("Which type is used to store true/false?",
                    new String[]{"int", "char", "boolean", "float"}, 2));
            list.add(new Question("What is the size of byte in Java?",
                    new String[]{"4 bits", "8 bits", "16 bits", "32 bits"}, 1));
            list.add(new Question("What does JVM stand for?",
                    new String[]{"Java Very Much", "Java Virtual Machine", "Java Vendor Machine", "Java Verified Mode"}, 1));
            list.add(new Question("Which keyword is used to inherit an interface?",
                    new String[]{"extends", "implements", "inherits", "instanceof"}, 1));
            list.add(new Question("Which keyword is used to return a value from a method?",
                    new String[]{"get", "return", "send", "back"}, 1));
            list.add(new Question("Which operator is used for equality comparison?",
                    new String[]{"=", "==", "!=", "equals"}, 1));
            list.add(new Question("Which of these can store decimal values?",
                    new String[]{"int", "double", "char", "boolean"}, 1));
            list.add(new Question("Which keyword is used to exit from a method?",
                    new String[]{"quit", "stop", "return", "exit"}, 2));
        } else if (level == Level.MEDIUM) {
            // ~25 Medium questions
            list.add(new Question("Which concept allows a class to have multiple forms of a method?",
                    new String[]{"Inheritance", "Polymorphism", "Abstraction", "Encapsulation"}, 1));
            list.add(new Question("Which keyword prevents a method from being overridden?",
                    new String[]{"static", "final", "private", "sealed"}, 1));
            list.add(new Question("Which feature of OOP binds data and methods together?",
                    new String[]{"Polymorphism", "Inheritance", "Abstraction", "Encapsulation"}, 3));
            list.add(new Question("Which of these is a checked exception?",
                    new String[]{"NullPointerException", "ArrayIndexOutOfBoundsException", "IOException", "ArithmeticException"}, 2));
            list.add(new Question("Which block is always executed, whether exception occurs or not?",
                    new String[]{"catch", "try", "finally", "throw"}, 2));
            list.add(new Question("Which collection class does NOT allow duplicate elements?",
                    new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"}, 2));
            list.add(new Question("Which interface does ArrayList implement?",
                    new String[]{"Map", "Set", "List", "Queue"}, 2));
            list.add(new Question("Which keyword is used to call the parent class constructor?",
                    new String[]{"this()", "parent()", "base()", "super()"}, 3));
            list.add(new Question("Which keyword is used to refer to current class instance?",
                    new String[]{"this", "super", "self", "current"}, 0));
            list.add(new Question("Which class is the root of all classes in Java?",
                    new String[]{"Main", "Object", "System", "Root"}, 1));
            list.add(new Question("Which keyword is used to create an abstract class?",
                    new String[]{"virtual", "abstract", "interface", "implements"}, 1));
            list.add(new Question("Which method is used to start a thread?",
                    new String[]{"run()", "begin()", "start()", "init()"}, 2));
            list.add(new Question("Which of these is not a valid access modifier?",
                    new String[]{"public", "protected", "friendly", "private"}, 2));
            list.add(new Question("Which keyword is used to handle multiple exceptions in one catch?",
                    new String[]{"multi", "or", "|", "&"}, 2));
            list.add(new Question("Which collection maintains insertion order?",
                    new String[]{"HashSet", "HashMap", "ArrayList", "TreeSet"}, 2));
            list.add(new Question("Which class is used for reading text from a file?",
                    new String[]{"FileReader", "FileInputStream", "Scanner", "BufferedReader"}, 0));
            list.add(new Question("Which stream is used for handling binary data?",
                    new String[]{"Reader", "Writer", "InputStream", "PrintWriter"}, 2));
            list.add(new Question("Which keyword is used to throw an exception manually?",
                    new String[]{"throws", "throw", "error", "raise"}, 1));
            list.add(new Question("Which interface is implemented to sort objects?",
                    new String[]{"Runnable", "Serializable", "Cloneable", "Comparable"}, 3));
            list.add(new Question("Which method is used to compare two strings ignoring case?",
                    new String[]{"compareTo()", "equals()", "equalsIgnoreCase()", "match()"}, 2));
            list.add(new Question("Which class is used to create immutable strings?",
                    new String[]{"StringBuilder", "StringBuffer", "String", "StringBuilderImmutable"}, 2));
            list.add(new Question("Which modifier makes a variable same for all objects?",
                    new String[]{"final", "static", "this", "global"}, 1));
            list.add(new Question("Which class is used for dynamic arrays?",
                    new String[]{"Array", "ArrayList", "StaticArray", "VectorOnly"}, 1));
            list.add(new Question("Which Map implementation maintains sorted keys?",
                    new String[]{"HashMap", "LinkedHashMap", "TreeMap", "EnumMap"}, 2));
            list.add(new Question("Which statement is true about interfaces?",
                    new String[]{"They can have constructors",
                            "They can extend multiple interfaces",
                            "They can implement classes",
                            "They cannot be extended"}, 1));
        } else {
            // HARD ~20 questions
            list.add(new Question("Which interface must be implemented to create a thread by implementing?",
                    new String[]{"Runnable", "Threadable", "Callable", "Executor"}, 0));
            list.add(new Question("Which method is executed when a thread starts?",
                    new String[]{"execute()", "launch()", "run()", "start()"}, 2));
            list.add(new Question("What happens if you call run() instead of start() on a Thread?",
                    new String[]{"New thread is created",
                            "Code runs in the current thread",
                            "Program crashes",
                            "Nothing happens"}, 1));
            list.add(new Question("Which keyword is used to achieve synchronization in Java?",
                    new String[]{"sync", "lock", "synchronized", "atomic"}, 2));
            list.add(new Question("Which collection is best suited for key-value pairs with no duplicate keys?",
                    new String[]{"ArrayList", "HashMap", "HashSet", "Vector"}, 1));
            list.add(new Question("Which class is used to create a thread by extending?",
                    new String[]{"Runnable", "Executor", "Thread", "Task"}, 2));
            list.add(new Question("Which keyword is used to ensure a variable is visible across threads correctly?",
                    new String[]{"static", "volatile", "final", "transient"}, 1));
            list.add(new Question("Which of these is not related to garbage collection?",
                    new String[]{"finalize()", "System.gc()", "Destructor", "Reachability"}, 2));
            list.add(new Question("Which type of inner class does not have a name?",
                    new String[]{"Local", "Member", "Anonymous", "Static"}, 2));
            list.add(new Question("Which exception is thrown when a thread is sleeping and interrupted?",
                    new String[]{"InterruptedException", "IOException", "TimeoutException", "SleepException"}, 0));
            list.add(new Question("Which file is generated after Java compilation?",
                    new String[]{".exe", ".obj", ".class", ".jar"}, 2));
            list.add(new Question("Which class loader loads classes from the JRE lib?",
                    new String[]{"Bootstrap class loader", "Extension class loader",
                            "System class loader", "User class loader"}, 0));
            list.add(new Question("Which statement about String, StringBuilder, StringBuffer is true?",
                    new String[]{"All are immutable",
                            "All are mutable",
                            "String is immutable, others are mutable",
                            "String and StringBuilder are immutable"}, 2));
            list.add(new Question("Which JDBC driver type is pure Java and platform independent?",
                    new String[]{"Type 1", "Type 2", "Type 3", "Type 4"}, 3));
            list.add(new Question("Which exception is thrown when a cast is invalid at runtime?",
                    new String[]{"ClassCastException", "IllegalArgumentException",
                            "RuntimeException", "InvalidCastException"}, 0));
            list.add(new Question("Which design principle suggests 'program to an interface, not an implementation'?",
                    new String[]{"KISS", "SOLID", "DRY", "YAGNI"}, 1));
            list.add(new Question("Which SOLID principle says 'a class should have only one responsibility'?",
                    new String[]{"Single Responsibility Principle",
                            "Open/Closed Principle",
                            "Liskov Substitution Principle",
                            "Interface Segregation Principle"}, 0));
            list.add(new Question("Which keyword is used with try-with-resources?",
                    new String[]{"auto", "resource", "implements", "AutoCloseable"}, 3));
            list.add(new Question("Which collection is thread-safe but generally slower?",
                    new String[]{"ArrayList", "Vector", "HashSet", "HashMap"}, 1));
            list.add(new Question("Which of these can be used to create a singleton?",
                    new String[]{"private constructor", "public fields only",
                            "multiple constructors", "no constructors"}, 0));
        }

        return list;
    }
}

/* ============================================================
                           QUIZ PAGE
============================================================ */

class QuizPage extends JFrame implements ActionListener {

    private final String username;
    private final String regNo;
    private final Level level;
    private final String subLevelName;
    private final java.util.List<Question> questions = new java.util.ArrayList<>();
    private final int[] userAnswers;
    private int currentIndex = 0;

    private int timePerQuestion;
    private double pointsPerQuestion;

    private JLabel questionLabel;
    private JRadioButton[] optionButtons = new JRadioButton[4];
    private ButtonGroup optionGroup = new ButtonGroup();
    private JButton nextButton, prevButton, themeToggle;
    private JProgressBar progressBar;
    private JLabel timerLabel;
    private TimerCirclePanel timerCircle;

    private JPanel topBar, card, bottomBar;
    private LevelBackgroundPanel centerWrapper;
    private javax.swing.Timer timer;
    private int timeLeft;

    QuizPage(String username, String regNo, Level level, String subLevelName) {
        this.username = username;
        this.regNo = regNo;
        this.level = level;
        this.subLevelName = subLevelName;

        // Level config (time + points + number of questions)
        int desiredCount;
        if (level == Level.EASY) {
            timePerQuestion = 15;
            pointsPerQuestion = 1.0;
            desiredCount = 20;
        } else if (level == Level.MEDIUM) {
            timePerQuestion = 30;
            pointsPerQuestion = 1.5;
            desiredCount = 15;
        } else {
            timePerQuestion = 45;
            pointsPerQuestion = 2.0;
            desiredCount = 10;
        }
        timeLeft = timePerQuestion;

        setTitle("Java Quiz - " + username + " (" + level + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        setLayout(new BorderLayout());
        initQuestions(desiredCount);
        userAnswers = new int[questions.size()];
        Arrays.fill(userAnswers, -1);

        buildUI();
        applyTheme();
        startTimer();
        loadQuestion();

        setVisible(true);
    }

    private void initQuestions(int desiredCount) {
        java.util.List<Question> bank = QuestionBank.getQuestions(level);
        Collections.shuffle(bank);
        int count = Math.min(desiredCount, bank.size());
        for (int i = 0; i < count; i++) {
            questions.add(bank.get(i));
        }
    }

    private void buildUI() {
        // ---------- TOP BAR ----------
        topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("Java Programming Quiz");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel userLabel = new JLabel("User: " + username +
                "   |   Reg: " + regNo +
                "   |   Level: " + level +
                "   |   Sub-level: " + subLevelName);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JPanel leftTop = new JPanel();
        leftTop.setOpaque(false);
        leftTop.setLayout(new BoxLayout(leftTop, BoxLayout.Y_AXIS));
        leftTop.add(titleLabel);
        leftTop.add(userLabel);

        timerLabel = new JLabel(timeLeft + " s", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        timerCircle = new TimerCirclePanel();

        JPanel timerPanel = new JPanel(new BorderLayout());
        timerPanel.setOpaque(false);
        timerPanel.add(timerCircle, BorderLayout.CENTER);
        timerPanel.add(timerLabel, BorderLayout.SOUTH);

        themeToggle = new JButton();
        themeToggle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        themeToggle.setFocusPainted(false);
        themeToggle.setContentAreaFilled(false);
        themeToggle.setBorderPainted(false);
        themeToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themeToggle.addActionListener(e -> {
            Theme.toggle();
            applyTheme();
        });

        JPanel rightTop = new JPanel();
        rightTop.setOpaque(false);
        rightTop.add(timerPanel);
        rightTop.add(Box.createRigidArea(new Dimension(10, 0)));
        rightTop.add(themeToggle);

        topBar.add(leftTop, BorderLayout.WEST);
        topBar.add(rightTop, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ---------- CENTER ----------
        centerWrapper = new LevelBackgroundPanel(level);
        centerWrapper.setLayout(new GridBagLayout());

        card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 30, 25, 30));
        card.setMaximumSize(new Dimension(820, 360));

        questionLabel = new JLabel("Question");
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        questionLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        card.add(questionLabel);

        for (int i = 0; i < 4; i++) {
            final JRadioButton opt = new JRadioButton();
            optionButtons[i] = opt;

            opt.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            opt.setFocusPainted(false);
            opt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(90, 90, 90), 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));

            opt.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    opt.setBackground(Theme.dark ? new Color(55, 55, 55) : new Color(220, 220, 220));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!opt.isSelected())
                        opt.setBackground(Theme.dark ? new Color(40, 40, 40) : new Color(240, 240, 240));
                }
            });

            optionGroup.add(opt);
            card.add(opt);
            card.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);

        // ---------- BOTTOM ----------
        bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBorder(new EmptyBorder(10, 20, 15, 20));

        prevButton = new JButton("Previous");
        nextButton = new JButton("Next");

        styleNavButton(prevButton);
        styleNavButton(nextButton);

        prevButton.addActionListener(this);
        nextButton.addActionListener(this);

        progressBar = new JProgressBar(0, questions.size());
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 14));

        bottomBar.add(prevButton, BorderLayout.WEST);
        bottomBar.add(progressBar, BorderLayout.CENTER);
        bottomBar.add(nextButton, BorderLayout.EAST);

        add(bottomBar, BorderLayout.SOUTH);
    }

    private void styleNavButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
    }

    private void applyTheme() {
        boolean dark = Theme.dark;

        Color bg = dark ? new Color(18, 18, 18) : new Color(235, 235, 235);
        Color topBg = dark ? new Color(24, 24, 24) : new Color(220, 220, 220);
        Color cardBg = dark ? new Color(33, 33, 33) : new Color(255, 255, 255, 230);
        Color text = dark ? Color.WHITE : Color.BLACK;
        Color secondary = dark ? new Color(210, 210, 210) : new Color(60, 60, 60);
        Color btnBg = dark ? new Color(33, 150, 243) : new Color(25, 118, 210);
        Color btnHover = dark ? new Color(30, 136, 229) : new Color(21, 101, 192);

        getContentPane().setBackground(bg);
        topBar.setBackground(topBg);
        bottomBar.setBackground(topBg);
        centerWrapper.setBackground(bg);
        card.setBackground(cardBg);

        JPanel leftTopPanel = (JPanel) ((BorderLayout) topBar.getLayout())
                .getLayoutComponent(BorderLayout.WEST);
        if (leftTopPanel != null) {
            Component[] comps = leftTopPanel.getComponents();
            if (comps.length >= 2) {
                JLabel titleLabel = (JLabel) comps[0];
                JLabel userLabel = (JLabel) comps[1];

                titleLabel.setForeground(text);
                userLabel.setForeground(secondary);
            }
        }

        timerLabel.setForeground(new Color(3, 169, 244));
        questionLabel.setForeground(text);

        for (JRadioButton opt : optionButtons) {
            opt.setForeground(text);
            opt.setBackground(dark ? new Color(40, 40, 40) : new Color(240, 240, 240));
        }

        JButton[] navs = {prevButton, nextButton};
        for (final JButton btn : navs) {
            btn.setForeground(Color.WHITE);
            btn.setBackground(btnBg);
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(btnHover);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(btnBg);
                }
            });
        }

        progressBar.setForeground(new Color(3, 169, 244));
        progressBar.setBackground(dark ? new Color(60, 60, 60) : new Color(210, 210, 210));

        themeToggle.setText(dark ? "🌙" : "☀");
        themeToggle.setForeground(secondary);
    }

    private void loadQuestion() {
        optionGroup.clearSelection();
        Question q = questions.get(currentIndex);

        questionLabel.setText("Q" + (currentIndex + 1) + ": " + q.text);
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(q.options[i]);
        }

        int saved = userAnswers[currentIndex];
        if (saved >= 0 && saved < 4) {
            optionButtons[saved].setSelected(true);
        }

        prevButton.setEnabled(currentIndex > 0);
        nextButton.setText(currentIndex == questions.size() - 1 ? "Submit" : "Next");

        progressBar.setValue(currentIndex + 1);
        progressBar.setString("Question " + (currentIndex + 1) + " / " + questions.size());

        timeLeft = timePerQuestion;
        updateTimerUI();
    }

    private void startTimer() {
        if (timer != null) timer.stop();

        timer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            if (timeLeft == 5 || timeLeft == 3) {
                Toolkit.getDefaultToolkit().beep(); // urgency beep
            }
            updateTimerUI();
            if (timeLeft <= 0) nextAuto();
        });
        timer.start();
    }

    private void updateTimerUI() {
        timerLabel.setText(timeLeft + " s");
        double progress = timeLeft / (double) timePerQuestion;
        timerCircle.setProgress(progress);

        if (timeLeft <= 5)
            timerLabel.setForeground(new Color(244, 67, 54));
        else
            timerLabel.setForeground(new Color(3, 169, 244));
    }

    private void saveCurrentAnswer() {
        int selected = -1;
        for (int i = 0; i < 4; i++)
            if (optionButtons[i].isSelected()) selected = i;
        userAnswers[currentIndex] = selected;
    }

    private void nextAuto() {
        saveCurrentAnswer();
        if (currentIndex == questions.size() - 1) finishQuiz();
        else {
            currentIndex++;
            loadQuestion();
        }
    }

    private void nextManual() {
        Toolkit.getDefaultToolkit().beep();
        saveCurrentAnswer();

        if (currentIndex == questions.size() - 1) {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Submit your answers?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) finishQuiz();
        } else {
            currentIndex++;
            loadQuestion();
        }
    }

    private void prevManual() {
        saveCurrentAnswer();
        if (currentIndex > 0) {
            currentIndex--;
            loadQuestion();
        }
    }

    private void finishQuiz() {
        if (timer != null) timer.stop();
        new ResultPage(username, regNo, level, subLevelName,
                pointsPerQuestion, questions, userAnswers);
        dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == nextButton) nextManual();
        if (e.getSource() == prevButton) prevManual();
    }
}

/* ============================================================
                         RESULT PAGE
============================================================ */

class ResultPage extends JFrame {

    private final String username;
    private final String regNo;
    private final Level level;
    private final String subLevelName;
    private final double pointsPerQuestion;
    private final java.util.List<Question> questions;
    private final int[] userAnswers;

    private JPanel topPanel, buttonPanel;
    private JEditorPane reviewPane;
    private JButton themeToggle, closeButton,
            saveReportButton, viewLeaderboardButton, retryButton;

    private static final String LEADERBOARD_FILE = "leaderboard.txt";

    ResultPage(String username, String regNo, Level level, String subLevelName,
               double pointsPerQuestion, java.util.List<Question> questions, int[] userAnswers
) {

        this.username = username;
        this.regNo = regNo;
        this.level = level;
        this.subLevelName = subLevelName;
        this.pointsPerQuestion = pointsPerQuestion;
        this.questions = questions;
        this.userAnswers = userAnswers;

        setTitle("Quiz Result");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildUI();
        applyTheme();
        saveToLeaderboard();
        setVisible(true);
    }

    private void buildUI() {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++)
            if (userAnswers[i] == questions.get(i).correctIndex) correct++;

        int total = questions.size();
        int wrong = total - correct;
        double score = correct * pointsPerQuestion;
        double maxScore = total * pointsPerQuestion;

        // ---------- TOP ----------
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(15, 20, 10, 20));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel header = new JLabel("Quiz Completed – Have a Nice Day!");
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel nameLb = new JLabel("Name: " + username +
                "   |   Reg: " + regNo +
                "   |   Level: " + level +
                "   |   Sub-level: " + subLevelName);
        nameLb.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel scoreLb = new JLabel(String.format(
                "Score: %.1f / %.1f   |   Correct: %d   Wrong: %d",
                score, maxScore, correct, wrong));
        scoreLb.setFont(new Font("Segoe UI", Font.BOLD, 20));

        infoPanel.add(header);
        infoPanel.add(nameLb);
        infoPanel.add(scoreLb);

        themeToggle = new JButton();
        themeToggle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        themeToggle.setFocusPainted(false);
        themeToggle.setBorderPainted(false);
        themeToggle.setContentAreaFilled(false);
        themeToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themeToggle.addActionListener(e -> {
            Theme.toggle();
            applyTheme();
        });

        topPanel.add(infoPanel, BorderLayout.CENTER);
        topPanel.add(themeToggle, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ---------- REVIEW PANEL ----------
        reviewPane = new JEditorPane();
        reviewPane.setContentType("text/html");
        reviewPane.setEditable(false);

        JScrollPane scroll = new JScrollPane(reviewPane);
        scroll.setBorder(new EmptyBorder(10, 20, 10, 20));
        add(scroll, BorderLayout.CENTER);

        // ---------- BUTTONS (BOTTOM) ----------
        buttonPanel = new JPanel();
        buttonPanel.setBorder(new EmptyBorder(10, 20, 15, 20));

        closeButton = new JButton("Close");
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        closeButton.addActionListener(e -> System.exit(0));

        saveReportButton = new JButton("Save Report");
        saveReportButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveReportButton.setFocusPainted(false);
        saveReportButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveReportButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        saveReportButton.addActionListener(e -> saveReportToFile());

        viewLeaderboardButton = new JButton("View Leaderboard");
        viewLeaderboardButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        viewLeaderboardButton.setFocusPainted(false);
        viewLeaderboardButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewLeaderboardButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        viewLeaderboardButton.addActionListener(e -> showLeaderboard());

        retryButton = new JButton("Retry Quiz");
        retryButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        retryButton.setFocusPainted(false);
        retryButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        retryButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        retryButton.addActionListener(e -> {
            new LoginPage();
            dispose();
        });

        buttonPanel.add(retryButton);
        buttonPanel.add(viewLeaderboardButton);
        buttonPanel.add(saveReportButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        generateHtml();
    }

    private void generateHtml() {
        StringBuilder html = new StringBuilder();
        String textColor = Theme.dark ? "#FFFFFF" : "#000000";
        String correctColor = "#4CAF50";
        String wrongColor = "#F44336";
        String bodyBg = Theme.dark ? "#202020" : "#FFFFFF";

        html.append("<html><body style='background-color:")
            .append(bodyBg)
            .append("; color:")
            .append(textColor)
            .append("; font-family:Segoe UI; font-size:14px;'>");

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String your = userAnswers[i] == -1 ? "No Answer" : q.options[userAnswers[i]];
            String correctAns = q.options[q.correctIndex];

            html.append("<div style='margin-bottom:12px;'>");
            html.append("<b>Q").append(i + 1).append(": ").append(q.text).append("</b><br>");

            if (userAnswers[i] == q.correctIndex) {
                html.append("<span style='color:")
                    .append(correctColor)
                    .append(";'>Your Answer: ")
                    .append(your).append(" ✓</span><br>");
            } else {
                html.append("<span style='color:")
                    .append(wrongColor)
                    .append(";'>Your Answer: ")
                    .append(your).append(" ✗</span><br>");
            }

            html.append("<span style='color:")
                .append(correctColor)
                .append(";'>Correct Answer: ")
                .append(correctAns)
                .append("</span><br>");

            html.append("</div>");
        }

        html.append("</body></html>");
        reviewPane.setText(html.toString());
        reviewPane.setCaretPosition(0);
    }

    private void saveToLeaderboard() {
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i).correctIndex) correct++;
        }
        double score = correct * pointsPerQuestion;
        double maxScore = questions.size() * pointsPerQuestion;

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new Date());

        String line = username + "," + regNo + "," + level + "," + subLevelName +
                "," + score + "," + maxScore + "," + timeStamp;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LEADERBOARD_FILE, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException ex) {
            System.err.println("Error saving leaderboard: " + ex.getMessage());
        }
    }

    private void saveReportToFile() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String fileName = "quiz_report_" + username.replaceAll("\\s+", "_") +
                "_" + sdf.format(new Date()) + ".txt";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {

            int correct = 0;
            for (int i = 0; i < questions.size(); i++) {
                if (userAnswers[i] == questions.get(i).correctIndex) correct++;
            }
            double score = correct * pointsPerQuestion;
            double maxScore = questions.size() * pointsPerQuestion;

            bw.write("Quiz Report\n");
            bw.write("Name: " + username + "\n");
            bw.write("Registration No: " + regNo + "\n");
            bw.write("Level: " + level + "\n");
            bw.write("Sub-level: " + subLevelName + "\n");
            bw.write(String.format("Score: %.1f / %.1f (Correct: %d, Wrong: %d)\n\n",
                    score, maxScore, correct, questions.size() - correct));

            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                String your = userAnswers[i] == -1 ? "No Answer" : q.options[userAnswers[i]];
                String correctAns = q.options[q.correctIndex];

                bw.write("Q" + (i + 1) + ": " + q.text + "\n");
                bw.write("   Your Answer   : " + your +
                        (userAnswers[i] == q.correctIndex ? " (Correct)" : " (Wrong)") + "\n");
                bw.write("   Correct Answer: " + correctAns + "\n\n");
            }

            JOptionPane.showMessageDialog(this,
                    "Report saved as " + fileName,
                    "Report Saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error saving report: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showLeaderboard() {
        File f = new File(LEADERBOARD_FILE);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this,
                    "No leaderboard data found yet.",
                    "Leaderboard",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Name, RegNo, Level, SubLevel, Score, MaxScore, DateTime\n");
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading leaderboard: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(700, 350));

        JOptionPane.showMessageDialog(this, sp, "Leaderboard",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void applyTheme() {
        boolean dark = Theme.dark;

        Color bg = dark ? new Color(18, 18, 18) : new Color(235, 235, 235);
        Color topBg = dark ? new Color(24, 24, 24) : new Color(225, 225, 225);
        Color secondary = dark ? new Color(210, 210, 210) : new Color(60, 60, 60);
        Color dangerBtn = dark ? new Color(244, 67, 54) : new Color(211, 47, 47);
        Color neutralBtn = dark ? new Color(70, 70, 70) : new Color(200, 200, 200);
        Color primaryBtn = dark ? new Color(33, 150, 243) : new Color(25, 118, 210);

        getContentPane().setBackground(bg);
        topPanel.setBackground(topBg);
        buttonPanel.setBackground(topBg);

        JPanel infoPanel = (JPanel) ((BorderLayout) topPanel.getLayout())
                .getLayoutComponent(BorderLayout.CENTER);
        Component[] comps = infoPanel.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof JLabel lbl) {
                if (i == 0) { // header
                    lbl.setForeground(Color.WHITE);
                } else if (i == 2) { // score line
                    lbl.setForeground(new Color(3, 169, 244));
                } else {
                    lbl.setForeground(secondary);
                }
            }
        }

        themeToggle.setText(dark ? "🌙" : "☀");
        themeToggle.setForeground(secondary);

        JButton[] btns = {retryButton, viewLeaderboardButton, saveReportButton, closeButton};
        for (JButton b : btns) {
            b.setForeground(Color.WHITE);
            if (b == closeButton) b.setBackground(dangerBtn);
            else if (b == viewLeaderboardButton || b == saveReportButton) b.setBackground(neutralBtn);
            else b.setBackground(primaryBtn);
        }

        generateHtml();
    }
}

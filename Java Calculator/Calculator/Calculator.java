import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {

    private JLabel historyLabel;
    private JTextField display;
    private double oldValue = 0, newValue = 0;
    private String operator = "";
    private boolean isOperatorClicked = false;

    // Custom Rounded Button
    class RoundedButton extends JButton {
        private Color baseColor;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.baseColor = bg;
            setFocusPainted(false);
            setFont(new Font("Arial", Font.BOLD, 22));
            setForeground(fg);
            setContentAreaFilled(false); // remove default fill
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // background with rounded corners
            if (getModel().isArmed()) {
                g2.setColor(baseColor.darker()); // press effect
            } else {
                g2.setColor(baseColor);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(50, 50, 50, 80));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
            g2.dispose();
        }
    }

    public Calculator() {
        setTitle("Calculator");
        setSize(400, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(30, 30, 30));

        // History label
        historyLabel = new JLabel(" ");
        historyLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        historyLabel.setForeground(Color.LIGHT_GRAY);
        historyLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        historyLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        // Display
        display = new JTextField();
        display.setFont(new Font("Arial", Font.BOLD, 36));
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(Color.BLACK);
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 30, 30));
        topPanel.add(historyLabel, BorderLayout.NORTH);
        topPanel.add(display, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Button panel
        JPanel panel = new JPanel(new GridLayout(5, 4, 12, 12));
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] buttons = {
            "7", "8", "9", "+",
            "4", "5", "6", "-",
            "1", "2", "3", "x",
            "0", ".", "=", "/",
            "C"
        };

        for (String txt : buttons) {
            RoundedButton btn;

            if (txt.equals("C")) {
                btn = new RoundedButton(txt, new Color(220, 53, 69), Color.WHITE);
            } else if (txt.equals("=")) {
                btn = new RoundedButton(txt, new Color(0, 123, 255), Color.WHITE);
            } else if ("+-x/".contains(txt)) {
                btn = new RoundedButton(txt, new Color(255, 193, 7), Color.BLACK);
            } else {
                btn = new RoundedButton(txt, new Color(240, 240, 240), Color.BLACK);
            }

            btn.addActionListener(this);
            panel.add(btn);
        }

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.matches("[0-9]") || cmd.equals(".")) {
            if (isOperatorClicked) {
                display.setText(cmd);
                isOperatorClicked = false;
            } else {
                display.setText(display.getText() + cmd);
            }
        } else if ("+-x/".contains(cmd)) {
            oldValue = Double.parseDouble(display.getText());
            operator = cmd;
            historyLabel.setText(oldValue + " " + operator);
            isOperatorClicked = true;
        } else if (cmd.equals("=")) {
            newValue = Double.parseDouble(display.getText());
            double result = 0;

            try {
                switch (operator) {
                    case "+": result = oldValue + newValue; break;
                    case "-": result = oldValue - newValue; break;
                    case "x": result = oldValue * newValue; break;
                    case "/":
                        if (newValue == 0) {
                            display.setText("Error");
                            historyLabel.setText(" ");
                            return;
                        }
                        result = oldValue / newValue;
                        break;
                }
                historyLabel.setText(oldValue + " " + operator + " " + newValue + " =");
                display.setText((result == (int) result) ? String.valueOf((int) result) : String.valueOf(result));
            } catch (Exception ex) {
                display.setText("Error");
                historyLabel.setText(" ");
            }
        } else if (cmd.equals("C")) {
            display.setText("");
            historyLabel.setText(" ");
            oldValue = newValue = 0;
            operator = "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}

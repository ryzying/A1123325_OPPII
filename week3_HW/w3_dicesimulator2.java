
import java.awt.*;
import java.util.Random;
import javax.swing.*;

public class w3_dicesimulator2 extends JFrame {

    private JLabel diceLabel;
    private JLabel statsLabel;
    private JButton rollButton;

    private Random random = new Random();

    private int count = 0;
    private int sum = 0;

    public w3_dicesimulator2() {

        setTitle("骰子模擬器");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        statsLabel = new JLabel(
            "已擲 0 次，總和 0，平均 0.00",SwingConstants.CENTER
        );
        statsLabel.setFont(new Font("微軟正黑體", Font.PLAIN, 16));

        diceLabel = new JLabel("?", SwingConstants.CENTER);
        diceLabel.setFont(new Font("Arial", Font.BOLD, 60));
        diceLabel.setForeground(Color.BLACK);

        rollButton = new JButton("擲骰子");
        rollButton.setFont(new Font("微軟正黑體", Font.PLAIN, 18));

        rollButton.addActionListener(e -> rollDice());

        setLayout(new BorderLayout());

        add(statsLabel, BorderLayout.NORTH);
        add(diceLabel, BorderLayout.CENTER);
        add(rollButton, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void rollDice() {

        int number = random.nextInt(6) + 1;

        count++;
        sum += number;

        diceLabel.setText(String.valueOf(number));

        if (number == 6) {
            diceLabel.setForeground(Color.GREEN);
        } else if (number == 1) {
            diceLabel.setForeground(Color.RED);
        } else {
            diceLabel.setForeground(Color.BLACK);
        }

        double average = (double) sum / count;

        statsLabel.setText(
            String.format("已擲 %d 次，總和 %d，平均 %.2f",count, sum, average)
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new w3_dicesimulator2();
        });
    }
}

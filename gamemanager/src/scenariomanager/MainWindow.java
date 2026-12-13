package scenariomanager;

import javax.swing.*;
import javax.swing.JTextPane;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Paths;

public class MainWindow extends JFrame {

    private ScenarioManager scenarioManager;

    private CardLayout cardLayout;
    private JPanel cards;

    private JComboBox<String> scenarioBox;
    private JLabel statusLabel;

    private JTextArea storyArea;
    private JPanel choicesPanel;

    private Scenario currentScenario;

    public MainWindow() {

        scenarioManager = new ScenarioManager();

        setTitle("Один день из жизни студента университета СПБГУТ)))");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        createMenuPanel();
        createGamePanel();

        setContentPane(cards);

        loadScenarioList();

        setVisible(true);
    }

    private void createMenuPanel() {

        JPanel menuPanel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Управление интерактивными сценариями",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(
                new BoxLayout(centerPanel, BoxLayout.Y_AXIS)
        );

        JLabel chooseLabel = new JLabel("Выберите сценарий:");

        chooseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        scenarioBox = new JComboBox<>();
        scenarioBox.setMaximumSize(new Dimension(400, 35));

        scenarioBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("Начать игру");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refreshButton = new JButton("Обновить список сценариев");
        refreshButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton exitButton = new JButton("Выход");
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel(" ");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton.addActionListener(e -> startScenario());

        refreshButton.addActionListener(e -> loadScenarioList());

        exitButton.addActionListener(e -> System.exit(0));

        centerPanel.add(Box.createVerticalStrut(80));
        centerPanel.add(chooseLabel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(scenarioBox);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(startButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(refreshButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(exitButton);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(statusLabel);

        menuPanel.add(title, BorderLayout.NORTH);
        menuPanel.add(centerPanel, BorderLayout.CENTER);

        cards.add(menuPanel, "MENU");
    }

    private void createGamePanel() {

        JPanel gamePanel = new JPanel(new BorderLayout(10, 10));

        storyArea = new JTextArea();

        storyArea.setEditable(false);
        storyArea.setLineWrap(true);
        storyArea.setWrapStyleWord(true);

        storyArea.setFont(new Font("Arial", Font.PLAIN, 30));

        storyArea.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        storyArea.setMargin(new Insets(25, 30, 25, 30));

        storyArea.setText("");

        JScrollPane scrollPane = new JScrollPane(storyArea);
        scrollPane.setPreferredSize(new Dimension(750, 250));

        choicesPanel = new JPanel();

        choicesPanel.setLayout(
                new BoxLayout(choicesPanel, BoxLayout.Y_AXIS)
        );

        choicesPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 30, 20, 30)
        );

        JButton menuButton = new JButton("Вернуться в меню");

        menuButton.setFont(new Font("Arial", Font.PLAIN, 15));
        menuButton.setPreferredSize(new Dimension(200, 35));

        menuButton.addActionListener(e -> {
            cardLayout.show(cards, "MENU");
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(menuButton);

        gamePanel.add(scrollPane, BorderLayout.CENTER);
        gamePanel.add(choicesPanel, BorderLayout.SOUTH);
        gamePanel.add(bottomPanel, BorderLayout.NORTH);

        cards.add(gamePanel, "GAME");
    }

    private void loadScenarioList() {

        scenarioBox.removeAllItems();

        try {

            scenarioManager.loadScenarios(
                    Paths.get("scenarios")
            );

            for (Scenario scenario : scenarioManager.getScenarios()) {
                scenarioBox.addItem(scenario.getTitle());
            }

            if (scenarioManager.getScenarioCount() == 0) {

                statusLabel.setText(
                        "Доступные сценарии не найдены"
                );

            } else {

                statusLabel.setText(
                        "Найдено сценариев: "
                                + scenarioManager.getScenarioCount()
                );
            }

            if (!scenarioManager.getErrors().isEmpty()) {

                String message = String.join(
                        "\n",
                        scenarioManager.getErrors()
                );

                JOptionPane.showMessageDialog(
                        this,
                        message,
                        "Ошибки загрузки сценариев",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (IOException e) {

            statusLabel.setText("Ошибка: " + e.getMessage());

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Ошибка загрузки",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void startScenario() {

        int index = scenarioBox.getSelectedIndex();

        if (index < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Сначала выберите сценарий"
            );

            return;
        }

        currentScenario = scenarioManager.getScenario(index);

        if (currentScenario == null) {
            return;
        }

        showScene(currentScenario.getStartSceneId());

        cardLayout.show(cards, "GAME");
    }

    private void showScene(String sceneId) {

        Scene scene = currentScenario.getScene(sceneId);

        if (scene == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось найти сцену: " + sceneId,
                    "Ошибка сценария",
                    JOptionPane.ERROR_MESSAGE
            );

            cardLayout.show(cards, "MENU");
            return;
        }

        storyArea.setText(scene.getText());
        storyArea.setCaretPosition(0);

        choicesPanel.removeAll();

        if (scene.getChoices().isEmpty()) {

            JLabel endingLabel = new JLabel("Конец сценария");

            endingLabel.setFont(
                    new Font("Arial", Font.BOLD, 20)
            );

            endingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton menuButton = new JButton("Вернуться в меню");

            menuButton.setFont(new Font("Arial", Font.PLAIN, 17));
            menuButton.setPreferredSize(new Dimension(350, 50));
            menuButton.setMaximumSize(new Dimension(350, 50));
            menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);

            menuButton.addActionListener(e -> {
                cardLayout.show(cards, "MENU");
            });

            choicesPanel.add(endingLabel);
            choicesPanel.add(Box.createVerticalStrut(15));
            choicesPanel.add(menuButton);

        } else {

            for (Choice choice : scene.getChoices()) {

                JButton choiceButton = new JButton(
                        choice.getText()
                );

                choiceButton.setFont(
                        new Font("Arial", Font.PLAIN, 18)
                );

                // Размер кнопки выбора действия
                choiceButton.setPreferredSize(
                        new Dimension(650, 60)
                );

                choiceButton.setMaximumSize(
                        new Dimension(650, 60)
                );

                choiceButton.setAlignmentX(
                        Component.CENTER_ALIGNMENT
                );

                choiceButton.addActionListener(e -> {
                    showScene(choice.getNextSceneId());
                });

                choicesPanel.add(choiceButton);
                choicesPanel.add(Box.createVerticalStrut(12));
            }
        }

        choicesPanel.revalidate();
        choicesPanel.repaint();
    }
}
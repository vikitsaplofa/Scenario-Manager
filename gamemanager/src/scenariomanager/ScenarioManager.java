package scenariomanager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ScenarioManager {

    private List<Scenario> scenarios;
    private List<String> errors;

    public ScenarioManager() {
        scenarios = new ArrayList<>();
        errors = new ArrayList<>();
    }

    public void loadScenarios(Path directory) throws IOException {

        scenarios.clear();
        errors.clear();

        if (!Files.isDirectory(directory)) {
            throw new IOException(
                    "Папка scenarios не найдена: " + directory.toAbsolutePath()
            );
        }

        List<Path> folders;

        try (java.util.stream.Stream<Path> stream = Files.list(directory)) {
            folders = stream
                    .filter(Files::isDirectory)
                    .sorted()
                    .collect(Collectors.toList());
        }

        for (Path folder : folders) {
            try {
                Scenario scenario = loadScenario(folder);
                scenarios.add(scenario);

            } catch (Exception e) {
                errors.add(
                        folder.getFileName() + ": " + e.getMessage()
                );
            }
        }
    }

    private Scenario loadScenario(Path folder) throws IOException {

        Path infoFile = folder.resolve("info.txt");
        Path storyFile = folder.resolve("story.txt");
        Path branchesFile = folder.resolve("branches.txt");

        if (!Files.isRegularFile(infoFile)
                || !Files.isRegularFile(storyFile)
                || !Files.isRegularFile(branchesFile)) {

            throw new IOException("Отсутствует один из обязательных файлов");
        }

        List<String> info = Files.readAllLines(
                infoFile,
                StandardCharsets.UTF_8
        );

        if (info.size() < 2) {
            throw new IOException(
                    "В info.txt должны быть название и ID начальной сцены"
            );
        }

        String title = info.get(0).trim();
        String startSceneId = info.get(1).trim();

        if (title.isEmpty() || startSceneId.isEmpty()) {
            throw new IOException("Пустое название или ID начальной сцены");
        }

        Scenario scenario = new Scenario(title, startSceneId);

        loadScenes(storyFile, scenario);
        loadChoices(branchesFile, scenario);

        if (scenario.getScene(startSceneId) == null) {
            throw new IOException(
                    "Начальная сцена " + startSceneId + " не найдена"
            );
        }

        return scenario;
    }

    private void loadScenes(Path file, Scenario scenario)
            throws IOException {

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8
        );

        String currentId = null;
        StringBuilder text = new StringBuilder();

        for (String line : lines) {

            String trimmed = line.trim();

            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {

                if (currentId != null) {
                    addScene(scenario, currentId, text.toString());
                }

                currentId = trimmed.substring(
                        1,
                        trimmed.length() - 1
                ).trim();

                if (currentId.isEmpty()) {
                    throw new IOException("Обнаружен пустой ID сцены");
                }

                text = new StringBuilder();

            } else {

                if (currentId == null) {
                    if (!trimmed.isEmpty()) {
                        throw new IOException(
                                "Текст обнаружен до первой сцены"
                        );
                    }
                } else {
                    text.append(line).append("\n");
                }
            }
        }

        if (currentId != null) {
            addScene(scenario, currentId, text.toString());
        }

        if (scenario.getScenes().isEmpty()) {
            throw new IOException("В story.txt не найдено ни одной сцены");
        }
    }

    private void addScene(
            Scenario scenario,
            String id,
            String text
    ) throws IOException {

        if (scenario.getScene(id) != null) {
            throw new IOException("Повторяется ID сцены: " + id);
        }

        scenario.addScene(new Scene(id, text.trim()));
    }

    private void loadChoices(Path file, Scenario scenario)
            throws IOException {

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8
        );

        for (int i = 0; i < lines.size(); i++) {

            String line = lines.get(i).trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";", 4);

            if (parts.length != 4) {
                throw new IOException(
                        "Неверный формат строки " + (i + 1)
                );
            }

            String currentId = parts[0].trim();
            String number = parts[1].trim();
            String choiceText = parts[2].trim();
            String nextId = parts[3].trim();

            try {
                Integer.parseInt(number);
            } catch (NumberFormatException e) {
                throw new IOException(
                        "Неверный номер действия в строке " + (i + 1)
                );
            }

            if (currentId.isEmpty()
                    || choiceText.isEmpty()
                    || nextId.isEmpty()) {

                throw new IOException(
                        "Пустое поле в строке " + (i + 1)
                );
            }

            Scene currentScene = scenario.getScene(currentId);

            if (currentScene == null) {
                throw new IOException(
                        "Сцена " + currentId + " не найдена"
                );
            }

            if (scenario.getScene(nextId) == null) {
                throw new IOException(
                        "Следующая сцена " + nextId + " не найдена"
                );
            }

            currentScene.addChoice(
                    new Choice(choiceText, nextId)
            );
        }
    }

    public List<Scenario> getScenarios() {
        return scenarios;
    }

    public List<String> getErrors() {
        return errors;
    }

    public int getScenarioCount() {
        return scenarios.size();
    }

    public Scenario getScenario(int index) {
        if (index >= 0 && index < scenarios.size()) {
            return scenarios.get(index);
        }

        return null;
    }
}
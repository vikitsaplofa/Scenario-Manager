package scenariomanager;

import java.util.ArrayList;
import java.util.List;

public class Scene {

    private String id;
    private String text;
    private List<Choice> choices;

    public Scene(String id, String text) {
        this.id = id;
        this.text = text;
        this.choices = new ArrayList<>();
    }

    public void addChoice(Choice choice) {
        choices.add(choice);
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public List<Choice> getChoices() {
        return choices;
    }
}
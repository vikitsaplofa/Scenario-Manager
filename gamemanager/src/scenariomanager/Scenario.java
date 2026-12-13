package scenariomanager;

import java.util.HashMap;
import java.util.Map;

public class Scenario {

    private String title;
    private String startSceneId;
    private Map<String, Scene> scenes;

    public Scenario(String title, String startSceneId) {
        this.title = title;
        this.startSceneId = startSceneId;
        this.scenes = new HashMap<>();
    }

    public void addScene(Scene scene) {
        scenes.put(scene.getId(), scene);
    }

    public Scene getScene(String id) {
        return scenes.get(id);
    }

    public String getTitle() {
        return title;
    }

    public String getStartSceneId() {
        return startSceneId;
    }

    public Map<String, Scene> getScenes() {
        return scenes;
    }
}

package svgstudio.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssetAnimation {
    private final String id;
    private String name;
    private final List<Snapshot> snapshots = new ArrayList<>();
    private final List<Transition> transitions = new ArrayList<>();

    public AssetAnimation(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public List<Snapshot> getSnapshots() { return Collections.unmodifiableList(snapshots); }
    public List<Transition> getTransitions() { return Collections.unmodifiableList(transitions); }

    public void addSnapshot(Snapshot snapshot) { snapshots.add(snapshot); }
    public void addTransition(Transition transition) { transitions.add(transition); }

    public void play() {
        // planning-level: playback handled by Playback/Preview engine
    }
}

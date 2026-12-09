package svgstudio.animation;

public class Transition {
    private final String id;
    private final Snapshot from;
    private final Snapshot to;
    private final double durationMs;
    private final String easing;
    private final String trigger;

    public Transition(String id, Snapshot from, Snapshot to, double durationMs, String easing, String trigger) {
        this.id = id; this.from = from; this.to = to; this.durationMs = durationMs; this.easing = easing; this.trigger = trigger;
    }
    public String getId() { return id; }
    public Snapshot getFrom() { return from; }
    public Snapshot getTo() { return to; }
    public double getDuration() { return durationMs; }
    public String getEasing() { return easing; }
    public String getTrigger() { return trigger; }
}

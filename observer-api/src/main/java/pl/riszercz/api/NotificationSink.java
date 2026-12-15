package pl.riszercz.api;
public interface NotificationSink {
    void notify(Observation observation, ChangeSet changes);
}

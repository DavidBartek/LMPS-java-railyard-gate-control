public class EventRecord {

    public String yardId;
    public String trainId;
    public String eventType;
    public Long timestamp;

    public EventRecord(String yardId, String trainId, String eventType, Long timestamp) {
        this.yardId = yardId;
        this.trainId = trainId;
        this.eventType = eventType;
        this.timestamp = timestamp;
    }
}

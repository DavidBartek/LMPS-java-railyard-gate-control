import java.util.HashMap;
import java.util.Map;

public class RailYardService {
    
    // declares railyardTrainStates: key = "yardId:trainId"
    private final Map<String, EventRecord> railyardTrainStates;

    // secondary index, to check for unmatched train entries in other yards
    private final Map<String, String> trainLocationIndex;

    // class constructor; initializes in-memory railyardTrainStates
    public RailYardService () {
        this.railyardTrainStates = new HashMap<>();
        this.trainLocationIndex = new HashMap<>();
    }

    // returns copy of entire railyardTrainStates map
    public Map<String, EventRecord> getAllRailyardTrainStates() {
        return new HashMap<>(railyardTrainStates);
    }

    public enum ProcessResult {
        SUCCESS_ENTER,
        SUCCESS_EXIT,
        UNMATCHED_ENTRY_UPDATED,
        DUPLICATE_IGNORED,
        OUT_OF_ORDER_IGNORED,
        UNMATCHED_EXIT_IGNORED,
        ERROR_NULL_EVENT,
        ERROR_INVALID_YARDID,
        ERROR_INVALID_TRAINID,
        ERROR_INVALID_EVENTTYPE,
        ERROR_INVALID_TIMESTAMP
    }

    public ProcessResult processEvent(EventRecord event) {
        // initial validation checks
        if (event == null) return ProcessResult.ERROR_NULL_EVENT;
        if (event.yardId == null || event.yardId.trim().isEmpty()) return ProcessResult.ERROR_INVALID_YARDID;
        if (event.trainId == null || event.trainId.trim().isEmpty()) return ProcessResult.ERROR_INVALID_TRAINID;
        if (event.eventType == null || event.eventType.trim().isEmpty()) return ProcessResult.ERROR_INVALID_EVENTTYPE;
        if (event.timestamp == null || event.timestamp <= 0) return ProcessResult.ERROR_INVALID_TIMESTAMP;

        String key = event.yardId.trim() + ":" + event.trainId.trim();
        String trainId = event.trainId.trim();
        // check if yard:train key already exists
        EventRecord existingRecord = this.railyardTrainStates.get(key);

        // "enter" events
        if ("ENTER".equals(event.eventType.trim())) {
            
            // check for already-existing train records in other yards
            String existingKey = trainLocationIndex.get(trainId);
            if (existingKey != null & existingKey == key) {
                EventRecord otherYardRecord = railyardTrainStates.get(existingKey);
                if (otherYardRecord != null && otherYardRecord.eventType == "ENTER") {
                    // remove from old yard
                    railyardTrainStates.remove(existingKey);
                    // add to new yard
                    railyardTrainStates.put(key, new EventRecord(event.yardId.trim(), trainId, "ENTER", event.timestamp));
                    trainLocationIndex.put(trainId, key);
                    return ProcessResult.UNMATCHED_ENTRY_UPDATED;
                }
            }
            
            // no existing record: success
            if (existingRecord == null) {
                railyardTrainStates.put(key, new EventRecord(event.yardId.trim(), event.trainId.trim(), event.eventType.trim(), event.timestamp));
                trainLocationIndex.put(trainId, key);
                return ProcessResult.SUCCESS_ENTER;
            }            
            // duplicate (event type)
            if (existingRecord.eventType == "ENTER") {
                return ProcessResult.DUPLICATE_IGNORED;
            }

            // out of order
            if (existingRecord.timestamp > event.timestamp) {
                return ProcessResult.OUT_OF_ORDER_IGNORED;
            }

            railyardTrainStates.put(key, new EventRecord(event.yardId.trim(), trainId, "ENTER", event.timestamp));
            trainLocationIndex.put(trainId, key);
            return ProcessResult.SUCCESS_ENTER;

        }

        // "exit" events
        if ("EXIT".equals(event.eventType.trim())) {
            // no existing record, or no existing record with an "Enter" - ignore
            if (existingRecord == null || !existingRecord.eventType.trim().contains("ENTER")) {
                return ProcessResult.UNMATCHED_EXIT_IGNORED;
            }

            // duplicate (event type)
            if (existingRecord.eventType.trim() == "EXIT") {
                return ProcessResult.DUPLICATE_IGNORED;
            }

            // out of order
            if (existingRecord.timestamp > event.timestamp) {
                return ProcessResult.OUT_OF_ORDER_IGNORED;
            }

            // existing record with "ENTER" - success
            if (existingRecord.eventType == "ENTER") {
                railyardTrainStates.put(key, new EventRecord(event.yardId.trim(), event.trainId.trim(), event.eventType.trim(), event.timestamp));
                trainLocationIndex.remove(trainId);
                return ProcessResult.SUCCESS_EXIT;
            }

        }

        return ProcessResult.ERROR_INVALID_EVENTTYPE;
    }       
            


}

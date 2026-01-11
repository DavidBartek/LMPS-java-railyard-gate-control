public class Main {
    
    public static void main(String[] args) {
        
        RailYardService processor = new RailYardService();
        
        // test cases

        // 1: valid entry
        EventRecord event1 = new EventRecord("Y001", "T001", "ENTER", 1000L);
        System.out.println("Event 1: " + processor.processEvent(event1));

        // 2: duplicate entry
        EventRecord event2 = new EventRecord("Y001", "T001", "ENTER", 1000L);
        System.out.println("Event 2: " + processor.processEvent(event2));

        // 3: out of order exit
        EventRecord event3 = new EventRecord("Y001", "T001", "EXIT", 999L);
        System.out.println("Event 3: " + processor.processEvent(event3));

        // 4: valid exit
        EventRecord event4 = new EventRecord("Y001", "T001", "EXIT", 2000L);
        System.out.println("Event 4: " + processor.processEvent(event4));

        // 5: duplicate exit
        EventRecord event5 = new EventRecord("Y001", "T001", "EXIT", 2000L);
        System.out.println("Event 5: " + processor.processEvent(event5));

        // 6: unmatched exit
        EventRecord event6 = new EventRecord("Y001", "T002", "EXIT", 1500L);
        System.out.println("Event 6: " + processor.processEvent(event6));

        // 7-11: all the invalid event inputs
        EventRecord event7 = new EventRecord("", "T001", "ENTER", 2000L);
        System.out.println("Event 7: " + processor.processEvent(event7));

        EventRecord event8 = new EventRecord("Y002", null, "ENTER", 2000L);
        System.out.println("Event 8: " + processor.processEvent(event8));

        EventRecord event9 = new EventRecord("Y002", "T005", "PAUSED", 2500L);
        System.out.println("Event 9: " + processor.processEvent(event9));

        EventRecord event10 = new EventRecord("Y002", "T004", "ENTER", 0L);
        System.out.println("Event 10: " + processor.processEvent(event10));

        System.out.println("Event 11: " + processor.processEvent(null));
    
        // add some additional (valid) events
        EventRecord event12 = new EventRecord("Y001", "T005", "ENTER", 1000L);
        System.out.println("Event 12: " + processor.processEvent(event12));

        EventRecord event13 = new EventRecord("Y001", "T050", "ENTER", 1001L);
        System.out.println("Event 13: " + processor.processEvent(event13));

        EventRecord event14 = new EventRecord("Y002", "T500", "ENTER", 1000L);
        System.out.println("Event 14: " + processor.processEvent(event14));

        EventRecord event15 = new EventRecord("Y001", "T005", "EXIT", 1010L);
        System.out.println("Event 15: " + processor.processEvent(event15));

        // get all records in hash map
        System.out.println("\nAll Shipments:");
        processor.getAllRailyardTrainStates().forEach((key, event) ->
            System.out.println("Key: " + key + ", yardId: " + event.yardId + ", trainId: " + event.trainId + ", event type: " + event.eventType + ", timestamp: " + event.timestamp)
        );


    }

}

//         SUCCESS_ENTER,
//         SUCCESS_EXIT,
//         DUPLICATE_IGNORED,
//         OUT_OF_ORDER_IGNORED,
//         UNMATCHED_EXIT_IGNORED,
//         ERROR_NULL_EVENT,
//         ERROR_INVALID_YARDID,
//         ERROR_INVALID_TRAINID,
//         ERROR_INVALID_EVENTTYPE,
//         ERROR_INVALID_TIMESTAMP
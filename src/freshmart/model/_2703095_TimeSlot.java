package freshmart.model;

public enum _2703095_TimeSlot {
    MORNING("9:00 AM - 12:00 PM"),
    AFTERNOON("12:00 PM - 3:00 PM"),
    EVENING("3:00 PM - 6:00 PM");

    private final String label;

    _2703095_TimeSlot(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

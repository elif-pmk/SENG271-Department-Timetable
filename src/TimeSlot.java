public class TimeSlot {
    private String day;
    private int startHour;
    private int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public boolean isValid() {
        return startHour >= 9 && endHour <= 17 && startHour < endHour;
    }

    public int getDuration() {
        return endHour - startHour;
    }

    public boolean overlapsWith(TimeSlot other) {
        if (other == null) return false;
        return this.day.equalsIgnoreCase(other.day)
                && this.startHour < other.endHour
                && other.startHour < this.endHour;
    }

    public static TimeSlot parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty time slot");
        }
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid time format: " + text);
        }
        String day = parts[0];
        if (!day.equalsIgnoreCase("Mon") && !day.equalsIgnoreCase("Tue")
                && !day.equalsIgnoreCase("Wed") && !day.equalsIgnoreCase("Thu")
                && !day.equalsIgnoreCase("Fri")) {
            throw new IllegalArgumentException("Invalid day: " + day);
        }
        String[] hours = parts[1].split("-");
        if (hours.length != 2) {
            throw new IllegalArgumentException("Invalid hour range: " + parts[1]);
        }
        int start = Integer.parseInt(hours[0].split(":")[0]);
        int end = Integer.parseInt(hours[1].split(":")[0]);
        TimeSlot slot = new TimeSlot(day, start, end);
        if (!slot.isValid()) {
            throw new IllegalArgumentException("Out of working hours (09:00-17:00): " + text);
        }
        return slot;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    @Override
    public String toString() {
        return String.format("%s %02d:00-%02d:00", day, startHour, endHour);
    }
}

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
        String day = normalizeDay(parts[0]);
        if (day == null) {
            throw new IllegalArgumentException("Invalid day: " + parts[0]);
        }
        String[] hours = parts[1].split("-");
        if (hours.length != 2) {
            throw new IllegalArgumentException("Invalid hour range: " + parts[1]);
        }
        int start = parseHourToken(hours[0]);
        int end = parseHourToken(hours[1]);
        TimeSlot slot = new TimeSlot(day, start, end);
        if (!slot.isValid()) {
            throw new IllegalArgumentException("Out of working hours (09:00-17:00): " + text);
        }
        return slot;
    }

    public static String normalizeDay(String rawDay) {
        if (rawDay == null) return null;
        String d = rawDay.trim();
        if (d.equalsIgnoreCase("Mon") || d.equalsIgnoreCase("Monday")) return "Mon";
        if (d.equalsIgnoreCase("Tue") || d.equalsIgnoreCase("Tuesday")) return "Tue";
        if (d.equalsIgnoreCase("Wed") || d.equalsIgnoreCase("Wednesday")) return "Wed";
        if (d.equalsIgnoreCase("Thu") || d.equalsIgnoreCase("Thursday")) return "Thu";
        if (d.equalsIgnoreCase("Fri") || d.equalsIgnoreCase("Friday")) return "Fri";
        return null;
    }

    public static int parseHourToken(String token) {
        String trimmed = token.trim();
        String[] hm = trimmed.split(":");
        if (hm.length > 2) {
            throw new IllegalArgumentException("Invalid hour token: " + token);
        }
        int hour = Integer.parseInt(hm[0]);
        if (hm.length == 2) {
            int minute = Integer.parseInt(hm[1]);
            if (minute != 0) {
                throw new IllegalArgumentException("Only whole-hour slots (:00) are supported: " + token);
            }
        }
        return hour;
    }

    public boolean matches(TimeSlot other) {
        if (other == null) return false;
        return this.day.equalsIgnoreCase(other.day)
                && this.startHour == other.startHour
                && this.endHour == other.endHour;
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

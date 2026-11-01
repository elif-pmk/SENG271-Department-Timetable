public class TimeSlot {

    String day;
    int startHour;
    int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public boolean isValid() {
        return startHour >= 9 &&
               endHour <= 17 &&
               startHour < endHour;
    }
}

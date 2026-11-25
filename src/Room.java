import java.util.ArrayList;
import java.util.List;

public class Room {
    private String roomId;
    private String roomType;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room(String id, String type, int cap) {
        this.roomId = id;
        this.roomType = type;
        this.capacity = cap;
        this.unavailableSlots = new ArrayList<>();
    }

    public void addUnavailableSlot(TimeSlot slot) {
        this.unavailableSlots.add(slot);
    }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot u : unavailableSlots) {
            if (u.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean hasEnoughCapacity(int studentCount) {
        return capacity >= studentCount;
    }

    public boolean hasCorrectType(String requiredType) {
        return roomType.equalsIgnoreCase(requiredType);
    }

    public String getRoomId() { return roomId; }
    public String getRoomType() { return roomType; }
    public int getCapacity() { return capacity; }
    public List<TimeSlot> getUnavailableSlots() { return unavailableSlots; }
}
public class Room {
    private String roomId;
    private String roomType;
    private int capacity;

    public Room(String id, String type, int cap) {
        this.roomId = id;
        this.roomType = type;
        this.capacity = cap;
    }

    public boolean hasEnoughCapacity(int studentCount) {
        return capacity >= studentCount;
    }

    public boolean hasCorrectType(String requiredType) {
        return roomType.equalsIgnoreCase(requiredType);
    }

    public String getRoomId() {
        return roomId;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getCapacity() {
        return capacity;
    }
}
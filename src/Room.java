public class Room {

    String roomId;
    String roomType;
    int capacity;

    public Room(String id, String type, int cap) {
        roomId = id;
        roomType = type;
        capacity = cap;
    }

    public boolean hasEnoughCapacity(int studentCount) {
        return capacity >= studentCount;
    }
    
    public boolean hasCorrectType(String requiredType){
        return roomType.equalsIgnoreCase(requiredType);
}
}

package model;

/**
 * Represents a room in the hostel.
 */
public class Room {
    private int roomId;
    private String roomType;  // "Single" or "Double"
    private int capacity;
    private int occupied;

    // Default constructor
    public Room() {}

    // Constructor with all fields
    public Room(int roomId, String roomType, int capacity, int occupied) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.capacity = capacity;
        this.occupied = occupied;
    }

    // Getters and Setters
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getOccupied() { return occupied; }
    public void setOccupied(int occupied) { this.occupied = occupied; }

    /**
     * Returns true if the room still has space.
     */
    public boolean isAvailable() {
        return occupied < capacity;
    }

    @Override
    public String toString() {
        return "Room " + roomId + " (" + roomType + ")";
    }
}

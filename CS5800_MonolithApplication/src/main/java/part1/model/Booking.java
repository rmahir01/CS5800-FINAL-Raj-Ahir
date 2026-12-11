//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.model;

import part1.pattern.*;

public class Booking {

    private final int id;
    private final int roomId;
    private final int teamId;
    private final String startTime;
    private final int durationHours;
    private final double totalPrice;

    private BookingState state;

    public Booking(
            int id,
            int roomId,
            int teamId,
            String startTime,
            int durationHours,
            double totalPrice,
            BookingState state
    ) {

        this.id = id;
        this.roomId = roomId;
        this.teamId = teamId;
        this.startTime = startTime;
        this.durationHours = durationHours;
        this.totalPrice = totalPrice;
        this.state = state;
    }

    public int getId() {
        return id;
    }

    public int getRoomId() {
        return roomId;
    }

    public int getTeamId() {
        return teamId;
    }

    public String getStartTime() {
        return startTime;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return state.name();
    }

    public void confirm() {
        state = state.confirm();
    }

    public void cancel() {
        state = state.cancel();
    }

    public void setState(BookingState state) {
        this.state = state;
    }
}
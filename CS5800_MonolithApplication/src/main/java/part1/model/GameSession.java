//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.model;

public class GameSession {

    private final int id;
    private final int bookingId;
    private final String startTime;
    private final String endTime;
    private final int hintCount;

    public GameSession(
            int id,
            int bookingId,
            String startTime,
            String endTime,
            int hintCount
    ) {

        this.id = id;
        this.bookingId = bookingId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hintCount = hintCount;
    }

    public int getId() {
        return id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public int getHintCount() {
        return hintCount;
    }
}
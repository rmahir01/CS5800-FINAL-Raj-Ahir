//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import part1.model.*;
import part1.service.*;
import part1.data.*;
import part1.pattern.*;

import java.util.List;

//Facade Pattern: The console layer uses one simple entry point for business operations.

public class EscapeRoomFacade {

    private final RoomService rooms;
    private final TeamService teams;
    private final BookingService bookings;
    private final GameSessionService sessions;
    private final ReportService reports;

    private final RoomRepository roomRepo;
    private final TeamRepository teamRepo;

    public EscapeRoomFacade() {

        RoomRepository rr = new RoomRepository();
        TeamRepository tr = new TeamRepository();
        BookingRepository br = new BookingRepository();
        GameSessionRepository gr = new GameSessionRepository();

        rooms = new RoomService(rr, new StandardRoomFactory());

        teams = new TeamService(tr);

        BookingNotificationSubject subject =
                new BookingNotificationSubject();

        subject.addObserver(new BookingNotification());

        bookings = new BookingService(
                rr,
                tr,
                br,
                new StandardPricingStrategy(),
                subject
        );

        sessions = new GameSessionService(br, gr);

        reports = new ReportService(br, gr);

        roomRepo = rr;
        teamRepo = tr;
    }

    public Room registerRoom(String n, String d, double p) {
        return rooms.register(n, d, p);
    }

    public CustomerTeam registerTeam(String n, int p) {
        return teams.register(n, p);
    }

    public Booking createBooking(
            int r,
            int t,
            String date,
            int duration
    ) {
        return bookings.create(r, t, date, duration);
    }

    public Booking confirmBooking(int id) {
        return bookings.confirm(id);
    }

    public Booking cancelBooking(int id) {
        return bookings.cancel(id);
    }

    public void startSession(int id) {
        sessions.start(id);
    }

    public void finishSession(int id, int hints) {
        sessions.finish(id, hints);
    }

    public String report() {
        return reports.generate();
    }

    public List<Room> rooms() {
        return rooms.all();
    }

    public List<CustomerTeam> teams() {
        return teams.all();
    }

    public List<Booking> bookings() {
        return bookings.all();
    }
}
//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;

public class ListDataCommand implements Command {

 private final EscapeRoomFacade f;

 public ListDataCommand(EscapeRoomFacade f) {
  this.f = f;
 }

 public void execute() {

  System.out.println("-- ROOMS --");
  f.rooms().forEach(System.out::println);

  System.out.println("-- TEAMS --");
  f.teams().forEach(System.out::println);

  System.out.println("-- BOOKINGS --");

  f.bookings().forEach(b ->
          System.out.printf(
                  "#%d room=%d team=%d start=%s duration=%dh price=$%.2f status=%s%n",
                  b.getId(),
                  b.getRoomId(),
                  b.getTeamId(),
                  b.getStartTime(),
                  b.getDurationHours(),
                  b.getTotalPrice(),
                  b.getStatus()
          )
  );
 }
}
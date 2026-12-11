//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.Scanner;

public class FinishSessionCommand implements Command {

 private final Scanner s;
 private final EscapeRoomFacade f;

 public FinishSessionCommand(Scanner s, EscapeRoomFacade f) {
  this.s = s;
  this.f = f;
 }

 public void execute() {
  int id = Integer.parseInt(
          ConsoleUI.ask(s, "Booking ID: ")
  );

  int hints = Integer.parseInt(
          ConsoleUI.ask(s, "Number of hints used: ")
  );

  f.finishSession(id, hints);

  System.out.println("Game session completed.");
 }
}
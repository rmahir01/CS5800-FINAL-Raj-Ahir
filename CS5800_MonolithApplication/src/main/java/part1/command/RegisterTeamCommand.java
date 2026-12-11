//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.Scanner;

public class RegisterTeamCommand implements Command {

 private final Scanner s;
 private final EscapeRoomFacade f;

 public RegisterTeamCommand(Scanner s, EscapeRoomFacade f) {
  this.s = s;
  this.f = f;
 }

 public void execute() {
  String n = ConsoleUI.ask(s, "Team name: ");

  int p = Integer.parseInt(
          ConsoleUI.ask(s, "Number of players: ")
  );

  var t = f.registerTeam(n, p);

  System.out.println("Team registered. ID: " + t.id());
 }
}
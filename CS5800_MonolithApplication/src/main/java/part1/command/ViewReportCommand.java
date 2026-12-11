//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;

public class ViewReportCommand implements Command {

 private final EscapeRoomFacade f;

 public ViewReportCommand(EscapeRoomFacade f) {
  this.f = f;
 }

 public void execute() {
  System.out.println(f.report());
 }
}
package org.gdakon.dispatch.adapter.web;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.gdakon.dispatch.domain.Day;
import org.gdakon.dispatch.domain.Description;
import org.gdakon.dispatch.domain.Name;
import org.gdakon.dispatch.domain.Time;
import org.gdakon.dispatch.domain.location.Location;
import org.gdakon.dispatch.domain.location.LocationId;
import org.gdakon.dispatch.domain.location.Locations;
import org.gdakon.dispatch.domain.shift.Shift;
import org.gdakon.dispatch.domain.shift.ShiftDuration;
import org.gdakon.dispatch.domain.shift.ShiftId;
import org.gdakon.dispatch.domain.shift.Shifts;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@AllArgsConstructor
public class CalendarController {
  private final Shifts shifts;
  private final Locations locations;
  private static final String[] COLORS = {"amber", "blue", "cyan", "emerald", "fuchsia", "green", "indigo", "lime", "orange", "pink", "red", "sky", "stone", "teal", "violet", "zinc"};

  @GetMapping("/calendar")
  public String shifts(@RequestParam(required = false) String search, Model model) {
    List<Shift> shiftList = shifts.view();
    if (search != null && !search.isBlank()) {
      model.addAttribute("found", shiftList.stream().filter(q->q.name().value().contains(search) || q.description().value().contains(search)).map(Shift::id).toList());
    } else {
      model.addAttribute("found", shiftList.stream().map(Shift::id).toList());
    }
    model.addAttribute("shifts", shiftList.stream().collect(Collectors.groupingBy(s->s.day().value())));
    model.addAttribute("locations", locations.view());
    model.addAttribute("search", search);
    model.addAttribute("colors", COLORS);
    return "shifts/calendar";
  }

  @GetMapping("/calendar/{id}")
  public String editView(@RequestParam(required = false) String search, @PathVariable ShiftId id, Model model) {
    List<Shift> shiftList = shifts.view();
    if (search != null && !search.isBlank()) {
      model.addAttribute("found", shiftList.stream().filter(q->q.name().value().contains(search) || q.description().value().contains(search)).map(Shift::id).toList());
    } else {
      model.addAttribute("found", shiftList.stream().map(Shift::id).toList());
    }
    model.addAttribute("shifts", shiftList.stream().collect(Collectors.groupingBy(s->s.day().value())));
    model.addAttribute("locations", locations.view());
    model.addAttribute("search", search);
    model.addAttribute("colors", COLORS);
    model.addAttribute("edit", shifts.find(id).orElseThrow());
    return "shifts/calendar";
  }

  @PostMapping("/calendar/{id}")
  public String update(@PathVariable ShiftId id,
    @RequestParam Name name,
    @RequestParam Description description,
    @RequestParam Day day,
    @RequestParam Time start,
    @RequestParam ShiftDuration duration,
    @RequestParam(required = false) Optional<LocationId> location) {
    shifts.find(id).orElseThrow();
    Location loc = location.map(locations::find).map(Optional::orElseThrow).orElse(Location.NOWHERE);
    shifts.save(new Shift(id, name, description, day, start, duration, loc));
    return "redirect:/calendar";
  }

  @PostMapping("/calendar/{id}/delete")
  public String delete(@PathVariable String id) {
    ShiftId shiftId = ShiftId.from(id);
    shifts.find(shiftId).orElseThrow();
    shifts.delete(shiftId);
    return "redirect:/calendar";
  }

  @PostMapping("/calendar")
  public String shifts(
    @RequestParam Name name,
    @RequestParam Description description,
    @RequestParam Day day,
    @RequestParam Time start,
    @RequestParam ShiftDuration duration,
    @RequestParam(required = false) Optional<LocationId> location) {
    Location loc = location.map(locations::find).map(Optional::orElseThrow).orElse(Location.NOWHERE);
    shifts.save(new Shift(ShiftId.generate(), name, description, day, start, duration, loc));
    return "redirect:/calendar";
  }
  @GetMapping(value = "/calendarBackground/{lines}", produces = "image/svg+xml")
  @ResponseBody
  public String background(@PathVariable Integer lines, HttpServletResponse response) {
    if (lines < 23 || lines > 47) {
      throw new IllegalArgumentException();
    }
    response.addHeader("Cache-Control", "max-age=600");
    response.setContentType("image/svg+xml");
    StringBuilder sb = new StringBuilder();
    sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1000 ");
    sb.append(lines+1);
    sb.append("00' preserveAspectRatio='none'><g stroke='#cccccc' stroke-width='2' stroke-linecap='round' stroke-dasharray='1,8' vector-effect='non-scaling-stroke'>");
    for (int i = 1; i <= lines; i++) {
      sb.append("<line x1='0' x2='1000' y1='").append(i).append("00' y2='").append(i).append("00' />");
    }
    sb.append("</g></svg>");
    return sb.toString();
  }
}

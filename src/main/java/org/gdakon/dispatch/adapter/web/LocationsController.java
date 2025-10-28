package org.gdakon.dispatch.adapter.web;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxResponse;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import lombok.AllArgsConstructor;
import org.gdakon.dispatch.domain.Name;
import org.gdakon.dispatch.domain.location.Location;
import org.gdakon.dispatch.domain.location.LocationId;
import org.gdakon.dispatch.domain.location.Locations;
import org.gdakon.dispatch.domain.location.Position;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.FragmentsRendering;

import java.util.Map;
import java.util.stream.Stream;

@Controller
@AllArgsConstructor
public class LocationsController {
  private final Locations locations;

  @GetMapping("/locations")
  public String locations(@RequestParam(required = false) String search, Model model) {
    Stream<Location> values = locations.view().stream();
    if (search != null && !search.isBlank()) {
      values = values.filter(q->q.name().value().contains(search) || q.position().value().contains(search));
    }
    model.addAttribute("locations", values);
    model.addAttribute("search", search);
    model.addAttribute("map", Map.of("foo", 222));
    return "locations/locations";
  }

  @GetMapping("/locations")
  @HxRequest
  public FragmentsRendering locationsHtmx(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) String position,
                                          @RequestParam(required = false) String name,
                                          Model model, HtmxRequest request, HtmxResponse response) {
    Stream<Location> values = locations.view().stream();
    if (search != null && !search.isBlank()) {
        values = values.filter(q->q.name().value().contains(search) || q.position().value().contains(search));
    }
    model.addAttribute("locations", values);
    model.addAttribute("search", search);
    return FragmentsRendering
            .with("locations/locations :: entries")
            .fragment("locations/locations :: addForm", Map.of("position", position, "name", name))
            .build();
  }

  @GetMapping("/locations/{id}")
  public String editView(@RequestParam(required = false) String search, @PathVariable LocationId id, Model model) {
    Stream<Location> values = locations.view().stream();
    if (search != null && !search.isBlank()) {
      values = values.filter(q->q.name().value().contains(search) || q.position().value().contains(search));
    }
    model.addAttribute("locations", values);
    model.addAttribute("edit", id.id().toString());
    model.addAttribute("search", search);
    return "locations/locations";
  }

  @PostMapping("/locations/{id}")
  public String update(@PathVariable LocationId id, @RequestParam Name name, @RequestParam Position position) {
    locations.find(id).orElseThrow();
    locations.save(new Location(id, name, position));
    return "redirect:/locations";
  }

  @PostMapping("/locations/{id}/delete")
  public String delete(@PathVariable LocationId id) {
    locations.find(id).orElseThrow();
    locations.delete(id);
    return "redirect:/locations";
  }

  @PostMapping("/locations")
  public String locations(@RequestParam(required = false) String search, @RequestParam Name name, @RequestParam Position position) {
    Location location = new Location(LocationId.generate(), name, position);
    locations.save(location);
    return "redirect:/locations?search=" + search;
  }
}

package nz.ac.canterbury.seng302.homehelper.entity.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Simple class representing a route as any number of positions
 */
public class MapRoute {
    private List<MapPosition> route = new ArrayList<>();

    /**
     * Create a new route with any number of positions
     * @param points points along the route in order first to last
     */
    public MapRoute(MapPosition ...points) {
        Collections.addAll(route, points);
    }

    public List<MapPosition> getRoute() {
        return route;
    }
    public void setRoute(List<MapPosition> route) {
        this.route = route;
    }
}

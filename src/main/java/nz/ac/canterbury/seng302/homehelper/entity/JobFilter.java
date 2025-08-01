package nz.ac.canterbury.seng302.homehelper.entity;

import java.time.LocalDate;
import java.util.List;

public record JobFilter(
        String keywords,
//        List<String> jobTypes,
        String jobTypes,
        String city,
        LocalDate startDate,
        LocalDate dueDate
) {
}

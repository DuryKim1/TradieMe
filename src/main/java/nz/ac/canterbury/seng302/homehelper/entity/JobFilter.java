package nz.ac.canterbury.seng302.homehelper.entity;

import java.time.LocalDate;

public record JobFilter(
        String keywords,
        String jobTypes,
        String city,
        LocalDate startDate,
        LocalDate dueDate
) {
}

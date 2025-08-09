package nz.ac.canterbury.seng302.homehelper.entity;

public record JobFilter(
        String keywords,
        String jobTypes,
        String city,
        String startDate,
        String dueDate
) {
}

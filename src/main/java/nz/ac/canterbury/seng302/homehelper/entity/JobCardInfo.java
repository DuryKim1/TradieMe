package nz.ac.canterbury.seng302.homehelper.entity;

public class JobCardInfo {

    String title;
    String userFullName;
    String startDate;
    String endDate;
    String location;
    String jobType;
    String budget;

    public JobCardInfo(
            String title,
            String userFullName,
            String startDate,
            String endDate,
            String location,
            String jobType,
            String budget
    ) {
        this.title = title;
        this.userFullName = userFullName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
        this.jobType = jobType;
        this.budget = budget;
    }

    public String getTitle() {
        return title;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getBudget() {
        return budget;
    }

    public void setBudget(String budget) {
        this.budget = budget;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

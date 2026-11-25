public class ConstraintRule {
    private String priority;
    private String courseCode;
    private String sessionType;
    private String ruleType;
    private String value;

    public ConstraintRule(String priority, String courseCode, String sessionType, String ruleType, String value) {
        this.priority = priority;
        this.courseCode = courseCode;
        this.sessionType = sessionType;
        this.ruleType = ruleType;
        this.value = value;
    }

    public boolean isMandatory() {
        return "MANDATORY".equalsIgnoreCase(priority);
    }

    public String getPriority() { return priority; }
    public String getCourseCode() { return courseCode; }
    public String getSessionType() { return sessionType; }
    public String getRuleType() { return ruleType; }
    public String getValue() { return value; }
}

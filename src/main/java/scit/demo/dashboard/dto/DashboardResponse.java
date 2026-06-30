package scit.demo.dashboard.dto;

public record DashboardResponse(
        long totalEventCount,
        long totalApplicationCount,
        long pendingApplicationCount,
        long approvedApplicationCount,
        long rejectedApplicationCount,
        long attendedCount,
        long absentCount,
        double attendanceRate,
        long feedbackCount,
        double averageRating
) {
}
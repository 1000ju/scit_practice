package scit.demo.dashboard.dto;

public record EventDashboardResponse(
        Long eventId,
        String eventTitle,
        int capacity,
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
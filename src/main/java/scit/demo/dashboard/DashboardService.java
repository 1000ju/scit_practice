package scit.demo.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.attendance.AttendanceRepository;
import scit.demo.attendance.entity.AttendanceStatus;
import scit.demo.dashboard.dto.DashboardResponse;
import scit.demo.dashboard.dto.EventDashboardResponse;
import scit.demo.event.EventRepository;
import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventErrorCode;
import scit.demo.eventapplication.EventApplicationRepository;
import scit.demo.eventapplication.entity.EventApplicationStatus;
import scit.demo.exception.BusinessException;
import scit.demo.feedback.FeedbackRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final EventRepository eventRepository;
    private final EventApplicationRepository eventApplicationRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;

    // 전체 대시보드 조회
    public DashboardResponse getDashboard() {
        // 1. 전체 행사 수
        long totalEventCount = eventRepository.count();

        // 2. 전체 신청 수
        long totalApplicationCount = eventApplicationRepository.count();

        // 3. 신청 상태별 개수
        long pendingApplicationCount =
                eventApplicationRepository.countByStatus(EventApplicationStatus.PENDING);

        long approvedApplicationCount =
                eventApplicationRepository.countByStatus(EventApplicationStatus.APPROVED);

        long rejectedApplicationCount =
                eventApplicationRepository.countByStatus(EventApplicationStatus.REJECTED);

        // 4. 출석 상태별 개수
        long attendedCount =
                attendanceRepository.countByStatus(AttendanceStatus.ATTENDED);

        long absentCount =
                attendanceRepository.countByStatus(AttendanceStatus.ABSENT);

        // 5. 출석률 계산
        double attendanceRate = calculateAttendanceRate(
                attendedCount,
                absentCount
        );

        // 6. 피드백 수와 평균 만족도
        long feedbackCount = feedbackRepository.count();

        double averageRating = feedbackRepository.getAverageRating();

        // 7. 전체 대시보드 응답 생성
        return new DashboardResponse(
                totalEventCount,
                totalApplicationCount,
                pendingApplicationCount,
                approvedApplicationCount,
                rejectedApplicationCount,
                attendedCount,
                absentCount,
                attendanceRate,
                feedbackCount,
                averageRating
        );
    }

    // 행사별 대시보드 조회
    public EventDashboardResponse getEventDashboard(Long eventId) {
        // 1. 행사 조회
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new BusinessException(EventErrorCode.EVENT_NOT_FOUND)
                );

        // 2. 해당 행사 신청 수
        long totalApplicationCount =
                eventApplicationRepository.findByEventId(eventId).size();

        // 3. 해당 행사 신청 상태별 개수
        long pendingApplicationCount =
                eventApplicationRepository.countByEventIdAndStatus(
                        eventId,
                        EventApplicationStatus.PENDING
                );

        long approvedApplicationCount =
                eventApplicationRepository.countByEventIdAndStatus(
                        eventId,
                        EventApplicationStatus.APPROVED
                );

        long rejectedApplicationCount =
                eventApplicationRepository.countByEventIdAndStatus(
                        eventId,
                        EventApplicationStatus.REJECTED
                );

        // 4. 해당 행사 출석 상태별 개수
        long attendedCount =
                attendanceRepository.countByEventApplication_Event_IdAndStatus(
                        eventId,
                        AttendanceStatus.ATTENDED
                );

        long absentCount =
                attendanceRepository.countByEventApplication_Event_IdAndStatus(
                        eventId,
                        AttendanceStatus.ABSENT
                );

        // 5. 해당 행사 출석률 계산
        double attendanceRate = calculateAttendanceRate(
                attendedCount,
                absentCount
        );

        // 6. 해당 행사 피드백 수와 평균 만족도
        long feedbackCount = feedbackRepository.countByEventId(eventId);

        double averageRating =
                feedbackRepository.getAverageRatingByEventId(eventId);

        // 7. 행사별 대시보드 응답 생성
        return new EventDashboardResponse(
                event.getId(),
                event.getTitle(),
                event.getCapacity(),
                totalApplicationCount,
                pendingApplicationCount,
                approvedApplicationCount,
                rejectedApplicationCount,
                attendedCount,
                absentCount,
                attendanceRate,
                feedbackCount,
                averageRating
        );
    }

    // 출석률 계산
    // 출석률 = 출석 수 / (출석 수 + 결석 수) * 100
    private double calculateAttendanceRate(
            long attendedCount,
            long absentCount
    ) {
        long totalCheckedCount = attendedCount + absentCount;

        if (totalCheckedCount == 0) {
            return 0.0;
        }

        return (double) attendedCount / totalCheckedCount * 100;
    }
}
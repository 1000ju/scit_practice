package scit.demo.feedback;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.attendance.AttendanceRepository;
import scit.demo.attendance.entity.AttendanceStatus;
import scit.demo.event.EventRepository;
import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventErrorCode;
import scit.demo.exception.BusinessException;
import scit.demo.feedback.dto.FeedbackCreateRequest;
import scit.demo.feedback.dto.FeedbackResponse;
import scit.demo.feedback.entity.Feedback;
import scit.demo.feedback.entity.FeedbackErrorCode;
import scit.demo.login.AuthErrorCode;
import scit.demo.login.UserRepository;
import scit.demo.login.entity.User;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AttendanceRepository attendanceRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    // 피드백 작성
    // 출석한 사용자만 특정 행사에 피드백을 1회 작성할 수 있음
    @Transactional
    public FeedbackResponse createFeedback(
            Long eventId,
            String userEmail,
            FeedbackCreateRequest request
    ) {
        // 1. 현재 로그인한 사용자 조회
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BusinessException(AuthErrorCode.USER_NOT_FOUND)
                );

        // 2. 피드백을 작성할 행사 조회
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new BusinessException(EventErrorCode.EVENT_NOT_FOUND)
                );

        // 3. 해당 사용자가 해당 행사에 출석했는지 확인
        // Attendance -> EventApplication -> User/Event 구조로 확인
        boolean attended = attendanceRepository
                .existsByEventApplication_User_IdAndEventApplication_Event_IdAndStatus(
                        user.getId(),
                        event.getId(),
                        AttendanceStatus.ATTENDED
                );

        // 4. 출석하지 않은 사용자는 피드백 작성 불가
        if (!attended) {
            throw new BusinessException(FeedbackErrorCode.NOT_ATTENDED);
        }

        // 5. 같은 사용자가 같은 행사에 이미 피드백을 작성했는지 확인
        boolean alreadyWritten = feedbackRepository.existsByUserIdAndEventId(
                user.getId(),
                event.getId()
        );

        // 6. 행사당 사용자 1명은 피드백 1회만 작성 가능
        if (alreadyWritten) {
            throw new BusinessException(FeedbackErrorCode.DUPLICATE_FEEDBACK);
        }

        // 7. 피드백 엔티티 생성
        Feedback feedback = Feedback.create(
                user,
                event,
                request.rating(),
                request.comment()
        );

        // 8. 피드백 저장
        Feedback savedFeedback = feedbackRepository.save(feedback);

        // 9. 저장된 피드백을 응답 DTO로 변환해서 반환
        return FeedbackResponse.from(savedFeedback);
    }

    // 행사별 피드백 조회
    // 관리자가 특정 행사에 작성된 피드백 목록을 확인
    public List<FeedbackResponse> getFeedbacks(Long eventId) {
        // 1. 행사 존재 여부 확인
        if (!eventRepository.existsById(eventId)) {
            throw new BusinessException(EventErrorCode.EVENT_NOT_FOUND);
        }

        // 2. 해당 행사에 작성된 피드백 목록 조회
        // 최신 작성순으로 정렬
        List<Feedback> feedbacks =
                feedbackRepository.findByEventIdOrderByCreatedAtDesc(eventId);

        // 3. Feedback 엔티티 목록을 응답 DTO 목록으로 변환
        return feedbacks.stream()
                .map(FeedbackResponse::from)
                .toList();
    }
}
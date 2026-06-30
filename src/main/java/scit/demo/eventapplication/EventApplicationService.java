package scit.demo.eventapplication;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.event.EventRepository;
import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventErrorCode;
import scit.demo.event.entity.EventStatus;
import scit.demo.eventapplication.dto.EventApplicationResponse;
import scit.demo.eventapplication.entity.EventApplication;
import scit.demo.eventapplication.entity.EventApplicationStatus;
import scit.demo.exception.BusinessException;
import scit.demo.login.AuthErrorCode;
import scit.demo.login.UserRepository;
import scit.demo.login.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventApplicationService {

    private final EventApplicationRepository eventApplicationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    // 행사 신청
    @Transactional
    public EventApplicationResponse apply(
            Long eventId,
            String userEmail
    ) {
        // 1. 로그인한 사용자 조회
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BusinessException(AuthErrorCode.USER_NOT_FOUND)
                );

        // 2. 신청하려는 행사 조회
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new BusinessException(EventErrorCode.EVENT_NOT_FOUND)
                );

        // 3. 삭제/마감/종료된 행사인지 확인
        validateEventCanApply(event);

        // 4. 같은 사용자가 같은 행사에 이미 신청했는지 확인
        if (eventApplicationRepository.existsByUserIdAndEventId(
                user.getId(),
                event.getId()
        )) {
            throw new BusinessException(
                    ApplicationErrorCode.DUPLICATE_APPLICATION
            );
        }

        // 5. 신청 엔티티 생성
        // 처음 신청 상태는 PENDING
        EventApplication application =
                EventApplication.create(user, event);

        // 6. DB 저장
        EventApplication savedApplication =
                eventApplicationRepository.save(application);

        // 7. 행사 신청 내역을 -> 응답 DTO로 변환해서 반환
        return EventApplicationResponse.from(savedApplication);
    }



    // 특정 행사의 신청자 목록 조회
    public List<EventApplicationResponse> getApplications(Long eventId) {
        // 1. 행사 존재 여부 확인
        if (!eventRepository.existsById(eventId)) {
            throw new BusinessException(EventErrorCode.EVENT_NOT_FOUND);
        }

        // 2. 해당 행사에 신청한 목록 조회 후 DTO로 변환
        return eventApplicationRepository.findByEventId(eventId)
                .stream()
                .map(EventApplicationResponse::from)
                .toList();
    }



    // 신청 승인
    @Transactional
    public EventApplicationResponse approve(Long applicationId) {
        // 1. 신청 내역 조회
        EventApplication application =
                eventApplicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ApplicationErrorCode.APPLICATION_NOT_FOUND
                                )
                        );

        // 2. PENDING 상태인지 확인
        // 이미 승인/반려된 신청은 다시 처리할 수 없음
        if (!application.isPending()) {
            throw new BusinessException(
                    ApplicationErrorCode.INVALID_APPLICATION_STATUS
            );
        }

        // 3. 신청이 연결된 행사 가져오기
        Event event = application.getEvent();

        // 4. 현재 승인된 신청자 수 조회
        long approvedCount =
                eventApplicationRepository.countByEventIdAndStatus(
                        event.getId(),
                        EventApplicationStatus.APPROVED
                );

        // 5. 정원 초과 여부 확인
        if (approvedCount >= event.getCapacity()) {
            throw new BusinessException(
                    ApplicationErrorCode.EVENT_CAPACITY_EXCEEDED
            );
        }

        // 6. 신청 상태를 APPROVED로 변경
        application.approve();

        // 7. 변경된 신청 정보를 DTO로 반환
        return EventApplicationResponse.from(application);
    }

    // 신청 반려
    @Transactional
    public EventApplicationResponse reject(Long applicationId) {
        // 1. 신청 내역 조회
        EventApplication application =
                eventApplicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ApplicationErrorCode.APPLICATION_NOT_FOUND
                                )
                        );

        // 2. PENDING 상태인지 확인
        if (!application.isPending()) {
            throw new BusinessException(
                    ApplicationErrorCode.INVALID_APPLICATION_STATUS
            );
        }

        // 3. 신청 상태를 REJECTED로 변경
        application.reject();

        // 4. 변경된 신청 정보를 DTO로 반환
        return EventApplicationResponse.from(application);
    }

    // 신청 가능한 행사인지 검증하는 private 메서드
    private void validateEventCanApply(Event event) {
        // 삭제된 행사는 신청 불가
        if (event.getStatus() == EventStatus.DELETED) {
            throw new BusinessException(EventErrorCode.EVENT_ALREADY_DELETED);
        }

        // OPEN 상태가 아니면 신청 불가
        if (event.getStatus() != EventStatus.OPEN) {
            throw new BusinessException(
                    ApplicationErrorCode.INVALID_APPLICATION_STATUS
            );
        }

        // 행사 날짜가 이미 지났으면 신청 불가
        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException(
                    ApplicationErrorCode.INVALID_APPLICATION_STATUS
            );
        }
    }
}
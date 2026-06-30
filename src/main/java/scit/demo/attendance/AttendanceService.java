package scit.demo.attendance;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.attendance.dto.AttendanceUpdateRequest;
import scit.demo.attendance.entity.Attendance;
import scit.demo.eventapplication.ApplicationErrorCode;
import scit.demo.eventapplication.EventApplicationRepository;
import scit.demo.eventapplication.entity.EventApplication;
import scit.demo.eventapplication.entity.EventApplicationStatus;
import scit.demo.exception.BusinessException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EventApplicationRepository eventApplicationRepository;

    //출석 업데이트 -> 관리자가 모든 출석 관리(수기로 참석자 확인하고 관리자가 기입하는게 일반적)
    @Transactional
    public void updateAttendance(
            Long applicationId,
            AttendanceUpdateRequest request
    ) {
        // 1. 행사 신청 정보 조회
        EventApplication application = eventApplicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new BusinessException(ApplicationErrorCode.APPLICATION_NOT_FOUND)
                );

        // 2. 승인된 신청인지 확인
        if (application.getStatus() != EventApplicationStatus.APPROVED) {
            throw new BusinessException(ApplicationErrorCode.INVALID_APPLICATION_STATUS);
        }

        // 3. 기존 출석 정보가 있으면 수정, 없으면 새로 생성
        attendanceRepository.findByEventApplicationId(application.getId())
                .ifPresentOrElse(
                        attendance -> attendance.updateStatus(request.status()),
                        () -> attendanceRepository.save(
                                Attendance.create(application, request.status())
                        )
                );
    }
}
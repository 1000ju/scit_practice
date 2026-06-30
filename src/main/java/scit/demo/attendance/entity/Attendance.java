package scit.demo.attendance.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import scit.demo.eventapplication.entity.EventApplication;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "attendances")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 출석 처리 대상 신청
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_application_id", nullable = false, unique = true)
    private EventApplication eventApplication;
    //user_id = 10번 유저가
    //event_id = 3번 행사에
    //APPROVED 상태로 신청했고
    //ATTENDED 출석 처리됨

    // ATTENDED, ABSENT
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status;

    // 출석/결석 처리 시각
    @Column(nullable = false)
    private LocalDateTime checkedAt;

    private Attendance(EventApplication eventApplication, AttendanceStatus status) {
        this.eventApplication = eventApplication;
        this.status = status;
        this.checkedAt = LocalDateTime.now();
    }

    public static Attendance create(EventApplication eventApplication, AttendanceStatus status) {
        return new Attendance(eventApplication, status);
    }

    public void updateStatus(AttendanceStatus status) {
        this.status = status;
        this.checkedAt = LocalDateTime.now();
    }
}
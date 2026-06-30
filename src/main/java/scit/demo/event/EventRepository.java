package scit.demo.event;

import org.springframework.data.jpa.repository.JpaRepository;
import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventStatus;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByStatusNotOrderByEventDateAsc(EventStatus status);
    //삭제 행사 제외 후 날짜순 조회

}

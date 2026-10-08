package ma.aboulhoda.campings.common.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepo extends JpaRepository<OutboxEvent, String> {
    List<OutboxEvent> findTop10ByDeliveredOrderByTimestampAsc(boolean delivered);
}

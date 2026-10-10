package ma.aboulhoda.campings.listingservice.campsite;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CampsiteRepo extends JpaRepository<Campsite, String>, JpaSpecificationExecutor<Campsite> {
    Page<Campsite> findByHostId(String hostId, Pageable pageable);
}

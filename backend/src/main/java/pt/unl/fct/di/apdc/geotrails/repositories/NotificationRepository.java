package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.Optional;
import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;

@Repository
public interface NotificationRepository extends DatastoreRepository<NotificationDAO, Long> {

	Page<NotificationDAO> findByOwner(String owner, Pageable page);
	
	Optional<NotificationDAO> findByOwnerAndType(String owner, int type);
	
	void deleteAllById(Iterable<Long> ids);
}
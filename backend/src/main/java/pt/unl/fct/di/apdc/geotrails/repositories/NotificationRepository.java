package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;

@Repository
public interface NotificationRepository extends DatastoreRepository<NotificationDAO, Long> {

	Page<NotificationDAO> findByUsername(String username, Pageable page);
}
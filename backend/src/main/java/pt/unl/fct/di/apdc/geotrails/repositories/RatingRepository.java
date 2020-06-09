package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.Optional;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;

@Repository
public interface RatingRepository extends DatastoreRepository<RatingDAO, Long> {
	
	Page<RatingDAO> findByOwner(String owner, Pageable page);
	
	Page<RatingDAO> findByPath(Long path, Pageable page);
	
	Optional<RatingDAO> findByOwnerAndPath(String owner, Long path);
	
	int countByPath(Long path);
}
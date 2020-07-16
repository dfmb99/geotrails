package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.PathFollowerDAO;

@Repository
public interface PathFollowRepository extends DatastoreRepository<PathFollowerDAO, Long> {

	Optional<PathFollowerDAO> findByUsernameAndPath(String username, Long path);
	
	Page<PathFollowerDAO> findByUsername(String username, Pageable page);
	
	Page<PathFollowerDAO> findByPath(Long path, Pageable page);
	
	List<PathFollowerDAO> findByUsername(String username);
	
	void deleteByUsername(String username);
	
	void deleteByPath(Long path);
}
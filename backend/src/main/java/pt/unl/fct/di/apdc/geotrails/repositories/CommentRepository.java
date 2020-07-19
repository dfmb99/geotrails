package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;

@Repository
public interface CommentRepository extends DatastoreRepository<CommentDAO, Long> {

	Page<CommentDAO> findByOwner(String owner, Pageable page);

	Page<CommentDAO> findByPath(Long path, Pageable page);

	Page<CommentDAO> findByInstant(String instant, Pageable page);
	
	Page<CommentDAO> findByGroupAndTitle(Long group, String title, Pageable page);
	
	void deleteAllByGroup(long group);
	
	void deleteAllByPath(long path);
}
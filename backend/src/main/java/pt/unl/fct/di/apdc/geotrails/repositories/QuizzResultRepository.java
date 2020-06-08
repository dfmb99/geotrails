package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;

@Repository
public interface QuizzResultRepository extends DatastoreRepository<QuizzResultsDAO, Long> {

	boolean existsByOwnerAndGame(String owner, Long game);
	
	Page<QuizzResultsDAO> findByOwner(String owner, Pageable page);
	
	Page<QuizzResultsDAO> findByQuizz(String quizz, Pageable page);
}
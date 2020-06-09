package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;

@Repository
public interface QuizzResultRepository extends DatastoreRepository<QuizzResultsDAO, Long> {

	boolean existsByOwnerAndQuizz(String owner, Long quizz);
	
	Page<QuizzResultsDAO> findByOwner(String owner, Pageable page);
	
	Page<QuizzResultsDAO> findByQuizz(Long quizz, Pageable page);

	List<QuizzResultsDAO> findByQuizz(Long quizz);
}
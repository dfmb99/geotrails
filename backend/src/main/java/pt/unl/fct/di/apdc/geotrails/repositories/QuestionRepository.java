package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;

@Repository
public interface QuestionRepository extends DatastoreRepository<QuestionDAO, Long> {
	
	int countByDiff(int diff);
}
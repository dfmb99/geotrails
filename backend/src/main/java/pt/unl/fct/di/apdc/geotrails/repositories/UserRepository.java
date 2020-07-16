package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;

@Repository
public interface UserRepository extends DatastoreRepository<UserDAO, String> {

	Page<UserDAO> findByName(String name, Pageable page);
	
	Page<UserDAO> findByRole(int role, Pageable page);
	
	List<UserDAO> findByRole(int role);
	
	boolean existsByEmail(String email);
	
	Optional<UserDAO> findByFacebook(String facebook);
	
	Optional<UserDAO> findByGoogle(String google);

	Optional<UserDAO> findByEmail(String email);
	
	long countByRole(int role);
}
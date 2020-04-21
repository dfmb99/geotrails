@file:JvmName("Repositories")

package pt.unl.fct.di.apdc.geotrails.utils

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : DatastoreRepository<UserDAO, String>
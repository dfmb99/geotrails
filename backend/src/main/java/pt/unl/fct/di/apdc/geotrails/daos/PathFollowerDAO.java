package pt.unl.fct.di.apdc.geotrails.daos;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "path follow")
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class PathFollowerDAO {

	@Id
	private Long id;
	private Long path;
	private String username, title;

	public static PathFollowerDAO newInstance(Long path, String username, String title) {
		return new PathFollowerDAO(null, path, username, title);
	}
}
package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.GeoPointDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.types.LatLng;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.GEOPOINT)
public class GeoPointDAO implements DAO {

	private static final long serialVersionUID = 1139453667113795199L;

	@Id
	private Long id;
	private String title;
	
	@Unindexed
	private String text, type;
	
	@Unindexed
	private LatLng point;
	
	@Unindexed
	private List<String> photos;
	
	protected GeoPointDAO (GeoPointDTO dto) {
		this.id = dto.getId();
		this.title = dto.getTitle();
		this.text = dto.getText();
		this.point = dto.getPoint();
		this.photos = dto.getPhotos();
		this.type = dto.getType();
	}
	
	public static GeoPointDAO newInstance(GeoPointDTO dto) {
		GeoPointDAO dao = new GeoPointDAO(dto);
		dao.validOrThrow();
		return dao;
	}
	
	@Override
	public void validOrThrow() {
		if(title == null || point == null)
			throw new BadRequest400Exception(BAD_REQUEST);
	}
}
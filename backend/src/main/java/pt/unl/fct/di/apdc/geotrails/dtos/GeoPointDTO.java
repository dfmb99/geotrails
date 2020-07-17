package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.GeoPointDAO;
import pt.unl.fct.di.apdc.geotrails.utils.types.LatLng;

@Getter
@Setter
public class GeoPointDTO {

	private Long id;
	private String title, text, type;
	private LatLng point;
	private List<String> photos;
	
	protected GeoPointDTO(GeoPointDAO dao) {
		this.id = dao.getId();
		this.title = dao.getTitle();
		this.text = dao.getText();
		this.point = dao.getPoint();
		this.photos = dao.getPhotos();
		this.type = dao.getType();
	}
	
	public static GeoPointDTO newInstance(GeoPointDAO dao) {
		return new GeoPointDTO(dao);
	}
}

package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.*;
import java.io.Serializable;
import javax.servlet.http.HttpServletRequest;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.LOG)
public class LogDAO implements Serializable {

	private static final long serialVersionUID = 548367636100980555L;

	@Id
	private Long key;

	private String username;
	
	@Unindexed
	private String ip, host, loginLatLon, city, country, type;
	
	private Long loginInstant;
	
	public LogDAO(String username, HttpServletRequest request) {
		this.username = username;
		this.ip = request.getRemoteAddr();
		this.host = request.getRemoteHost();
		this.loginLatLon = request.getHeader(LATLON);
		this.city = request.getHeader(CITY);
		this.country = request.getHeader(COUNTRY);
		this.type = request.getHeader(OS);
		this.loginInstant = System.currentTimeMillis();
	}
}
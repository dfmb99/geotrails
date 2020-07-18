package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;

@Getter
@NoArgsConstructor
public class UserDTO {

	private String username, name, email, password, phone, cellPhone, city, district, address, dateOfBirth, start, photo, country;
	private int role, score;
	private boolean[] preferences;
	
	protected UserDTO(UserDAO dao) {
		this.username = dao.getUsername();
		this.name = dao.getName();
		this.email = dao.getEmail();
		this.password = null;
		this.phone = dao.getPhone();
		this.score = dao.getScore();
		this.cellPhone = dao.getCellPhone();
		this.city = dao.getCity();
		this.district = dao.getDistrict();
		this.address = dao.getAddress();
		this.dateOfBirth = dao.getDob();
		this.start = dao.getStart();
		this.role = dao.getRole();
		this.photo = dao.getPhoto();
		this.country = dao.getCountry();
		this.preferences = dao.getPreferences();
	}
	
	public static UserDTO newInstance(UserDAO dao) {
		return new UserDTO(dao);
	}
}
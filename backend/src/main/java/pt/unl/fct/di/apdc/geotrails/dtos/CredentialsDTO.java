package pt.unl.fct.di.apdc.geotrails.dtos;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class CredentialsDTO implements Serializable {

	private static final long serialVersionUID = -6007133836487144367L;
	private String username, password;
	
}
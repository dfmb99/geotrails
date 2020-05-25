package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class QuestionDTO {
	
	@Setter
	private long id;
	private int diff;
	private String question;
	private List<String> answers;
}
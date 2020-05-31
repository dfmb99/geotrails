package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommentDTO {

	private Long id, path;
	private String text, owner, instant;
	
	public CommentDTO(CommentDAO comment) {
		this.id = comment.getId();
		this.path = comment.getPath();
		this.text = comment.getText();
		this.owner = comment.getOwner();
		this.instant = comment.getInstant().toString();
	}
}
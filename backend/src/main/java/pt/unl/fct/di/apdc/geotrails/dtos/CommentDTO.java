package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;

@Getter
@NoArgsConstructor
public class CommentDTO {

	private Long id, path;
	private String text, owner, instant;
	
	protected CommentDTO(CommentDAO comment) {
		this.id = comment.getId();
		this.path = comment.getPath();
		this.text = comment.getText();
		this.owner = comment.getOwner();
		this.instant = comment.getInstant().toString();
	}
	
	public static CommentDTO newInstance(CommentDAO comment) {
		return new CommentDTO(comment);
	}
}
package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.asResponse;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.services.CommentService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@RestController
@RequestMapping(Constants.Rest.COMMENT)
public class CommentController {

	@Autowired
	private CommentService service;
	
	@PostMapping
	public ResponseEntity<Void> addComment(@RequestBody CommentDTO comment, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addComment(CommentDAO.getInstance(comment)).get());
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<CommentDTO> getComment(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new CommentDTO(service.getComment(id)));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteComment(id));
	}
}
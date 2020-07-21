package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;

import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.GroupDTO;
import pt.unl.fct.di.apdc.geotrails.services.GroupService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.GROUP)
@Api(description = "Pedidos Rest relacionados com grupos.")
public class GroupController extends AbstractController {

	@Autowired
	private GroupService service;

	@PostMapping
	@ApiOperation(value = "Adiciona um grupo ao sistema.", response = Long.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O grupo foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 409, message = "O utilizador já tem esse grupo."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Long> createGroup(@RequestBody GroupDTO group, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.createGroup(GroupDAO.newInstance(group)));
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "Vai buscar o grupo.", response = GroupDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O grupo foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O grupo não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<GroupDTO> getGroup(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(GroupDTO.newInstance(service.getGroup(id)));
	}

	@DeleteMapping("/{id}")
	@ApiOperation(value = "Apaga o grupo.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O grupo foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O grupo não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteGroup(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.deleteGroup(id));
	}

	@PostMapping("/comment")
	@ApiOperation(value = "Adiciona o comentário.", response = CommentDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências (grupo ou user) não foram cumpridas.") })
	public ResponseEntity<CommentDTO> addComment(@RequestBody CommentDTO comment, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.addComment(CommentDAO.newInstance(comment)).get()));
	}

	@GetMapping("/comment/{id}")
	@ApiOperation(value = "Retorna o comentário.", response = CommentDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O comentário não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<CommentDTO> getComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.getComment(id)));
	}

	@DeleteMapping("/comment/{id}")
	@ApiOperation(value = "Apaga o comentário.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O comentário não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteComment(id));
	}

	@PutMapping("/user/{id}/{user}")
	@ApiOperation(value = "Adiciona o user.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O user foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências (grupo ou user) não foram cumpridas.") })
	public ResponseEntity<Void> addUser(@PathVariable Long id, @PathVariable String user, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addUser(id, decode(user)));
	}

	@DeleteMapping("/user/{id}/{user}")
	@ApiOperation(value = "Apaga o user.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O user foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> removeUser(@PathVariable Long id, @PathVariable String user, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.removeUser(id, decode(user)));
	}

	@PutMapping("/path/{id}/{path}")
	@ApiOperation(value = "Adiciona o path.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O path foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências (grupo ou user) não foram cumpridas.") })
	public ResponseEntity<Void> addPath(@PathVariable Long id, @PathVariable Long path, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] vals = validate(request, response, END_USER);
		return asResponse(service.addPath(id, path, (String) vals[0]));
	}

	@DeleteMapping("/path/{id}/{path}")
	@ApiOperation(value = "Apaga o path.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O path foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> removePath(@PathVariable Long id, @PathVariable Long path, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] vals = validate(request, response, END_USER);
		return asResponse(service.removePath(id, path, (String) vals[0]));
	}

	@PutMapping("/quiz/{id}/{quiz}")
	@ApiOperation(value = "Adiciona o quiz.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O quiz foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências (grupo ou user) não foram cumpridas.") })
	public ResponseEntity<Void> addQuiz(@PathVariable Long id, @PathVariable Long quiz, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] vals = validate(request, response, END_USER);
		return asResponse(service.addQuiz(id, quiz, (String) vals[0]));
	}

	@DeleteMapping("/quiz/{id}/{quiz}")
	@ApiOperation(value = "Apaga o quiz.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O quiz foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> removeQuiz(@PathVariable Long id, @PathVariable Long quiz, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] vals = validate(request, response, END_USER);
		return asResponse(service.removeQuiz(id, quiz, (String) vals[0]));
	}

	@PutMapping("/title/{id}/{title}")
	@ApiOperation(value = "Adiciona o title.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O title foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências (grupo ou user) não foram cumpridas.") })
	public ResponseEntity<Void> addTitle(@PathVariable Long id, @PathVariable String title, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addTitle(id, decode(title)));
	}

	@DeleteMapping("/title/{id}/{title}")
	@ApiOperation(value = "Apaga o title.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O title foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> removeTitle(@PathVariable Long id, @PathVariable String title,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.removeTitle(id, decode(title)));
	}

	@GetMapping("/all/{username}")
	@ApiOperation(value = "Vai buscar os grupos.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Groups retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<List<GroupDTO>> find(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toGroupDTO((service.find(decode(username))).get()));
	}

	@GetMapping("/comment/all/{group}/{title}")
	@ApiOperation(value = "Vai buscar os comentários do grupo to tipo title.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Comentários retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<CommentDTO>> findComments(@PathVariable Long group, @PathVariable String title,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		//validate(request, response, END_USER);
		return asResponse(Utils.toCommentDTO(service.findComments(group, decode(title), page, size, order, orderDir).get()));
	}
}
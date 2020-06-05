package pt.unl.fct.di.apdc.geotrails.controllers;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class AbstractController {

	protected static <T> ResponseEntity<T> asResponse(Optional<T> param) {
		if (!param.isPresent())
			return ResponseEntity.status(HttpStatus.OK).build();
		else
			return ResponseEntity.status(HttpStatus.OK).body(param.get());
	}

	protected static <T> ResponseEntity<T> asResponse(T param) {
		if (param == null)
			return ResponseEntity.status(HttpStatus.OK).build();
		else
			return ResponseEntity.status(HttpStatus.OK).body(param);
	}
}
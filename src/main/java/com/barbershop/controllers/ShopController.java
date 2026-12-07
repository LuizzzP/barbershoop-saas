package com.barbershop.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.barbershop.dto.ServiceRequest;
import com.barbershop.dto.ServiceResponse;
import com.barbershop.dto.ShopRequest;
import com.barbershop.dto.ShopResponse;
import com.barbershop.services.ShopService;

@RestController
@RequestMapping("/shops")
public class ShopController {

	private final ShopService shopService;

	public ShopController(ShopService shopService) {
		this.shopService = shopService;
	}

	// GET /shops -> 200 com a lista (vazia se nao houver barbearias)
	@GetMapping
	public List<ShopResponse> list() {
		return shopService.list().stream().map(ShopResponse::from).toList();
	}

	// GET /shops/{id} -> 200; 404 se nao existir
	@GetMapping("/{id}")
	public ShopResponse get(@PathVariable("id") long id) {
		return ShopResponse.from(shopService.get(id));
	}

	// POST /shops -> 201; 400 dados invalidos; 404 dono inexistente
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ShopResponse create(@RequestBody ShopRequest request) {
		return ShopResponse.from(shopService.create(request));
	}

	// PUT /shops/{id} -> 200; atualiza nome, turnos e dias fechados enviados
	@PutMapping("/{id}")
	public ShopResponse update(@PathVariable("id") long id, @RequestBody ShopRequest request) {
		return ShopResponse.from(shopService.update(id, request));
	}

	// DELETE /shops/{id} -> 204; remove tambem servicos, turnos e agendamentos da barbearia
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable("id") long id) {
		shopService.delete(id);
	}

	// POST /shops/{shopId}/services -> 201
	@PostMapping("/{shopId}/services")
	@ResponseStatus(HttpStatus.CREATED)
	public ServiceResponse addService(@PathVariable("shopId") long shopId, @RequestBody ServiceRequest request) {
		return ServiceResponse.from(shopService.addService(shopId, request));
	}

	// PUT /shops/{shopId}/services/{serviceId} -> 200 (envie name, minutes e price)
	@PutMapping("/{shopId}/services/{serviceId}")
	public ServiceResponse updateService(@PathVariable("shopId") long shopId,
			@PathVariable("serviceId") long serviceId, @RequestBody ServiceRequest request) {
		return ServiceResponse.from(shopService.updateService(shopId, serviceId, request));
	}

	// DELETE /shops/{shopId}/services/{serviceId} -> 204; 409 se houver agendamentos nesse servico
	@DeleteMapping("/{shopId}/services/{serviceId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteService(@PathVariable("shopId") long shopId, @PathVariable("serviceId") long serviceId) {
		shopService.deleteService(shopId, serviceId);
	}
}

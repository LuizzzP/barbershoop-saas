package com.barbershop.services;


import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import com.barbershop.entities.Appointment;
import com.barbershop.entities.ProfessionalUser;
import com.barbershop.entities.Shop;
import com.barbershop.exceptions.BarbershopDoNotFound;
import com.barbershop.repositories.BarbershopRepository;



@Service
public class BarbershopService {
	private final BarbershopRepository repository;
	
	public BarbershopService(BarbershopRepository repository) {
		this.repository = repository;
	}
	
	
	public Shop registerBarbershop(String name, ProfessionalUser user) {
		long id = repository.getNextId();
		Shop shop = new Shop(id, name);
		repository.saveShop(shop);
		user.addShop(shop);
		return shop;
	}
	
	public List<Appointment> getProfessionalListTotalAppointments(ProfessionalUser user) {
		List<Shop> listShops = user.getListShop();
		List<Appointment> listAppointments = new ArrayList<>();
		for(int i = 0; i < listShops.size(); i++) {
			listAppointments.addAll(listShops.get(i).getAppointmentList());
		}
		return listAppointments;
	}
	
	public List<Shop> getBarbershopsList() {
        return repository.getShopList();
    }

}

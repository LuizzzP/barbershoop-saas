package com.barbershop.entities;

import java.util.ArrayList;
import java.util.List;

import com.barbershop.enums.ClientType;

public class ProfessionalUser extends User{
	private List<Shop> listShops = new ArrayList<>();

	public ProfessionalUser() {
		super();
	}

	public ProfessionalUser(long id, String email, String name, String passwordHash) {
		super(id, email, name, passwordHash, ClientType.PROFESSIONAL);
	}
	
	public void addShop(Shop shop) {
		listShops.add(shop);
	}
	
	public List<Shop> getListShop() {
		return listShops;
	}
	
}

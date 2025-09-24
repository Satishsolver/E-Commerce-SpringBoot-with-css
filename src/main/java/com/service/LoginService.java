package com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dao.RegistrationDao;
import com.dao.UsersDao;
import com.entity.Registration;
import com.entity.Users;

@Service
public class LoginService {

	@Autowired
	RegistrationDao rd;
	
	@Autowired
    UsersDao ud;
	
	public void addregisterdata(Registration rg) {
		rd.save(rg);
	}
	
//	this method is to add correct login-userdata in the table
	public void addCorrectUsersData(Registration registration) {
		Users users=new Users();
		users.setEmail(registration.getEmail());
		users.setMobileno(registration.getMobileno());
		users.setPassword(registration.getPassword());
		ud.save(users);
	}
}

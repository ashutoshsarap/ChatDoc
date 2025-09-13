package com.hb.healthbot.service;

import com.hb.healthbot.model.UsersData;
import com.hb.healthbot.repo.UsersDataRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BotService {

    @Autowired
    private UsersDataRepo usersDataRepo;

    public ResponseEntity<List<UsersData>> getUserData() {
        return new ResponseEntity<>(usersDataRepo.findAll(), HttpStatus.OK);
    }


}

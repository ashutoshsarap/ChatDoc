package com.hb.healthbot.repo;

import com.hb.healthbot.model.UsersData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsersDataRepo extends JpaRepository<UsersData, Integer> {

}

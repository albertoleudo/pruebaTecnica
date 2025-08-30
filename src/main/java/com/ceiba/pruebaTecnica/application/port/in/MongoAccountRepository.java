package com.ceiba.pruebaTecnica.application.port.in;


import com.ceiba.pruebaTecnica.domain.model.Account;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MongoAccountRepository extends MongoRepository<Account, String> {

}

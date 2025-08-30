package com.ceiba.pruebaTecnica.application.port.in;


import com.ceiba.pruebaTecnica.domain.model.Fund;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MongoFundRepository extends MongoRepository<Fund, String> {

}

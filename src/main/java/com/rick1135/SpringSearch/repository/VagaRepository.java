package com.rick1135.SpringSearch.repository;

import com.rick1135.SpringSearch.model.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VagaRepository extends JpaRepository<Vaga, String> {

}

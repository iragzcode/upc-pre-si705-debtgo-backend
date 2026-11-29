package com.empresa.infrastructure.repositories;

import com.empresa.domain.model.Ubigeo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UbigeoRepository extends JpaRepository<Ubigeo, String> {

    List<Ubigeo> findByPais_IdPaisOrderByDepartamentoAscProvinciaAscDistritoAsc(Integer idPais);
}

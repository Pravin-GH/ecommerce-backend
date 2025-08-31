package com.ecommerce.user_service.repositories.ref;

import com.ecommerce.user_service.models.ref_model.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByStateIdOrderByCityNameAsc(Long stateId);
    Optional<City> findByStateIdAndCityNameIgnoreCase(Long stateId, String cityName);
    Optional<City> findByStateIdAndCityName(Long stateId, String cityName);
    boolean existsByStateId(Long stateId);
}

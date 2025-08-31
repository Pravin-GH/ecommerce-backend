package com.ecommerce.user_service.repositories.ref;

import com.ecommerce.user_service.models.ref_model.Country;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Long> {
    List<Country> findAllByOrderByCountryNameAsc();
    Optional<Country> findByIso2(String iso2);
}

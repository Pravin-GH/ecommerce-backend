package com.ecommerce.user_service.repositories.ref;

import com.ecommerce.user_service.models.ref_model.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StateRepository extends JpaRepository<State, Long> {
    List<State> findByCountryIdOrderByStateNameAsc(Long countryId);
    Optional<State> findByCountryIdAndStateCodeIgnoreCase(Long countryId, String stateCode);
    Optional<State> findByIsoCodeIgnoreCase(String isoCode);
}

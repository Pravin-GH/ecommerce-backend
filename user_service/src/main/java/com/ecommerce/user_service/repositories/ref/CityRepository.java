package com.ecommerce.user_service.repositories.ref;

import com.ecommerce.user_service.models.ref_model.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByStateIdOrderByCityNameAsc(Long stateId);
    Optional<City> findByStateIdAndCityNameIgnoreCase(Long stateId, String cityName);
    Optional<City> findByStateIdAndCityName(Long stateId, String cityName);
    boolean existsByStateId(Long stateId);

    // Row projection: one row per (city, pin). Service will aggregate by cityId.
    interface CityPinRow {
        Long getCityId();
        String getCityName();
        Long getPinId();
        String getPinCode();
    }

    @Query("""
           select c.id as cityId,
                  c.cityName as cityName,
                  p.id as pinId,
                  p.code as pinCode
           from City c
           left join com.ecommerce.user_service.models.ref_model.PinCode p on p.city = c
           where c.state.id = :stateId
           order by c.cityName asc, p.code asc
           """)
    List<CityPinRow> findCityAndPinsByStateId(@Param("stateId") Long stateId);
}

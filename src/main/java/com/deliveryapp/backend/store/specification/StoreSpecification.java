package com.deliveryapp.backend.store.specification;

import com.deliveryapp.backend.store.model.Store;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

public class StoreSpecification {

    public static Specification<Store> byName(String name) {
        return (root, criteriaQuery, cb)
                -> name == null
                ? null
                : cb.like(
                cb.lower(root.get("name")),
                "%" + (name.isBlank() ? "" : name.toLowerCase()) + "%"
        );
    }

    public static Specification<Store> byDistanceLatitude(BigDecimal latitude, BigDecimal longitude, Integer distance) {

        return (root, criteriaQuery, cb)
                -> {
            if (distance == null || latitude == null || longitude == null) {
                return null;
            }

            BigDecimal latitudeA =
                    latitude.add(BigDecimal.valueOf((double) distance / 111));

            BigDecimal latitudeB =
                    latitude.subtract(BigDecimal.valueOf((double) distance / 111));

            return cb.between(
                    root.get("latitude"), latitudeB, latitudeA
            );
        };
    }

    public static Specification<Store> byDistanceLongitude(BigDecimal latitude, BigDecimal longitude, Integer distance) {

        return (root, criteriaQuery, cb)
                -> {
            if (distance == null || latitude == null || longitude == null) {
                return null;
            }

            BigDecimal longitudeA =
                    longitude.add(BigDecimal.valueOf((double) distance / 111));

            BigDecimal longitudeB =
                    longitude.subtract(BigDecimal.valueOf((double) distance / 111));

            return cb.between(
                    root.get("longitude"), longitudeB, longitudeA
            );
        };
    }

    public static Specification<Store> byOwnerId(Long ownerId) {
        return (root, query, criteriaBuilder) -> {
            if (ownerId == null) {
                return null;
            }
            return criteriaBuilder.equal(root.get("owner").get("id"), ownerId);
        };
    }

    public static Specification<Store> byId(Long id) {
        return (root, query, cb) ->
                id == null ? null : cb.equal(root.get("id"), id);
    }

    public static Specification<Store> byAddress(String address) {
        return (root, query, cb) ->
                address == null
                        ? null
                        : cb.like(
                        cb.lower(root.get("address")),
                        "%" + address.trim().toLowerCase() + "%"
                );
    }
}
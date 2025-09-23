package com.ecommerce.order_service.dtos;

import java.util.Map;
import java.util.Set;

public class VisibleStatusesResponse {
    private Map<String, Set<String>> statusTransitions;

    public VisibleStatusesResponse(Map<String, Set<String>> statusTransitions) {
        this.statusTransitions = statusTransitions;
    }

    public Map<String, Set<String>> getStatusTransitions() {
        return statusTransitions;
    }

    public void setStatusTransitions(Map<String, Set<String>> statusTransitions) {
        this.statusTransitions = statusTransitions;
    }
}

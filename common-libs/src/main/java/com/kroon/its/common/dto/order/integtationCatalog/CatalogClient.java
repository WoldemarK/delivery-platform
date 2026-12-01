package com.kroon.its.common.dto.order.integtationCatalog;

import java.util.List;
import java.util.UUID;

public record CatalogClient
        (
                List<UUID> productIds
        ) {
}
